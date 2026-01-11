# Module 311 - CI/CD and Code Quality
## Applied Learning: Employee Engagement Platform

> **Teaching Philosophy:** This module teaches students to automate their build, test, and deployment processes using both Jenkins (industry standard) and AWS CodePipeline (cloud-native). Students also learn code quality analysis with SonarQube.

---

## Module Overview

| Lesson | Topic | Platform Application | Days |
|--------|-------|---------------------|------|
| 311.1 | Jenkins CI/CD | Local pipeline setup | 0.5 |
| 311.2 | SonarQube Code Quality | Code analysis integration | 0.5 |
| 311.3 | AWS CodePipeline | Cloud-native CI/CD | 1 |

---

## Lesson 311.1 - Application Deployment with GitHub/Jenkins

### Learning Objectives
- Understand CI/CD concepts and benefits
- Install and configure Jenkins
- Create Jenkins pipelines for Java applications
- Integrate GitHub webhooks for automated builds

### Lecture Content

#### What is CI/CD?

```
Continuous Integration (CI)          Continuous Deployment (CD)
─────────────────────────           ─────────────────────────
Developer pushes code        →      Automated tests pass
Automated build runs         →      Artifact is packaged
Tests execute automatically  →      Deployed to environment
Team gets immediate feedback →      Users see new features
```

#### Jenkins Pipeline for Spring Boot

```groovy
// Jenkinsfile
pipeline {
    agent any
    
    tools {
        maven 'Maven 3.9'
        jdk 'JDK 17'
    }
    
    stages {
        stage('Checkout') {
            steps {
                git branch: 'main', 
                    url: 'https://github.com/your-org/engagement-platform.git'
            }
        }
        
        stage('Build') {
            steps {
                dir('backend') {
                    sh 'mvn clean compile'
                }
            }
        }
        
        stage('Test') {
            steps {
                dir('backend') {
                    sh 'mvn test'
                }
            }
            post {
                always {
                    junit 'backend/target/surefire-reports/*.xml'
                }
            }
        }
        
        stage('Package') {
            steps {
                dir('backend') {
                    sh 'mvn package -DskipTests'
                }
            }
            post {
                success {
                    archiveArtifacts artifacts: 'backend/target/*.jar'
                }
            }
        }
        
        stage('Build Frontend') {
            steps {
                dir('frontend') {
                    sh 'npm install'
                    sh 'npm run build'
                }
            }
        }
    }
    
    post {
        success {
            echo 'Pipeline completed successfully!'
        }
        failure {
            echo 'Pipeline failed. Check the logs for details.'
        }
    }
}
```

---

## Lesson 311.2 - Quality Analysis Tool (SonarQube)

### Learning Objectives
- Understand code quality metrics and technical debt
- Install and configure SonarQube
- Integrate SonarQube with Maven builds
- Interpret quality gates and code smells

### Lecture Content

#### What Does SonarQube Analyze?

```
┌─────────────────────────────────────────────────────────────┐
│                    SonarQube Analysis                        │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│   🐛 Bugs              - Code that is demonstrably wrong    │
│   🔓 Vulnerabilities   - Security weaknesses                 │
│   🔧 Code Smells       - Maintainability issues              │
│   📊 Coverage          - Percentage of code tested          │
│   📝 Duplications      - Copy-pasted code blocks            │
│                                                              │
└─────────────────────────────────────────────────────────────┘
```

#### Quality Gate Conditions

| Metric | Condition | Why It Matters |
|--------|-----------|----------------|
| Code Coverage | ≥ 70% | Ensures tests exist |
| Duplicated Lines | < 3% | Reduces maintenance burden |
| Maintainability Rating | A | Code is easy to change |
| Reliability Rating | A | No bugs in new code |
| Security Rating | A | No vulnerabilities |

#### Maven Integration

```xml
<!-- backend/pom.xml -->
<properties>
    <sonar.projectKey>engagement-platform</sonar.projectKey>
    <sonar.host.url>http://localhost:9000</sonar.host.url>
    <sonar.login>${env.SONAR_TOKEN}</sonar.login>
    <sonar.java.coveragePlugin>jacoco</sonar.java.coveragePlugin>
    <sonar.coverage.jacoco.xmlReportPaths>
        ${project.build.directory}/site/jacoco/jacoco.xml
    </sonar.coverage.jacoco.xmlReportPaths>
</properties>

<build>
    <plugins>
        <!-- JaCoCo for code coverage -->
        <plugin>
            <groupId>org.jacoco</groupId>
            <artifactId>jacoco-maven-plugin</artifactId>
            <version>0.8.11</version>
            <executions>
                <execution>
                    <goals>
                        <goal>prepare-agent</goal>
                    </goals>
                </execution>
                <execution>
                    <id>report</id>
                    <phase>test</phase>
                    <goals>
                        <goal>report</goal>
                    </goals>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

#### Running SonarQube Analysis

```bash
# Run tests with coverage, then SonarQube analysis
mvn clean verify sonar:sonar \
  -Dsonar.projectKey=engagement-platform \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.token=your-sonar-token
