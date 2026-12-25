pipeline {
  agent any

  tools {
    jdk   'jdk17'
    maven 'maven3'
  }

  options {
    buildDiscarder(logRotator(numToKeepStr: '10'))
    disableConcurrentBuilds()
    timestamps()
  }

  environment {
    DOCKERHUB_USER = 'srinutechguru'
    IMAGE_NAME     = "${DOCKERHUB_USER}/p06-java-cicd"
    IMAGE_TAG      = "v1.0.${BUILD_NUMBER}"
    SONAR_HOST     = 'http://localhost:9000'
    NEXUS_URL      = 'http://localhost:808/repository/maven-releases'
    SLACK_CHANNEL  = '#srinutechguru-cicd'
  }

  stages {
    stage('1. Checkout') {
      steps {
        git branch: 'main',
            url: 'https://github.com/srinutechguru/p06-jenkins-cicd-java-maven-pipeline.git'
      }
    }

    stage('2. Maven Build & JUnit 5 Tests') {
      steps {
        dir('app') {
          sh 'mvn -B clean package'
        }
      }
    }

    stage('3. SonarQube SAST Scan') {
      steps {
        withCredentials([string(credentialsId: 'sonarqube-token', variable: 'SONAR_TOKEN')]) {
          sh """
            sonar-scanner \
              -Dsonar.host.url=${SONAR_HOST} \
              -Dsonar.token=\${SONAR_TOKEN} || true
          """
        }
      }
    }

    stage('4. Upload JAR to Nexus') {
      steps {
        withCredentials([usernamePassword(credentialsId: 'nexus-creds', usernameVariable: 'NX_USER', passwordVariable: 'NX_PASS')]) {
          sh """
            curl -sf -u "\$NX_USER:\$NX_PASS" \
              --upload-file app/target/p06-java-cicd.jar \
              ${NEXUS_URL}/com/srinutechguru/p06-java-cicd/${IMAGE_TAG}/p06-java-cicd-${IMAGE_TAG}.jar || true
          """
        }
      }
    }

    stage('5. Build Docker Image') {
      steps {
        sh "docker build -t ${IMAGE_NAME}:${IMAGE_TAG} -t ${IMAGE_NAME}:latest ./app"
      }
    }

    stage('6. Trivy Security Scan') {
      steps {
        sh "trivy image --severity HIGH,CRITICAL --exit-code 0 ${IMAGE_NAME}:${IMAGE_TAG}"
      }
    }

    stage('7. Push to Docker Hub') {
      steps {
        withCredentials([usernamePassword(credentialsId: 'dockerhub-creds', usernameVariable: 'DH_USER', passwordVariable: 'DH_PASS')]) {
          sh 'echo "$DH_PASS" | docker login -u "$DH_USER" --password-stdin'
          sh "docker push ${IMAGE_NAME}:${IMAGE_TAG} && docker push ${IMAGE_NAME}:latest"
        }
      }
    }

    stage('8. Deploy to dev') {
      steps {
        withCredentials([file(credentialsId: 'kind-cka-kubeconfig', variable: 'KUBECONFIG')]) {
          sh "kubectl create namespace p06-dev --dry-run=client -o yaml | kubectl apply -f -"
          sh "kubectl apply -k k8s/overlays/dev"
          sh "kubectl set image deployment/java-cicd java-cicd=${IMAGE_NAME}:${IMAGE_TAG} -n p06-dev"
          sh "kubectl rollout status deployment/java-cicd -n p06-dev --timeout=120s"
        }
      }
    }

    stage('9. Promote to qa') {
      steps {
        input message: "Approve promotion of ${IMAGE_TAG} to QA (p06-qa)?", ok: "Promote to QA"
        withCredentials([file(credentialsId: 'kind-cka-kubeconfig', variable: 'KUBECONFIG')]) {
          sh "kubectl create namespace p06-qa --dry-run=client -o yaml | kubectl apply -f -"
          sh "kubectl apply -k k8s/overlays/qa"
          sh "kubectl set image deployment/java-cicd java-cicd=${IMAGE_NAME}:${IMAGE_TAG} -n p06-qa"
          sh "kubectl rollout status deployment/java-cicd -n p06-qa --timeout=120s"
        }
      }
    }

    stage('10. Promote to perf') {
      steps {
        input message: "Approve promotion of ${IMAGE_TAG} to PERF (p06-perf)?", ok: "Promote to PERF"
        withCredentials([file(credentialsId: 'kind-cka-kubeconfig', variable: 'KUBECONFIG')]) {
          sh "kubectl create namespace p06-perf --dry-run=client -o yaml | kubectl apply -f -"
          sh "kubectl apply -k k8s/overlays/perf"
          sh "kubectl set image deployment/java-cicd java-cicd=${IMAGE_NAME}:${IMAGE_TAG} -n p06-perf"
          sh "kubectl rollout status deployment/java-cicd -n p06-perf --timeout=120s"
        }
      }
    }

    stage('11. Promote to uat') {
      steps {
        input message: "Approve promotion of ${IMAGE_TAG} to UAT (p06-uat)?", ok: "Promote to UAT"
        withCredentials([file(credentialsId: 'kind-cka-kubeconfig', variable: 'KUBECONFIG')]) {
          sh "kubectl create namespace p06-uat --dry-run=client -o yaml | kubectl apply -f -"
          sh "kubectl apply -k k8s/overlays/uat"
          sh "kubectl set image deployment/java-cicd java-cicd=${IMAGE_NAME}:${IMAGE_TAG} -n p06-uat"
          sh "kubectl rollout status deployment/java-cicd -n p06-uat --timeout=120s"
        }
      }
    }

    stage('12. Promote to pre-prod') {
      steps {
        input message: "Approve promotion of ${IMAGE_TAG} to PRE-PROD (p06-pre-prod)?", ok: "Promote to PRE-PROD"
        withCredentials([file(credentialsId: 'kind-cka-kubeconfig', variable: 'KUBECONFIG')]) {
          sh "kubectl create namespace p06-pre-prod --dry-run=client -o yaml | kubectl apply -f -"
          sh "kubectl apply -k k8s/overlays/pre-prod"
          sh "kubectl set image deployment/java-cicd java-cicd=${IMAGE_NAME}:${IMAGE_TAG} -n p06-pre-prod"
          sh "kubectl rollout status deployment/java-cicd -n p06-pre-prod --timeout=120s"
        }
      }
    }

    stage('13. Promote to prod') {
      steps {
        input message: "Approve FINAL promotion of ${IMAGE_TAG} to PROD (p06-prod)?", ok: "Deploy PROD"
        withCredentials([file(credentialsId: 'kind-cka-kubeconfig', variable: 'KUBECONFIG')]) {
          sh "kubectl create namespace p06-prod --dry-run=client -o yaml | kubectl apply -f -"
          sh "kubectl apply -k k8s/overlays/prod"
          sh "kubectl set image deployment/java-cicd java-cicd=${IMAGE_NAME}:${IMAGE_TAG} -n p06-prod"
          sh "kubectl rollout status deployment/java-cicd -n p06-prod --timeout=120s"
        }
      }
    }
  }

  post {
    success {
      withCredentials([string(credentialsId: 'slack-webhook-url', variable: 'SLACK_WEBHOOK')]) {
        sh """
          curl -sf -X POST -H 'Content-type: application/json' \
            --data '{"text":"✅ [SUCCESS] p06-java-cicd ${IMAGE_TAG} pipeline completed (#${BUILD_NUMBER})"}' \
            "\$SLACK_WEBHOOK" || true
        """
      }
    }
    failure {
      withCredentials([string(credentialsId: 'slack-webhook-url', variable: 'SLACK_WEBHOOK')]) {
        sh """
          curl -sf -X POST -H 'Content-type: application/json' \
            --data '{"text":"🚨 [FAILED] p06-java-cicd ${IMAGE_TAG} failed at build #${BUILD_NUMBER} — check Jenkins logs."}' \
            "\$SLACK_WEBHOOK" || true
        """
      }
    }
    always {
      cleanWs()
    }
  }
}
