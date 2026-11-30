# Runbook de sécurité DevSecOps

## 1. Objectif

Ce document décrit les procédures de sécurité utilisées dans le projet **MilitaryRecruitmentPlatform**.

Il présente :

- La détection des secrets avec Trivy.
- La gestion des variables d'environnement.
- L'intégration du contrôle de sécurité dans GitHub Actions.
- La réaction à une détection de secret.

## 2. Outils de sécurité

| Outil                  | Utilisation                              |
| ---------------------- | ---------------------------------------- |
| Trivy                  | Détection des secrets dans le projet     |
| GitHub Actions         | Automatisation des contrôles de sécurité |
| OWASP Dependency-Check | Analyse des dépendances du projet        |

## 3. Gestion des secrets

Les informations sensibles ne doivent jamais être enregistrées directement dans le code source.

Les bonnes pratiques appliquées sont :

- Utiliser des variables d'environnement pour les mots de passe et clés secrètes.
- Ne pas versionner les fichiers `.env`.
- Conserver un fichier `.env.example` contenant uniquement des exemples sans véritables secrets.
- Ne jamais publier de mots de passe, tokens ou clés privées sur GitHub.

Les règles suivantes sont présentes dans le `.gitignore` :

```gitignore
.env
.env.*
!.env.example
```

Pour vérifier qu'un fichier d'environnement est ignoré par Git :

```powershell
git check-ignore -v .env
git check-ignore -v .env.local
```

Pour vérifier que `.env.example` reste autorisé :

```powershell
git check-ignore .env.example
```

Cette dernière commande ne doit afficher aucun résultat.

## 4. Analyse des secrets avec Trivy

### 4.1. Lancer une analyse locale

Depuis la racine du projet :

```powershell
trivy fs --scanners secret .
```

Cette commande analyse les fichiers du projet à la recherche de secrets potentiellement exposés.

### 4.2. Comprendre les résultats

Les résultats peuvent signaler :

- Des tokens d'authentification.
- Des clés API.
- Des mots de passe.
- Des clés privées.
- D'autres informations sensibles détectables.

Une détection doit être vérifiée avant de conclure qu'il s'agit d'un véritable secret.

### 4.3. Bloquer l'analyse en cas de détection

Pour retourner un code d'erreur lorsque Trivy détecte un secret :

```powershell
trivy fs --scanners secret --exit-code 1 .
```

Le code de sortie `1` permet de signaler un échec du contrôle.

## 5. Intégration dans GitHub Actions

Le contrôle Trivy est intégré dans :

`.github/workflows/ci.yml`

Le workflow est déclenché lors :

- D'un push sur `main`.
- D'un push sur `feature/devsecops-trivy-secrets`.
- D'une Pull Request vers `main`.

L'étape Trivy utilise :

- Action : `aquasecurity/trivy-action@v0.36.0`
- Type d'analyse : `fs`
- Scanner : `secret`
- Répertoire analysé : `.`
- Format : `table`
- Version Trivy : `v0.76.2`
- Code de sortie en cas de détection : `1`

Si un secret est détecté, le contrôle échoue et empêche la suite du workflow de s'exécuter normalement.

## 6. Procédure en cas de détection d'un secret

Lorsqu'un secret est détecté :

1. Identifier le fichier et la ligne concernés dans le rapport Trivy.
2. Vérifier si la valeur détectée est réellement sensible.
3. Si le secret est réel, le révoquer ou le renouveler auprès du service concerné.
4. Supprimer la valeur sensible du code source.
5. Remplacer la valeur par une variable d'environnement.
6. Vérifier que le fichier sensible est ignoré par Git.
7. Relancer l'analyse Trivy.
8. Vérifier que le pipeline GitHub Actions réussit.

**Important :** si un véritable secret a été publié sur GitHub, le supprimer du dernier commit ne suffit pas nécessairement. Il faut le considérer comme compromis et traiter également son éventuelle présence dans l'historique Git.

## 7. Tests et validation

Un test de validation a été réalisé avec une valeur fictive ressemblant à un token GitHub.

Résultats observés :

- Trivy a détecté le token de test.
- La détection a été classée CRITICAL.
- Le workflow GitHub Actions a échoué comme prévu.
- Le fichier de test a ensuite été supprimé.
- Après nettoyage, le workflow a terminé avec succès.

Ce test confirme que le contrôle Trivy peut bloquer le pipeline lorsqu'un secret de test est détecté.

## 8. Vérification après modification

Après une modification liée à la sécurité, exécuter :

```powershell
git status
trivy fs --scanners secret .
```

Puis vérifier le résultat du workflow dans l'onglet **Actions** du dépôt GitHub.

## 9. Bonnes pratiques

- Ne jamais committer de véritables secrets.
- Ne jamais partager de fichiers `.env`.
- Utiliser des variables d'environnement.
- Effectuer régulièrement des analyses Trivy.
- Examiner les rapports avant de fusionner une Pull Request.
- Renouveler immédiatement tout secret réellement exposé.
- Conserver les preuves des analyses et des validations.

## 10. Conclusion

L'intégration de Trivy dans le projet MilitaryRecruitmentPlatform permet d'automatiser la détection des secrets exposés et de renforcer la sécurité du processus CI/CD.

Ce Runbook sert de référence pour les opérations de contrôle, de validation et de correction des problèmes liés aux secrets.
