# MilitaryRecruitmentPlatform

## 1. Présentation du projet

**MilitaryRecruitmentPlatform** est une application web basée sur une architecture frontend/backend permettant de gérer une plateforme de recrutement militaire.

Le projet repose sur une architecture séparée :

- Un frontend développé avec React.
- Un backend développé avec Java et Spring Boot.
- Une base de données PostgreSQL.
- Une infrastructure conteneurisée avec Docker et Docker Compose.

## 2. Architecture technique

| Composant                       | Technologies                       |
| ------------------------------- | ---------------------------------- |
| Frontend                        | React 19, Vite 7                   |
| Backend                         | Java 17, Spring Boot 3.2.3         |
| Gestion des dépendances backend | Maven                              |
| Base de données                 | PostgreSQL 15                      |
| Accès aux données               | Spring Data JPA                    |
| Sécurité                        | Spring Security, JWT, MFA          |
| Communication HTTP              | Axios, Spring Web                  |
| Monitoring                      | Spring Boot Actuator, Prometheus   |
| Conteneurisation                | Docker, Docker Compose             |
| Reverse proxy                   | Nginx                              |
| CI/CD                           | Jenkins, GitHub Actions, GitLab CI |
| Analyse de sécurité             | Trivy, OWASP Dependency-Check      |

## 3. Structure du projet

```text
MilitaryRecruitmentPlatform/
│
├── .github/
│   └── workflows/
│       └── ci.yml
│
├── .mvn/
├── bridge/
├── frontend/
│   ├── src/
│   │   ├── assets/
│   │   ├── components/
│   │   ├── context/
│   │   ├── hooks/
│   │   ├── pages/
│   │   ├── routes/
│   │   └── services/
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
│
├── k8s/
├── soc_stack/
├── src/
│   └── main/
│       ├── java/
│       └── resources/
│           └── application.properties
│
├── .env.example
├── .gitignore
├── .gitlab-ci.yml
├── docker-compose.yml
├── Dockerfile
├── pom.xml
└── README.md
```

## 4. Prérequis

Avant de lancer le projet, installer :

- Java JDK 17
- Maven (ou utiliser le Maven Wrapper fourni)
- Node.js 20 ou version compatible
- npm
- Docker
- Docker Compose
- Git

## 5. Installation et configuration

### 5.1 Cloner le dépôt

```bash
git clone <URL_DU_DEPOT>
cd MilitaryRecruitmentPlatform
```

Remplacer `<URL_DU_DEPOT>` par l'adresse réelle du dépôt Git.

### 5.2 Configurer les variables d'environnement

Créer le fichier `.env` à partir du modèle :

Sous Windows PowerShell :

```powershell
Copy-Item .env.example .env
```

Sous Linux :

```bash
cp .env.example .env
```

Configurer les variables suivantes dans `.env` :

| Variable                   | Description                                           |
| -------------------------- | ----------------------------------------------------- |
| POSTGRES_PASSWORD          | Mot de passe PostgreSQL                               |
| SPRING_DATASOURCE_PASSWORD | Mot de passe utilisé par le backend                   |
| JWT_SECRET                 | Clé secrète de signature JWT                          |
| MAIL_USERNAME              | Adresse utilisée pour l'envoi des emails              |
| MAIL_PASSWORD              | Mot de passe ou mot de passe applicatif de messagerie |

Utiliser des valeurs sécurisées et personnelles pour chaque environnement.

**Important :**

- Ne jamais publier le fichier `.env`.
- Ne jamais placer de mots de passe ou de clés secrètes directement dans le code source.
- Le fichier `.env.example` contient uniquement des valeurs indicatives.

## 6. Lancement avec Docker Compose

À la racine du projet, exécuter :

```bash
docker compose up --build -d
```

Cette commande construit et démarre les services suivants :

| Service    | Conteneur         | Port hôte |
| ---------- | ----------------- | --------- |
| Frontend   | military-frontend | 3000      |
| Backend    | military-backend  | 8081      |
| PostgreSQL | military-postgres | 5433      |

### Vérifier les conteneurs

```bash
docker compose ps
```

### Consulter les logs

```bash
docker compose logs -f
```

Pour consulter les logs d'un service précis :

```bash
docker compose logs -f backend
docker compose logs -f frontend
docker compose logs -f postgres
```

### Accéder à l'application

- Frontend : http://localhost:3000
- Backend : http://localhost:8081/api

PostgreSQL est accessible depuis la machine hôte sur le port 5433.

### Arrêter les services

```bash
docker compose down
```

Les volumes persistants sont conservés.

Pour supprimer également les volumes et les données persistées :

```bash
docker compose down -v
```

**Attention :** cette dernière commande supprime les données stockées dans les volumes Docker.

## 7. Lancement en développement

### 7.1 Backend

Depuis la racine du projet :

Sous Windows :

