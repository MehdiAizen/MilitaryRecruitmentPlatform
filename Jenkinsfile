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
def ENABLE_PUSH   = true   // docker push vers le registre
def ENABLE_K8S    = true   // déploiement Kubernetes + smoke tests + rollback

def DEPLOY_BRANCHES = ['develop', 'main', 'feature/jenkins-pipeline-complet']
def deployed = false        // sert au rollback automatique

pipeline {
    agent any

    tools {
        jdk 'JDK17'
        maven 'Maven3'
    }

    environment {
        IMAGE     = 'souhajomaa1412/military-backend'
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
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/*.xml,target/failsafe-reports/TEST-*.xml',
                  allowEmptyResults: true

            archiveArtifacts artifacts: '''
                target/surefire-reports/**,
                target/failsafe-reports/**,
                target/site/jacoco/**,
                target/dependency-check-report.*
            ''',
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
