# =============================================================================
# SMOKE TESTS (version PowerShell) - MilitaryRecruitmentPlatform sur Minikube
# Equivalent de smoke-test.sh, pour Windows PowerShell 5.1.
#
# Usage (depuis la racine du depot) :
#   powershell -ExecutionPolicy Bypass -File k8s\smoke-test.ps1
#   powershell -ExecutionPolicy Bypass -File k8s\smoke-test.ps1 -Namespace military-app
#
# Code de sortie : 0 si tous les tests passent, 1 sinon.
# Rapport horodate : reports\smoke-test-AAAAMMJJ-HHMMSS.txt
# =============================================================================
param(
    [string]$Namespace = "military-app",
    [int]$BackendPort = 18081,
    [int]$FrontendPort = 18082,
    [string]$RolloutTimeout = "180s"
)

$ErrorActionPreference = "Continue"
$script:Pass = 0
$script:Fail = 0
$script:Forwards = @()
$Retries = 10

New-Item -ItemType Directory -Force -Path "reports" | Out-Null
$Report = Join-Path "reports" ("smoke-test-{0}.txt" -f (Get-Date -Format "yyyyMMdd-HHmmss"))
Start-Transcript -Path $Report | Out-Null

function Ok($msg) { Write-Host "  [OK]   $msg" -ForegroundColor Green; $script:Pass++ }
function Ko($msg) { Write-Host "  [FAIL] $msg" -ForegroundColor Red;   $script:Fail++ }

# Convertit la reponse HTTP en texte UTF-8.
# (Pour certains types MIME, ex. application/vnd.spring-boot.actuator.v3+json,
#  PowerShell 5.1 renvoie un tableau d'octets ; et sans "charset" il decode en
#  ISO-8859-1, ce qui abime les accents. On decode donc nous-memes en UTF-8.)
function Get-BodyText($r) {
    try {
        $bytes = $r.RawContentStream.ToArray()
        return [System.Text.Encoding]::UTF8.GetString($bytes)
    } catch { }
    if ($r.Content -is [byte[]]) { return [System.Text.Encoding]::UTF8.GetString($r.Content) }
    return [string]$r.Content
}

# Appelle une URL avec quelques tentatives ; retourne le corps (string) ou $null.
function Get-WithRetry($url) {
    for ($i = 1; $i -le $Retries; $i++) {
        try {
            $r = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 5
            if ($r.StatusCode -ge 200 -and $r.StatusCode -lt 300) { return (Get-BodyText $r) }
        } catch { }
        Start-Sleep -Seconds 2
    }
    return $null
}

function Start-PortForward($svc, $localPort, $svcPort) {
    $pfArgs = @("port-forward", "-n", $Namespace, "svc/$svc", "${localPort}:${svcPort}")
    $p = Start-Process -FilePath "kubectl" -ArgumentList $pfArgs -WindowStyle Hidden -PassThru
    $script:Forwards += $p
}

function Test-NonEmptyJsonArray($body) {
    return ($body -and $body.TrimStart().StartsWith("[") -and $body.Trim() -ne "[]")
}

Write-Host "=== Smoke tests : namespace '$Namespace' ==="
Write-Host ("Date    : {0}" -f (Get-Date -Format "yyyy-MM-dd HH:mm:ss"))
Write-Host ("Contexte: {0}" -f (kubectl config current-context 2>$null))
Write-Host ""

try {
    kubectl get namespace $Namespace *> $null
    if ($LASTEXITCODE -ne 0) {
        Ko "namespace '$Namespace' introuvable (cluster demarre ? kubectl configure ?)"
    }
    else {
        # --- Etape 0 : les deploiements sont prets ---------------------------
        Write-Host "[0] Etat des deploiements"
        foreach ($d in @("postgres", "military-backend", "military-frontend")) {
            kubectl rollout status "deploy/$d" -n $Namespace --timeout=$RolloutTimeout *> $null
            if ($LASTEXITCODE -eq 0) { Ok "deploy/$d pret" }
            else { Ko "deploy/$d non pret apres $RolloutTimeout" }
        }

        if ($script:Fail -gt 0) {
            Write-Host "  -> inutile de tester les URL tant que les pods ne sont pas prets"
            kubectl get pods -n $Namespace
        }
        else {
            Start-PortForward "backend" $BackendPort 8081
            Start-PortForward "frontend-service" $FrontendPort 80

            # --- Test 1 : sante du back-end ----------------------------------
            Write-Host ""
            Write-Host "[1] Sante du back-end (/api/actuator/health)"
            $body = Get-WithRetry "http://localhost:$BackendPort/api/actuator/health"
            if ($body -and $body -match '"status":"UP"') { Ok "back-end en bonne sante : $body" }
            else { Ko "health inattendu ou injoignable : '$body'" }

            # --- Test 2 : fonctionnalite metier ------------------------------
            Write-Host ""
            Write-Host "[2] Fonctionnalite metier (/api/unites/noms)"
            $body = Get-WithRetry "http://localhost:$BackendPort/api/unites/noms"
            if (Test-NonEmptyJsonArray $body) {
                $extrait = $body.Substring(0, [Math]::Min(80, $body.Length))
                Ok "liste d'unites recue : $extrait..."
            }
            else { Ko "reponse vide ou invalide : '$body'" }

            # --- Test 3 : frontend + proxy nginx -----------------------------
            Write-Host ""
            Write-Host "[3] Frontend et proxy /api (via nginx)"
            $front = Get-WithRetry "http://localhost:$FrontendPort/"
            if ($front) { Ok "frontend repond sur /" } else { Ko "frontend injoignable" }
            $body = Get-WithRetry "http://localhost:$FrontendPort/api/unites/noms"
            if (Test-NonEmptyJsonArray $body) { Ok "le proxy nginx du frontend atteint le back-end" }
            else { Ko "le proxy du frontend ne joint pas le back-end : '$body'" }
        }
    }
}
finally {
    foreach ($p in $script:Forwards) {
        if ($p -and -not $p.HasExited) { Stop-Process -Id $p.Id -Force -ErrorAction SilentlyContinue }
    }
}

Write-Host ""
Write-Host "=== Resultat : $($script:Pass) reussi(s), $($script:Fail) echec(s) ==="
if ($script:Fail -eq 0) { Write-Host "=== SMOKE TESTS : SUCCES ===" -ForegroundColor Green }
else { Write-Host "=== SMOKE TESTS : ECHEC ===" -ForegroundColor Red }
Write-Host "Rapport : $Report"
Stop-Transcript | Out-Null

if ($script:Fail -eq 0) { exit 0 } else { exit 1 }
