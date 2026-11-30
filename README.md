# MilitaryRecruitmentPlatform

**Plateforme web de recrutement militaire — Application Full Stack sécurisée**

MilitaryRecruitmentPlatform est une application web basée sur une architecture frontend/backend permettant de gérer une plateforme de recrutement militaire. Le projet intègre une application React, une API REST Spring Boot, une base de données PostgreSQL et une infrastructure conteneurisée avec Docker.

L'objectif du projet est de mettre en pratique les concepts de développement Full Stack, de sécurité applicative et de DevSecOps à travers l'automatisation des builds, l'analyse de sécurité et le déploiement.

---

## 📑 Sommaire

- [Présentation](#-présentation)
- [Architecture globale](#-architecture-globale)
- [Stack technique](#-stack-technique)
- [Structure du dépôt](#-structure-du-dépôt)
- [Prérequis](#-prérequis)
- [Installation et configuration](#-installation-et-configuration)
- [Démarrage avec Docker Compose](#-démarrage-avec-docker-compose)
- [Démarrage en développement](#-démarrage-en-développement)
- [CI/CD](#-cicd)
- [Sécurité DevSecOps](#-sécurité-devsecops)
- [Monitoring](#-monitoring)
- [Déploiement Kubernetes](#-déploiement-kubernetes)
- [Dépannage](#-dépannage)
- [Contribution](#-contribution)
- [Licence](#-licence)

---

## 🎯 Présentation

MilitaryRecruitmentPlatform est une application web de recrutement militaire organisée en plusieurs composants indépendants :

- **Frontend** : interface utilisateur développée avec React.
- **Backend** : API REST développée avec Java et Spring Boot.
- **Base de données** : PostgreSQL pour la persistance des données.
- **Sécurité** : authentification et contrôle d'accès avec Spring Security, JWT et MFA.
- **Conteneurisation** : Docker et Docker Compose.
- **Reverse proxy** : Nginx pour servir le frontend.
- **CI/CD** : automatisation des builds et du déploiement avec GitHub Actions, GitLab CI et Jenkins.
- **Monitoring** : Spring Boot Actuator, Micrometer et Prometheus.
- **Orchestration** : manifestes Kubernetes.

## 🏗️ Architecture globale

### 1. Architecture applicative

L'application repose sur une architecture en couches séparant l'interface utilisateur, la logique métier et la persistance.

```mermaid
flowchart LR
    USER["👤 Utilisateur"]

    subgraph FRONT["Frontend"]
        NGINX["🌐 Nginx"]
        REACT["⚛️ React 19<br/>Vite 7"]
        AXIOS["Axios"]
        NGINX --> REACT
        REACT --> AXIOS
    end

    subgraph BACK["Backend"]
        API["☕ Spring Boot 3.2.3<br/>Java 17<br/>API REST"]
        SECURITY["🔐 Spring Security<br/>JWT · MFA"]
        JPA["Spring Data JPA"]
        API --> SECURITY
        API --> JPA
    end

    DB[("🐘 PostgreSQL 15")]

    USER -->|"HTTP :3000"| NGINX
    AXIOS -->|"/api · HTTP"| API
    JPA --> DB

    API --> ACT["📈 Spring Boot Actuator"]
    ACT --> PROM["🔥 Prometheus"]
```

### 2. Architecture CI/CD et DevSecOps

Le processus de livraison automatise la récupération du code, les contrôles, la compilation et la construction des images.

```mermaid
flowchart TD
    DEV["👩‍💻 Développeur"] --> GIT["🔀 Git Repository"]

    GIT --> GHA["GitHub Actions<br/>ci.yml"]
    GIT --> GLCI["GitLab CI<br/>.gitlab-ci.yml"]
    GIT -.-> JENKINS["Jenkins<br/>Pipeline à documenter"]

    subgraph GITHUB["GitHub Actions"]
        GHA --> TRIVY["🛡️ Trivy Secret Scan"]
        TRIVY --> MAVEN["☕ Maven Build"]
        MAVEN --> PACKAGE["Packaging"]
        PACKAGE --> DOCKER["🐳 Build Docker Backend"]
    end

    subgraph GITLAB["GitLab CI"]
        GLCI --> BUILD_BE["Build Backend"]
        GLCI --> BUILD_FE["Build Frontend"]
        BUILD_BE --> K8S["☸️ Déploiement Kubernetes"]
        BUILD_FE --> K8S
    end

    K8S --> APP["🚀 Application déployée"]
```

**Remarque :** les étapes présentées correspondent aux configurations décrites dans le projet. Les étapes exactes de Jenkins doivent être confirmées à partir du pipeline réellement configuré.

### 3. Architecture Docker Compose

```mermaid
flowchart TB
    USER["👤 Client"]

    subgraph DOCKER["Docker Compose"]
        FRONT["🌐 military-frontend<br/>Nginx + React<br/>Port 3000"]
        BACK["☕ military-backend<br/>Spring Boot<br/>Port 8081"]
        DB[("🐘 military-postgres<br/>PostgreSQL 15<br/>Port 5433")]
    end

    USER --> FRONT
    FRONT -->|"API REST /api"| BACK
    BACK --> DB
```

### 4. Diagramme Draw.io

Le diagramme Draw.io modifiable peut être placé dans le dépôt :

```text
docs/
└── architecture/
    ├── MilitaryRecruitmentPlatform.drawio
    └── architecture.png
```

Pour afficher l'architecture dans ce README :

```markdown
![Architecture globale](docs/architecture/architecture.png)
```

Exporter le diagramme depuis [diagrams.net](https://app.diagrams.net/) en PNG ou SVG, puis ajouter le fichier exporté dans le dossier `docs/architecture/`.

## 🧰 Stack technique

| Domaine | Technologies |
|---|---|
| Frontend | React 19, Vite 7 |
| Communication | Axios, HTTP REST |
| Backend | Java 17, Spring Boot 3.2.3 |
| Build Backend | Maven |
| Persistance | PostgreSQL 15 |
| ORM | Spring Data JPA |
| Sécurité | Spring Security, JWT, MFA |
| Conteneurisation | Docker, Docker Compose |
| Reverse Proxy | Nginx |
| CI/CD | GitHub Actions, GitLab CI, Jenkins |
| Analyse de sécurité | Trivy, OWASP Dependency-Check |
| Monitoring | Spring Boot Actuator, Micrometer, Prometheus |
| Orchestration | Kubernetes |

## 📁 Structure du dépôt

```text
MilitaryRecruitmentPlatform/
│
├── .github/
│   └── workflows/
│       └── ci.yml
│
├── .mvn/
├── bridge/
│
├── frontend/
│   ├── src/
│   │   ├── assets/
│   │   ├── components/
│   │   ├── context/
│   │   ├── hooks/
│   │   ├── pages/
│   │   ├── routes/
│   │   └── services/
│   │
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
│
├── k8s/
├── soc_stack/
│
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
├── mvnw
├── mvnw.cmd
└── README.md
```

## 📋 Prérequis

Avant de lancer le projet, installer :

- Git
- Java JDK 17
- Node.js 20 ou version compatible
- npm
- Docker
- Docker Compose
- Maven (facultatif si le Maven Wrapper est utilisé)

Vérifier les installations :

```bash
java -version
node --version
npm --version
docker --version
docker compose version
```

## ⚙️ Installation et configuration

### 1. Cloner le dépôt

```bash
git clone <URL_DU_DEPOT>
cd MilitaryRecruitmentPlatform
```

Remplacer `<URL_DU_DEPOT>` par l'adresse réelle du dépôt Git.

### 2. Configurer les variables d'environnement

Sous Linux :

```bash
cp .env.example .env
```

Sous Windows PowerShell :

```powershell
Copy-Item .env.example .env
```

Configurer les variables suivantes dans `.env` :

| Variable | Description |
|---|---|
| `POSTGRES_PASSWORD` | Mot de passe PostgreSQL |
| `SPRING_DATASOURCE_PASSWORD` | Mot de passe utilisé par le backend |
| `JWT_SECRET` | Clé secrète de signature JWT |
| `MAIL_USERNAME` | Adresse utilisée pour l'envoi des emails |
| `MAIL_PASSWORD` | Mot de passe ou mot de passe applicatif de messagerie |

Les noms des variables doivent correspondre à ceux utilisés dans `docker-compose.yml` et `application.properties`.

> **Important :**
>
> - Ne jamais publier le fichier `.env`.
> - Ne jamais placer de mots de passe ou de clés secrètes directement dans le code source.
> - Le fichier `.env.example` doit contenir uniquement des valeurs indicatives.
> - Les secrets CI/CD doivent être stockés dans les variables sécurisées de la plateforme.

## 🐳 Démarrage avec Docker Compose

Depuis la racine du projet :

```bash
docker compose up --build -d
```

Cette commande construit et démarre les services de l'application.

### Services et ports

| Service | Conteneur | Port hôte |
|---|---|---:|
| Frontend | `military-frontend` | 3000 |
| Backend | `military-backend` | 8081 |
| PostgreSQL | `military-postgres` | 5433 |

### Accéder à l'application

- Frontend : http://localhost:3000
- Backend : http://localhost:8081/api
- PostgreSQL : `localhost:5433`

### Vérifier les conteneurs

```bash
docker compose ps
```

### Consulter les logs

Tous les services :

```bash
docker compose logs -f
```

Backend :

```bash
docker compose logs -f backend
```

Frontend :

```bash
docker compose logs -f frontend
```

PostgreSQL :

```bash
docker compose logs -f postgres
```

### Arrêter les services

```bash
docker compose down
```

Les volumes persistants sont conservés.

Pour supprimer également les volumes et les données persistées :

```bash
docker compose down -v
```

> ⚠️ Cette dernière commande supprime les données stockées dans les volumes Docker.

## 💻 Démarrage en développement

### Backend Spring Boot

Sous Linux :

```bash
./mvnw spring-boot:run
```

Sous Windows :

```powershell
.\mvnw.cmd spring-boot:run
```

Le backend utilise le port `8081` et le contexte `/api`.

Vérifier que PostgreSQL est démarré et que les variables d'environnement nécessaires sont configurées.

### Frontend React

Ouvrir un deuxième terminal :

```bash
cd frontend
npm install
npm run dev
```

Vite démarre le serveur de développement. L'adresse est affichée dans le terminal.

### Construire le frontend

```bash
npm run build
```

### Vérifier la qualité du code

```bash
npm run lint
```

## 🔄 CI/CD

Le projet contient plusieurs configurations de pipeline.

### GitHub Actions

Workflow :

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

Pipeline :

```text
.gitlab-ci.yml
```

Il contient trois tâches :

- `build-backend` : construction du backend avec Maven.
- `build-frontend` : construction du frontend avec npm.
- `deploy-k8s` : application des manifestes Kubernetes et redémarrage des déploiements.

Le déploiement est configuré pour la branche `main` et nécessite un runner GitLab disposant de la configuration Kubernetes appropriée.

### Jenkins

Jenkins est également utilisé dans le cadre du processus CI/CD du projet.

Les étapes exactes du pipeline doivent être documentées à partir du `Jenkinsfile`, de la configuration du job ou des logs d'exécution réellement disponibles.

## 🛡️ Sécurité DevSecOps

La sécurité est intégrée au processus de développement et de livraison.

### Gestion des secrets

Les bonnes pratiques suivantes sont appliquées :

- Utilisation de variables d'environnement.
- Conservation d'un modèle `.env.example`.
- Exclusion des fichiers `.env` avec `.gitignore`.
- Utilisation de valeurs sécurisées pour les mots de passe et les clés JWT.
- Stockage des secrets CI/CD dans les variables sécurisées des plateformes.

### Trivy — Secret Scanning

Analyse locale du dépôt :

```bash
trivy fs --scanners secret .
```

Le workflow GitHub Actions intègre également cette analyse afin de bloquer le pipeline en cas de détection d'un secret.

### OWASP Dependency-Check

OWASP Dependency-Check est utilisé dans le cadre de l'analyse des dépendances pour identifier les vulnérabilités connues des bibliothèques utilisées.

Les résultats détaillés de l'analyse doivent être ajoutés à la documentation de sécurité après exécution du scan.

### Sécurité applicative

Le backend utilise notamment :

- Spring Security.
- JWT pour l'authentification.
- MFA avec Google Authenticator.
- Validation des données entrantes.
- Paramètres de sécurité pour les sessions et les erreurs HTTP.

## 📊 Monitoring

Le projet utilise Spring Boot Actuator et Micrometer avec le registre Prometheus.

### Endpoints Actuator

| Endpoint | Description |
|---|---|
| `/api/actuator/health` | État de santé de l'application |
| `/api/actuator/info` | Informations applicatives |

Les détails de santé sont soumis aux règles d'autorisation configurées dans l'application.

L'exposition effective des endpoints dépend de la configuration Actuator.

## ☸️ Déploiement Kubernetes

Les manifestes Kubernetes sont conservés dans le dossier :

```text
k8s/
```

Le pipeline GitLab applique les manifestes avec :

```bash
kubectl apply -f k8s/
```

Il redémarre ensuite les déploiements du backend et du frontend dans le namespace :

```text
military-app
```

### Prérequis

- Cluster Kubernetes opérationnel.
- `kubectl` installé et configuré.
- Runner GitLab disposant d'un accès au cluster.
- Secrets et variables de déploiement correctement configurés.

### Vérifier le déploiement

Lister les pods :

```bash
kubectl get pods -n military-app
```

Lister les déploiements :

```bash
kubectl get deployments -n military-app
```

Lister les services :

```bash
kubectl get services -n military-app
```

## 🧯 Dépannage

### Vérifier les conteneurs

```bash
docker compose ps
```

### Consulter les logs backend

```bash
docker compose logs -f backend
```

### Reconstruire les services

```bash
docker compose up --build -d
```

### Vérifier PostgreSQL

```bash
docker compose logs -f postgres
```

Vérifier également les variables de connexion dans `.env`.

### Problème de port déjà utilisé

Vérifier qu'aucun autre service n'utilise les ports :

- `3000`
- `8081`
- `5433`

## 🤝 Contribution

Avant de proposer une modification :

1. Créer une branche dédiée.
2. Effectuer les modifications nécessaires.
3. Vérifier le fonctionnement du projet.
4. Exécuter les contrôles de qualité et de sécurité disponibles.
5. Créer un commit avec un message explicite.
6. Proposer une Pull Request pour revue.

Ne jamais committer de fichiers contenant des informations confidentielles.

## 📄 Licence

Projet académique : **MilitaryRecruitmentPlatform**.

Ajouter ici le fichier et les conditions de licence si une licence open source est choisie.