```powershell
.\mvnw.cmd spring-boot:run
```

Sous Linux :

```bash
./mvnw spring-boot:run
```

Le backend utilise le port 8081 et le contexte `/api`.

Vérifier que PostgreSQL est démarré et que les variables d'environnement nécessaires sont configurées.

### 7.2 Frontend

Ouvrir un deuxième terminal :

```bash
cd frontend
npm install
npm run dev
```

Vite démarre le serveur de développement. Son adresse est affichée dans le terminal.

Pour construire le frontend :

```bash
npm run build
```

Pour vérifier la qualité du code :

```bash
npm run lint
```

## 8. CI/CD

Le projet contient plusieurs configurations de pipeline.

### GitHub Actions

Le workflow se trouve dans :

```text
.github/workflows/ci.yml
```

Les étapes configurées comprennent :

1. Récupération du code source.
2. Configuration de Java 17.
3. Résolution des dépendances Maven.
4. Analyse des secrets avec Trivy.
5. Compilation et packaging Maven.
6. Construction de l'image Docker du backend.

Le scan Trivy utilise le scanner `secret` et retourne un code d'échec lorsqu'un secret est détecté.

### GitLab CI

Le pipeline se trouve dans :

```text
.gitlab-ci.yml
```

Il contient trois tâches :

- `build-backend` : construction du backend avec Maven.
- `build-frontend` : construction du frontend avec npm.
- `deploy-k8s` : application des manifestes Kubernetes et redémarrage des déploiements.

Le déploiement est configuré pour la branche `main` et nécessite un runner GitLab disposant de la configuration Kubernetes appropriée.

### Jenkins

Le projet utilise également Jenkins dans le cadre de son processus CI/CD. La configuration et les étapes exactes du pipeline sont gérées par l'équipe et doivent être documentées à partir du pipeline réellement configuré.

## 9. Sécurité DevSecOps

La sécurité est intégrée au processus de développement et de livraison.

### 9.1 Gestion des secrets

Les bonnes pratiques suivantes sont appliquées :

- Utilisation de variables d'environnement.
- Conservation d'un modèle `.env.example`.
- Exclusion des fichiers `.env` et `.env.*` avec `.gitignore`.
- Utilisation de valeurs sécurisées pour les mots de passe et les clés JWT.

### 9.2 Trivy

Trivy est utilisé pour détecter les secrets présents dans le dépôt.

Commande d'analyse locale :

```bash
trivy fs --scanners secret .
```

Le workflow GitHub Actions intègre également cette analyse afin de bloquer le pipeline en cas de détection d'un secret.

### 9.3 OWASP Dependency-Check

OWASP Dependency-Check est utilisé dans le cadre de l'analyse des dépendances pour identifier les vulnérabilités connues des bibliothèques utilisées.

Les résultats détaillés de l'analyse seront ajoutés dans la documentation de sécurité du projet.

### 9.4 Sécurité applicative

Le backend utilise notamment :

- Spring Security.
- JWT pour l'authentification.
- MFA avec Google Authenticator.
- Validation des données entrantes.
- Paramètres de sécurité pour les sessions et les erreurs HTTP.

## 10. Monitoring

Le projet utilise Spring Boot Actuator et Micrometer avec le registre Prometheus.

Les endpoints Actuator exposés dans la configuration comprennent :

- `/api/actuator/health`
- `/api/actuator/info`

Les détails de santé sont soumis aux règles d'autorisation configurées dans l'application.

## 11. Déploiement Kubernetes

Les manifestes Kubernetes sont conservés dans le dossier :

```text
k8s/
```

Le pipeline GitLab applique ces manifestes avec :

```bash
kubectl apply -f k8s/
```

Il redémarre ensuite les déploiements du backend et du frontend dans le namespace `military-app`.

Le déploiement nécessite un cluster Kubernetes opérationnel et un accès `kubectl` correctement configuré sur le runner.

## 12. Dépannage

### Vérifier les conteneurs

```bash
docker compose ps
```

### Consulter les logs

```bash
docker compose logs -f backend
```

### Reconstruire les services

```bash
docker compose up --build -d
```

### Vérifier la connexion à PostgreSQL

```bash
docker compose logs postgres
```

Vérifier également les variables de connexion dans le fichier `.env`.

### Problème de port déjà utilisé

Vérifier qu'aucun autre service n'utilise les ports 3000, 8081 ou 5433.

## 13. Bonnes pratiques de contribution

Avant de proposer une modification :

1. Créer une branche dédiée.
2. Effectuer les modifications nécessaires.
3. Vérifier le fonctionnement du projet.
4. Exécuter les contrôles de qualité et de sécurité.
5. Créer un commit avec un message explicite.
6. Proposer une Pull Request pour revue.

Ne jamais committer de fichiers contenant des informations confidentielles.

## 14. Licence

Projet académique : MilitaryRecruitmentPlatform.
