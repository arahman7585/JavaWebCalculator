pipeline {
    agent any
    tools {
        jdk 'JDK17'
        maven 'Maven-3.9.12'
    }
    triggers { githubPush() }
    environment {
        DOCKER_IMAGE = 'devopsawsabdul/javawebcalculator'
        IMAGE_TAG    = "${BUILD_NUMBER}"
    }
    stages {
        stage('Checkout') { steps { checkout scm } }
        stage('Build') { steps { sh 'mvn clean compile' } }
        stage('Unit Test') {
            steps { sh 'mvn test' }
            post { always { junit 'target/surefire-reports/*.xml' } }
        }
        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=JavaWebCalculator'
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
        stage('Package') {
            steps {
                sh 'mvn package -DskipTests'
                archiveArtifacts artifacts: 'target/*.war'
            }
        }
        stage('Docker Build') {
            steps { sh 'docker build -t $DOCKER_IMAGE:$IMAGE_TAG -t $DOCKER_IMAGE:latest .' }
        }
        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-creds',
                        usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
                    sh '''
                        echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin
                        docker push $DOCKER_IMAGE:$IMAGE_TAG
                        docker push $DOCKER_IMAGE:latest
                        docker logout
                    '''
                }
            }
        }
        stage('Deploy') { steps { sh 'docker compose up -d --pull always' } }
        stage('Smoke Test') {
            steps {
                sh '''
                    curl -f --retry 10 --retry-delay 3 --retry-all-errors http://localhost:8080/
                    curl -f -d "a=10&b=5&operation=add" http://localhost:8080/calculate
                '''
            }
        }
    }
    post {
        success { echo 'CI/CD pipeline completed successfully!' }
        failure { echo 'Pipeline failed. Check the console log.' }
    }
}
