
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
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/*.xml,target/failsafe-reports/TEST-*.xml',
                  allowEmptyResults: true

            archiveArtifacts artifacts: '''
                target/surefire-reports/**,
                target/failsafe-reports/**,
                target/site/jacoco/**
            ''',
            allowEmptyArchive: true
        }
    }
}
