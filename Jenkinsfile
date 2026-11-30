// =====================================================================
// Pipeline CI/CD : MilitaryRecruitmentPlatform
// Build + tests -> Sonar -> Quality Gate -> OWASP
//   -> Nexus -> Docker -> Trivy -> push -> Kubernetes -> smoke tests
//
// INTERRUPTEURS : les étapes qui dépendent d'une infrastructure
// (Nexus, Docker, registre, Minikube) sont désactivées par défaut.
// Active-les UNE PAR UNE, après avoir vérifié leurs prérequis,
// pour ne jamais casser le pipeline qui fonctionne.
// =====================================================================
def ENABLE_NEXUS  = true
def ENABLE_DOCKER = true   // docker build + scan Trivy de l'image
def ENABLE_PUSH   = false   // docker push vers le registre
def ENABLE_K8S    = false   // déploiement Kubernetes + smoke tests + rollback

def DEPLOY_BRANCHES = ['develop', 'main', 'feature/jenkins-pipeline-complet']
def deployed = false        // sert au rollback automatique

pipeline {
    agent any

    tools {
        jdk 'JDK17'
        maven 'Maven3'
    }

    environment {
        IMAGE     = 'mehdimoujahed1/military-backend'
        IMAGE_TAG = "${env.BUILD_NUMBER}"
        NEXUS_URL = 'http://localhost:8081'
        K8S_NS    = 'military-app'
    }

    stages {

        // ---------- CI : build + tests (E03, E04, E05) ----------
        stage('Build & Automated Tests') {
            steps {
                // compile, tests unitaires (surefire), tests d'intégration
                // (failsafe, base H2), rapport JaCoCo
                sh 'mvn clean verify'
            }
        }

        // ---------- Qualité (E06) ----------
        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh '''
                        mvn org.sonarsource.scanner.maven:sonar-maven-plugin:3.11.0.3922:sonar \
                          -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml
                    '''
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        // ---------- Sécurité des dépendances (E11) ----------
        stage('OWASP Dependency-Check') {
            steps {
                timeout(time: 45, unit: 'MINUTES') {
                    withCredentials([string(credentialsId: 'nvd-api-key', variable: 'NVD_KEY')]) {
                        sh '''
                            mvn org.owasp:dependency-check-maven:10.0.4:check \
                              -DnvdApiKey=$NVD_KEY \
                              -DfailBuildOnCVSS=7 \
                              -DsuppressionFiles=dependency-check-suppressions.xml \
                              -DossindexAnalyzerEnabled=false \
                              -DnodeAnalyzerEnabled=false \
                              -Dformat=ALL \
                              -DdataDirectory=/var/lib/jenkins/dependency-check-data
                        '''
                    }
                }
            }
        }

        // ---------- Artéfact (E07) : develop -> snapshots, main -> releases ----------
        stage('Publish Nexus') {
            when {
                allOf {
                    expression { ENABLE_NEXUS }
                    anyOf { branch 'develop'; branch 'main'; branch 'feature/jenkins-pipeline-complet' }
                }
            }
            steps {
                // Le credential 'nexus' doit être de type "Username with password".
                // ci-settings.xml lit NEXUS_USER / NEXUS_PASS dans l'environnement.
                withCredentials([usernamePassword(credentialsId: 'nexus',
                                                  usernameVariable: 'NEXUS_USER',
                                                  passwordVariable: 'NEXUS_PASS')]) {
                    script {
                        if (env.BRANCH_NAME == 'main') {
                            // version release unique, non SNAPSHOT
                            sh "mvn -B versions:set -DnewVersion=1.0.${env.BUILD_NUMBER} -DgenerateBackupPoms=false"
                            sh "mvn -B deploy -DskipTests -s ci-settings.xml -DaltDeploymentRepository=nexus::${env.NEXUS_URL}/repository/maven-releases/"
                        } else {
                            sh "mvn -B deploy -DskipTests -s ci-settings.xml -DaltDeploymentRepository=nexus::${env.NEXUS_URL}/repository/maven-snapshots/"
                        }
                    }
                }
            }
        }

        // ---------- Docker (E08) ----------
        stage('Docker Build') {
            when { expression { ENABLE_DOCKER } }
            steps {
                sh 'docker build -t $IMAGE:$IMAGE_TAG .'
            }
        }

        // ---------- Scan de l'image (E11) ----------
        stage('Trivy Image Scan') {
            when { expression { ENABLE_DOCKER } }
            steps {
                // Rapport lisible archivé, puis blocage sur HIGH/CRITICAL.
                // Les exceptions justifiées vont dans .trivyignore (lu automatiquement).
                sh '''
                    flock -w 1800 /tmp/trivy-jenkins.lock \
                      trivy image --scanners vuln --severity HIGH,CRITICAL --ignore-unfixed \
                        --format table -o trivy-report.txt $IMAGE:$IMAGE_TAG
                    cat trivy-report.txt
                    flock -w 1800 /tmp/trivy-jenkins.lock \
                      trivy image --scanners vuln --exit-code 1 --severity HIGH,CRITICAL --ignore-unfixed \
                        $IMAGE:$IMAGE_TAG
                '''
            }
        }

        stage('Docker Push') {
            when {
                allOf {
                    expression { ENABLE_DOCKER && ENABLE_PUSH }
                    expression { env.BRANCH_NAME in DEPLOY_BRANCHES }
                }
            }
            steps {
                // utiliser un TOKEN d'accès Docker Hub, pas le mot de passe du compte
                withCredentials([usernamePassword(credentialsId: 'dockerhub',
                                                  usernameVariable: 'DH_USER',
                                                  passwordVariable: 'DH_PASS')]) {
                    sh '''
                        echo "$DH_PASS" | docker login -u "$DH_USER" --password-stdin
                        docker push $IMAGE:$IMAGE_TAG
                        docker logout
                    '''
                }
            }
        }

        // ---------- Déploiement (E09) ----------
        stage('Deploy Kubernetes') {
            when {
                allOf {
                    expression { ENABLE_K8S }
                    expression { env.BRANCH_NAME in DEPLOY_BRANCHES }
                }
            }
            steps {
                script { deployed = true }   // active le rollback en cas d'échec
                withCredentials([file(credentialsId: 'kubeconfig', variable: 'KUBECONFIG')]) {
                    // On applique les fichiers un par un : surtout PAS tout le dossier k8s/,
                    // car secrets.example.yaml écraserait le vrai Secret par des valeurs factices.
                    // Le Secret db-secret doit exister déjà dans le cluster (créé à la main).
                    sh '''
                        kubectl apply -f k8s/namespace.yaml
                        kubectl apply \
                          -f k8s/config-map.yaml \
                          -f k8s/postgres-deployment.yaml \
                          -f k8s/backend-deployment.yaml \
                          -f k8s/frontend-deployment.yaml \
                          -f k8s/services.yaml \
                          -f k8s/network-policy.yaml
                        kubectl set image deploy/military-backend backend=$IMAGE:$IMAGE_TAG -n $K8S_NS
                        kubectl rollout status deploy/military-backend -n $K8S_NS --timeout=300s
                    '''
                }
            }
        }

        // ---------- Smoke tests post-déploiement ----------
        stage('Smoke tests') {
            when {
                allOf {
                    expression { ENABLE_K8S }
                    expression { env.BRANCH_NAME in DEPLOY_BRANCHES }
                }
            }
            steps {
                withCredentials([file(credentialsId: 'kubeconfig', variable: 'KUBECONFIG')]) {
                    // code de sortie 1 en cas d'échec -> bloque le pipeline et déclenche le rollback
                    sh 'bash k8s/smoke-test.sh $K8S_NS'
                }
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/*.xml,target/failsafe-reports/TEST-*.xml',
                  allowEmptyResults: true

            archiveArtifacts artifacts: 'target/surefire-reports/**,target/failsafe-reports/**,target/site/jacoco/**,target/dependency-check-report.*,trivy-report.txt,reports/**',
                             allowEmptyArchive: true
        }
        success {
            archiveArtifacts artifacts: 'target/*.jar', fingerprint: true, allowEmptyArchive: true
        }
        failure {
            script {
                // Rollback : retour à la révision précédente du déploiement
                if (deployed) {
                    withCredentials([file(credentialsId: 'kubeconfig', variable: 'KUBECONFIG')]) {
                        sh 'kubectl rollout undo deploy/military-backend -n $K8S_NS || true'
                        sh 'kubectl rollout status deploy/military-backend -n $K8S_NS --timeout=180s || true'
                    }
                }
            }
        }
    }
}