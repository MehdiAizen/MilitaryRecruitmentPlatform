#!/usr/bin/env bash
# =============================================================================
# Smoke tests post-déploiement : MilitaryRecruitmentPlatform sur Minikube
#
# Usage (depuis la racine du dépôt, dans Git Bash ou sur la machine Jenkins) :
#   bash k8s/smoke-test.sh [namespace]
#
# Variables optionnelles :
#   BACKEND_LOCAL_PORT   port local pour le back-end   (défaut 18081)
#   FRONTEND_LOCAL_PORT  port local pour le frontend   (défaut 18082)
#   ROLLOUT_TIMEOUT      attente max du rollout        (défaut 180s)
#
# Code de sortie : 0 si tous les tests passent, 1 sinon (bloque le pipeline).
# Un rapport horodaté est écrit dans reports/smoke-test-AAAAMMJJ-HHMMSS.txt
# =============================================================================
set -uo pipefail

NS="${1:-military-app}"
BACKEND_PORT="${BACKEND_LOCAL_PORT:-18081}"
FRONTEND_PORT="${FRONTEND_LOCAL_PORT:-18082}"
TIMEOUT="${ROLLOUT_TIMEOUT:-180s}"
RETRIES=10

REPORT_DIR="reports"
mkdir -p "$REPORT_DIR"
REPORT="$REPORT_DIR/smoke-test-$(date +%Y%m%d-%H%M%S).txt"
exec > >(tee -a "$REPORT") 2>&1

PASS=0
FAIL=0
PIDS=()

ok() { echo "  [OK]   $1"; PASS=$((PASS + 1)); }
ko() { echo "  [FAIL] $1"; FAIL=$((FAIL + 1)); }

cleanup() {
  for p in "${PIDS[@]:-}"; do
    [ -n "$p" ] && kill "$p" 2>/dev/null
  done
}
trap cleanup EXIT

# Appelle une URL avec quelques tentatives (le port-forward met un instant à démarrer).
# Affiche le corps de la réponse et retourne 0 si le code HTTP est 2xx.
fetch() {
  local url="$1" i body
  for i in $(seq 1 "$RETRIES"); do
    if body=$(curl -fsS --max-time 5 "$url" 2>/dev/null); then
      printf '%s' "$body"
      return 0
    fi
    sleep 2
  done
  return 1
}

start_port_forward() { # service port_local port_service
  kubectl port-forward -n "$NS" "svc/$1" "$2:$3" >/dev/null 2>&1 &
  PIDS+=("$!")
}

summary() {
  echo
  echo "=== Résultat : $PASS réussi(s), $FAIL échec(s) ==="
  if [ "$FAIL" -eq 0 ]; then
    echo "=== SMOKE TESTS : SUCCÈS ==="
    echo "Rapport : $REPORT"
    exit 0
  fi
  echo "=== SMOKE TESTS : ÉCHEC ==="
  echo "Rapport : $REPORT"
  exit 1
}

echo "=== Smoke tests : namespace '$NS' ==="
echo "Date    : $(date '+%Y-%m-%d %H:%M:%S')"
echo "Contexte: $(kubectl config current-context 2>/dev/null || echo 'inconnu')"
echo

if ! kubectl get namespace "$NS" >/dev/null 2>&1; then
  ko "namespace '$NS' introuvable (cluster démarré ? kubectl configuré ?)"
  summary
fi

# --- Étape 0 : les déploiements sont prêts ------------------------------------
echo "[0] État des déploiements"
for d in postgres military-backend military-frontend; do
  if kubectl rollout status "deploy/$d" -n "$NS" --timeout="$TIMEOUT" >/dev/null 2>&1; then
    ok "deploy/$d prêt"
  else
    ko "deploy/$d non prêt après $TIMEOUT"
  fi
done
if [ "$FAIL" -gt 0 ]; then
  echo "  -> inutile de tester les URL tant que les pods ne sont pas prêts"
  echo
  kubectl get pods -n "$NS"
  summary
fi

start_port_forward backend "$BACKEND_PORT" 8081
start_port_forward frontend-service "$FRONTEND_PORT" 80

# --- Test 1 : santé du back-end -------------------------------------------------
echo
echo "[1] Santé du back-end (/api/actuator/health)"
BODY=$(fetch "http://localhost:$BACKEND_PORT/api/actuator/health") || BODY=""
if echo "$BODY" | grep -q '"status":"UP"'; then
  ok "back-end en bonne santé : $BODY"
else
  ko "health inattendu ou injoignable : '${BODY:-aucune réponse}'"
fi

# --- Test 2 : fonctionnalité métier (API -> service -> PostgreSQL) -----------
echo
echo "[2] Fonctionnalité métier (/api/unites/noms)"
BODY=$(fetch "http://localhost:$BACKEND_PORT/api/unites/noms") || BODY=""
if [[ "$BODY" == \[* ]] && [ "$BODY" != "[]" ]; then
  ok "liste d'unités reçue : ${BODY:0:80}..."
else
  ko "réponse vide ou invalide : '${BODY:-aucune réponse}'"
fi

# --- Test 3 : frontend + proxy nginx vers le back-end -------------------------
echo
echo "[3] Frontend et proxy /api (via nginx)"
if fetch "http://localhost:$FRONTEND_PORT/" >/dev/null; then
  ok "frontend répond sur /"
else
  ko "frontend injoignable"
fi
BODY=$(fetch "http://localhost:$FRONTEND_PORT/api/unites/noms") || BODY=""
if [[ "$BODY" == \[* ]] && [ "$BODY" != "[]" ]; then
  ok "le proxy nginx du frontend atteint le back-end"
else
  ko "le proxy du frontend ne joint pas le back-end : '${BODY:-aucune réponse}'"
fi

summary