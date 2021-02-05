pipeline {
    agent any

    tools {
        maven 'maven3'
        jdk 'jdk7'
    }

    options {
        skipStagesAfterUnstable()
    }

    stages {
        stage('Build') {
            steps {
                echo "Building project : maven clean install with skip tests"
                sh 'mvn -B -DskipTests clean install'
            }
        }

        stage('Deploy to Archiva') {
            when {
                branch '*release*'
            }
            steps {
                echo "Deploying to Archiva : maven deploy"
                sh 'mvn deploy'
            }
        }
    }
}