```

#### Adding SonarQube to Jenkins Pipeline

```groovy
stage('Code Quality') {
    steps {
        dir('backend') {
            withSonarQubeEnv('SonarQube') {
                sh 'mvn sonar:sonar'
            }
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
```

### Lab 311.2.1 - Setting Up SonarQube

1. Run SonarQube with Docker: `docker run -d -p 9000:9000 sonarqube:community`
2. Configure project in SonarQube dashboard
3. Add JaCoCo plugin to `pom.xml`
4. Run analysis and review results
5. Fix at least 3 code smells identified

---

## Lesson 311.3 - AWS CodePipeline for Cloud-Native CI/CD

### Learning Objectives
- Understand AWS Developer Tools (CodePipeline, CodeBuild, CodeDeploy)
- Create a complete CI/CD pipeline in AWS
- Deploy Spring Boot to EC2 and React to S3
- Integrate SonarQube analysis in CodeBuild

### Lecture Content

#### AWS CI/CD Services Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                     AWS Developer Tools                          │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│   📦 CodeCommit    - AWS-hosted Git repositories (or use GitHub)│
│   🔨 CodeBuild     - Managed build service (like Jenkins agent) │
│   🚀 CodeDeploy    - Automated deployment to EC2/ECS/Lambda    │
│   🔄 CodePipeline  - Orchestrates the entire workflow           │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

#### Pipeline Architecture

```
GitHub               CodePipeline              AWS Resources
──────               ────────────              ─────────────

┌──────────┐    ┌─────────────────────────────────────────────┐
│  Push    │───→│  Source    │  Build    │  Deploy           │
│  Code    │    │  Stage     │  Stage    │  Stage            │
└──────────┘    └─────────────────────────────────────────────┘
                      │            │              │
                      ▼            ▼              ▼
                  ┌───────┐   ┌─────────┐   ┌──────────┐
                  │GitHub │   │CodeBuild│   │CodeDeploy│
                  │Webhook│   │  Maven  │   │   EC2    │
                  └───────┘   │  npm    │   │   S3     │
                              └─────────┘   └──────────┘
```

#### CodeBuild buildspec.yml for Backend

```yaml
# backend/buildspec.yml
version: 0.2

env:
  parameter-store:
    SONAR_TOKEN: "/engagement-platform/sonar-token"

phases:
  install:
    runtime-versions:
      java: corretto17
    commands:
      - echo "Installing dependencies..."
      
  pre_build:
    commands:
      - echo "Running tests..."
      - cd backend
      - mvn test
      
  build:
    commands:
      - echo "Building application..."
      - mvn package -DskipTests
      - echo "Running SonarQube analysis..."
      - mvn sonar:sonar -Dsonar.token=$SONAR_TOKEN
      
  post_build:
    commands:
      - echo "Build completed on `date`"
      - mv target/*.jar target/engagement-platform.jar

artifacts:
  files:
    - backend/target/engagement-platform.jar
    - backend/scripts/**/*
    - backend/appspec.yml
  discard-paths: no

reports:
  junit-reports:
    files:
      - 'backend/target/surefire-reports/*.xml'
    file-format: JUNITXML
  coverage-reports:
    files:
      - 'backend/target/site/jacoco/jacoco.xml'
    file-format: JACOCOXML
```

#### CodeBuild buildspec.yml for Frontend

```yaml
# frontend/buildspec.yml
version: 0.2

phases:
  install:
    runtime-versions:
      nodejs: 18
    commands:
      - cd frontend
      - npm ci
      
  build:
    commands:
      - echo "Building React application..."
      - npm run build
      
  post_build:
    commands:
      - echo "Deploying to S3..."
      - aws s3 sync dist/ s3://${FRONTEND_BUCKET}/ --delete
      - aws cloudfront create-invalidation --distribution-id ${CF_DISTRIBUTION_ID} --paths "/*"

artifacts:
  files:
    - frontend/dist/**/*
  base-directory: frontend
```

#### AppSpec for EC2 Deployment

```yaml
# backend/appspec.yml
version: 0.0
os: linux

files:
  - source: target/engagement-platform.jar
    destination: /opt/engagement-platform/

hooks:
  BeforeInstall:
    - location: scripts/stop-application.sh
      timeout: 60
      runas: root
      
  AfterInstall:
    - location: scripts/install-dependencies.sh
      timeout: 120
      runas: root
      
  ApplicationStart:
    - location: scripts/start-application.sh
      timeout: 60
      runas: root
      
  ValidateService:
    - location: scripts/validate-service.sh
      timeout: 60
      runas: root
```

#### Deployment Scripts

```bash
# backend/scripts/stop-application.sh
#!/bin/bash
echo "Stopping existing application..."
pkill -f engagement-platform.jar || true
sleep 5

# backend/scripts/start-application.sh
#!/bin/bash
echo "Starting application..."
cd /opt/engagement-platform

# Load environment from Parameter Store
export DB_URL=$(aws ssm get-parameter --name "/engagement/db-url" --with-decryption --query "Parameter.Value" --output text)
export DB_USERNAME=$(aws ssm get-parameter --name "/engagement/db-username" --with-decryption --query "Parameter.Value" --output text)
export DB_PASSWORD=$(aws ssm get-parameter --name "/engagement/db-password" --with-decryption --query "Parameter.Value" --output text)
export JWT_SECRET=$(aws ssm get-parameter --name "/engagement/jwt-secret" --with-decryption --query "Parameter.Value" --output text)

nohup java -jar -Dspring.profiles.active=prod engagement-platform.jar > /var/log/engagement-platform.log 2>&1 &

# backend/scripts/validate-service.sh
#!/bin/bash
echo "Validating service health..."
sleep 30
curl -f http://localhost:8080/actuator/health || exit 1
echo "Service is healthy!"
```

#### Creating the Pipeline with AWS Console

**Step 1: Create CodeBuild Projects**

1. Navigate to CodeBuild → Create build project
2. **Backend Build Project:**
   - Name: `engagement-backend-build`
   - Source: GitHub (connect your repository)
   - Environment: Managed image, Amazon Linux 2, Standard runtime
   - Buildspec: `backend/buildspec.yml`
   - Artifacts: S3 bucket

3. **Frontend Build Project:**
   - Name: `engagement-frontend-build`
   - Buildspec: `frontend/buildspec.yml`

**Step 2: Create CodeDeploy Application**

1. Navigate to CodeDeploy → Create application
2. Application name: `engagement-platform`
3. Compute platform: EC2/On-premises
4. Create deployment group:
   - Name: `engagement-prod`
   - Service role: CodeDeploy service role
   - Deployment type: In-place
   - Environment: Tag group (Environment=Production)

**Step 3: Create CodePipeline**

1. Navigate to CodePipeline → Create pipeline
2. Pipeline name: `engagement-platform-pipeline`
3. **Source Stage:**
   - Provider: GitHub (Version 2)
   - Repository: your-repo
   - Branch: main
   - Trigger: Push

4. **Build Stage:**
   - Provider: AWS CodeBuild
   - Project: `engagement-backend-build`

5. **Deploy Stage:**
   - Provider: AWS CodeDeploy
   - Application: `engagement-platform`
   - Deployment group: `engagement-prod`

6. **Add Frontend Stage:**
   - Add stage: `Deploy-Frontend`
   - Add action: CodeBuild with `engagement-frontend-build`

#### Complete Pipeline Visualization

```
┌─────────────────────────────────────────────────────────────────────────┐
│                        AWS CodePipeline                                  │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│  ┌─────────┐   ┌─────────────┐   ┌─────────────┐   ┌──────────────────┐ │
│  │ Source  │──→│Build Backend│──→│Deploy to EC2│──→│ Build & Deploy   │ │
│  │ GitHub  │   │  CodeBuild  │   │ CodeDeploy  │   │ Frontend to S3   │ │
│  └─────────┘   └─────────────┘   └─────────────┘   └──────────────────┘ │
│       │              │                  │                    │           │
│       ▼              ▼                  ▼                    ▼           │
│   Webhook        Maven build       appspec.yml          npm build        │
│   triggers       Tests + JAR       EC2 deployment       S3 sync          │
│                  SonarQube         Health check         CloudFront       │
│                                                         invalidation     │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

### Lab 311.3.1 - Creating an AWS CodePipeline

1. Create S3 bucket for pipeline artifacts
2. Create CodeBuild project for backend
3. Create CodeDeploy application and deployment group
4. Create CodePipeline connecting all stages
5. Push a commit and verify automated deployment

### Lab 311.3.2 - Adding Frontend Deployment

1. Create S3 bucket for frontend hosting
2. Configure static website hosting
3. Create CodeBuild project for frontend
4. Add frontend stage to pipeline
5. Test full pipeline with code change

---

## Module 311 Assessments

### Knowledge-Based Assessment (KBA 311)

1. Explain the difference between Continuous Integration and Continuous Deployment
2. What is a quality gate in SonarQube and why is it important?
3. Describe the role of each AWS service in a CodePipeline
4. What is the purpose of the appspec.yml file?
5. How does CodeBuild differ from Jenkins?
6. Explain how buildspec.yml controls the build process

### Skills-Based Assessment (SBA 311)

Create a complete CI/CD pipeline that:
1. Triggers on GitHub push to main branch
2. Builds and tests the Spring Boot application
3. Runs SonarQube analysis and fails if quality gate fails
4. Deploys backend to EC2 with zero-downtime
5. Builds and deploys React frontend to S3
6. Includes proper error handling and notifications
