
pipeline {
    agent any

    tools {
        jdk 'JDK17'
        maven 'Maven3'
    }

    stages {

        stage('Build & Automated Tests') {
            steps {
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
    }
}
