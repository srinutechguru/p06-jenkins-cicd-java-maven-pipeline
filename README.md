p06-jenkins-cicd-java-maven-pipeline is an end-to-end Java + Maven (Tomcat/Spring Boot) CI/CD and GitOps pipeline for local Mac mini + OrbStack + KinD (cka) workflows, automating builds, SAST scanning, artifact publishing, container security, and 6-environment promotion (dev → qa → perf → uat → pre-prod → prod) using Jenkins, SonarQube, Nexus, Trivy, Docker Hub (srinutechguru), Kustomize, and ArgoCD.



p06-jenkins-cicd-java-maven-pipeline/
├── app/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
│       ├── main/
│       │   └── java/com/srinutechguru/p06/
│       │       ├── Application.java
│       │       └── HealthController.java
│       └── test/
│           └── java/com/srinutechguru/p06/
│               └── ApplicationTest.java
├── k8s/
│   ├── base/
│   │   ├── kustomization.yaml
│   │   ├── namespace.yaml
│   │   └── app.yaml
│   └── overlays/
│       ├── dev/kustomization.yaml
│       ├── qa/kustomization.yaml
│       ├── perf/kustomization.yaml
│       ├── uat/kustomization.yaml
│       ├── pre-prod/kustomization.yaml
│       └── prod/kustomization.yaml
├── argocd/
│   └── applicationset.yaml
├── scripts/
│   ├── build-and-load.sh
│   ├── validate.sh
│   └── autofix.sh
├── docs/
│   ├── local_instructions_execution_validation.txt
│   ├── jenkins_instructions_execution_validation.txt
│   └── jenkins.gitops_instructions_execution_validation.txt
├── sonar-project.properties
├── .env.example
├── .gitignore
├── .gitignore.example
├── Jenkinsfile
├── Jenkinsfile.gitops
└── README.md


# p06-jenkins-cicd-java-maven-pipeline

End-to-end **Automated CI/CD & DevSecOps Pipeline for Java (JDK 17 + Maven 3)** built for **Method 1 (Mac mini + OrbStack + KinD `cka` cluster)**, integrating:
- **Jenkins** (`http://localhost:8080`) — Direct CI/CD with 6 approval gates + GitOps (`[skip ci]`)
- **SonarQube** (`http://localhost:9000`) — Java SAST analysis
- **Nexus** (`http://localhost:808`) — Versioned JAR artifact publishing
- **Trivy** — Container image CVE scanning
- **Docker Hub** (`srinutechguru/p06-java-cicd`) — Immutable release tags
- **Kustomize + ArgoCD** (`https://192.168.97.202/`) — 6-environment promotion (`dev` → `prod`)

## Quick Start
```bash
cp .env.example .env
chmod +x scripts/*.sh
./scripts/autofix.sh
./scripts/validate.sh
