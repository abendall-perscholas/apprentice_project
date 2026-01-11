# STORY-038: Multi-Stage CI/CD Pipeline

**Module:** CI/CD and Code Quality (311)  
**Date Range:** 4/8 - 4/9  
**Story Points:** 8

---

## What You're Building

A complete Jenkins pipeline that builds both frontend and backend, runs tests, packages artifacts, and deploys to staging and production environments with approval gates.

---

## Deliverables

| File | Purpose |
|------|---------|
| `Jenkinsfile` | Pipeline definition |
| `backend/buildspec.yml` | Backend build configuration |
| `frontend/buildspec.yml` | Frontend build configuration |

---

## Pipeline Flow

```
┌─────────┐     ┌─────────┐     ┌─────────┐     ┌─────────┐
│Checkout │────>│  Build  │────>│  Test   │────>│ Package │
└─────────┘     └─────────┘     └─────────┘     └────┬────┘
                                                     │
                                                     ▼
                    ┌─────────────────────────────────────────────────┐
                    │                                                 │
        ┌───────────▼───────────┐                                     │
        │ Branch = develop?     │                                     │
        └───────────┬───────────┘                                     │
                    │ YES                                             │
                    ▼                                                 │
        ┌───────────────────────┐                                     │
        │  Deploy to Staging    │                                     │
        └───────────────────────┘                                     │
                                                                      │
        ┌───────────────────────┐                                     │
        │ Branch = main?        │<────────────────────────────────────┘
        └───────────┬───────────┘
                    │ YES
                    ▼
        ┌───────────────────────┐
        │   Manual Approval     │  ← Team lead must approve
        └───────────┬───────────┘
                    │ APPROVED
                    ▼
        ┌───────────────────────┐
        │ Deploy to Production  │
        └───────────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given code is pushed to any branch
When the pipeline runs
Then it must checkout the code
And build the backend with Maven
And run backend tests
And build the frontend with npm
And package artifacts

Given code is pushed to develop branch
When the pipeline succeeds
Then it must deploy to staging automatically

Given code is pushed to main branch
When the pipeline reaches deployment
Then it must wait for manual approval
And only deploy to production after approval
```

---

## Your Task

### Step 1: Create Jenkinsfile

**File:** `Jenkinsfile` (repository root)

```groovy
pipeline {
    agent any

    // Define tools from Jenkins global config
    tools {
        jdk 'JDK17'
        maven 'Maven3'
        nodejs 'NodeJS18'
    }

    // Environment variables
    environment {
        AWS_REGION = 'us-east-1'
        S3_BUCKET = 'employee-engagement-artifacts'
        STAGING_URL = 'staging.employee-engagement.example.com'
        PROD_URL = 'employee-engagement.example.com'
    }

    stages {
        // ===== CHECKOUT =====
        stage('Checkout') {
            steps {
                echo 'Checking out source code...'
                checkout scm

                // Print branch info for debugging
                script {
                    echo "Branch: ${env.BRANCH_NAME ?: 'unknown'}"
                    echo "Commit: ${env.GIT_COMMIT ?: 'unknown'}"
                }
            }
        }

        // ===== BUILD BACKEND =====
        stage('Build Backend') {
            steps {
                echo 'Building Spring Boot backend...'
                dir('backend') {
                    // TODO: Run Maven compile (skip tests for speed)
                    sh 'mvn clean compile -DskipTests'
                }
            }
        }

        // ===== TEST BACKEND =====
        stage('Test Backend') {
            steps {
                echo 'Running backend tests...'
                dir('backend') {
                    // TODO: Run Maven tests
                    sh 'mvn test'
                }
            }
            post {
                always {
                    // Publish JUnit test results
                    junit allowEmptyResults: true,
                          testResults: 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        // ===== BUILD FRONTEND =====
        stage('Build Frontend') {
            steps {
                echo 'Building React frontend...'
                dir('frontend') {
                    // TODO: Install dependencies and build
                    sh 'npm ci'
                    sh 'npm run build'
                }
            }
        }

        // ===== TEST FRONTEND =====
        stage('Test Frontend') {
            steps {
                echo 'Running frontend tests...'
                dir('frontend') {
                    // TODO: Run frontend tests (if configured)
                    sh 'npm run test:ci || echo "No tests configured"'
                }
            }
        }

        // ===== PACKAGE =====
        stage('Package') {
            steps {
                echo 'Creating deployment artifacts...'
                dir('backend') {
                    // TODO: Package JAR (skip tests, already ran)
                    sh 'mvn package -DskipTests -Pprod'
                }

                // Archive artifacts for deployment
                archiveArtifacts artifacts: '''
                    backend/target/*.jar,
                    frontend/dist/**
                ''', fingerprint: true
            }
        }

        // ===== UPLOAD ARTIFACTS =====
        stage('Upload Artifacts') {
            when {
                anyOf {
                    branch 'develop'
                    branch 'main'
                }
            }
            steps {
                echo 'Uploading artifacts to S3...'
                withCredentials([aws(credentialsId: 'aws-credentials',
                                    accessKeyVariable: 'AWS_ACCESS_KEY_ID',
                                    secretKeyVariable: 'AWS_SECRET_ACCESS_KEY')]) {
                    sh '''
                        # Upload backend JAR
                        aws s3 cp backend/target/*.jar \
                            s3://${S3_BUCKET}/backend/${BRANCH_NAME}/app.jar

                        # Upload frontend build
                        aws s3 sync frontend/dist/ \
                            s3://${S3_BUCKET}/frontend/${BRANCH_NAME}/
                    '''
                }
            }
        }

        // ===== DEPLOY TO STAGING =====
        stage('Deploy to Staging') {
            when {
                branch 'develop'
            }
            steps {
                echo 'Deploying to staging environment...'
                withCredentials([aws(credentialsId: 'aws-credentials',
                                    accessKeyVariable: 'AWS_ACCESS_KEY_ID',
                                    secretKeyVariable: 'AWS_SECRET_ACCESS_KEY')]) {
                    sh './scripts/deploy.sh staging'
                }
            }
            post {
                success {
                    echo "Staging deployed: ${STAGING_URL}"
                }
            }
        }

        // ===== PRODUCTION APPROVAL =====
        stage('Approval') {
            when {
                branch 'main'
            }
            steps {
                script {
                    // Send notification about pending approval
                    echo 'Waiting for production deployment approval...'

                    // TODO: Wait for manual approval (timeout after 24 hours)
                    timeout(time: 24, unit: 'HOURS') {
                        input message: 'Deploy to production?',
                              ok: 'Deploy',
                              submitter: 'admin,team-lead'
                    }
                }
            }
        }

        // ===== DEPLOY TO PRODUCTION =====
        stage('Deploy to Production') {
            when {
                branch 'main'
            }
            steps {
                echo 'Deploying to production environment...'
                withCredentials([aws(credentialsId: 'aws-credentials',
                                    accessKeyVariable: 'AWS_ACCESS_KEY_ID',
                                    secretKeyVariable: 'AWS_SECRET_ACCESS_KEY')]) {
                    sh './scripts/deploy.sh production'
                }
            }
            post {
                success {
                    echo "Production deployed: ${PROD_URL}"
                }
            }
        }
    }

    // ===== POST-BUILD ACTIONS =====
    post {
        always {
            echo 'Pipeline completed'
            cleanWs()  // Clean workspace
        }
        success {
            echo '✓ Pipeline succeeded!'
            // TODO: Send success notification (Slack, email, etc.)
        }
        failure {
            echo '✗ Pipeline failed!'
            // TODO: Send failure notification
        }
    }
}
```

### Step 2: Create Deploy Script

**File:** `scripts/deploy.sh`

```bash
#!/bin/bash
set -e

ENVIRONMENT=$1

if [[ -z "$ENVIRONMENT" ]]; then
    echo "Usage: deploy.sh <environment>"
    echo "  environment: staging | production"
    exit 1
fi

echo "====================================="
echo "Deploying to $ENVIRONMENT"
echo "====================================="

# Load environment-specific config
case $ENVIRONMENT in
    staging)
        EC2_INSTANCE_ID="i-staging-instance-id"
        FRONTEND_BUCKET="employee-engagement-frontend-staging"
        CLOUDFRONT_ID="E12345STAGING"
        ;;
    production)
        EC2_INSTANCE_ID="i-production-instance-id"
        FRONTEND_BUCKET="employee-engagement-frontend-prod"
        CLOUDFRONT_ID="E12345PRODUCTION"
        ;;
    *)
        echo "Unknown environment: $ENVIRONMENT"
        exit 1
        ;;
esac

S3_BUCKET="employee-engagement-artifacts"
BRANCH_NAME="${BRANCH_NAME:-main}"

# ===== DEPLOY BACKEND =====
echo "Deploying backend..."
aws ssm send-command \
    --instance-ids "$EC2_INSTANCE_ID" \
    --document-name "AWS-RunShellScript" \
    --parameters 'commands=[
        "cd /opt/employee-engagement",
        "aws s3 cp s3://'"$S3_BUCKET"'/backend/'"$BRANCH_NAME"'/app.jar app-new.jar",
        "sudo systemctl stop employee-engagement || true",
        "mv app-new.jar app.jar",
        "sudo systemctl start employee-engagement",
        "sleep 10",
        "curl -f http://localhost:8080/actuator/health || exit 1"
    ]' \
    --output text

echo "Backend deployed successfully!"

# ===== DEPLOY FRONTEND =====
echo "Deploying frontend..."

# Sync to S3 with cache headers
aws s3 sync s3://${S3_BUCKET}/frontend/${BRANCH_NAME}/ \
    s3://${FRONTEND_BUCKET}/ \
    --delete \
    --cache-control "public, max-age=31536000" \
    --exclude "index.html"

# Upload index.html with no-cache
aws s3 cp s3://${S3_BUCKET}/frontend/${BRANCH_NAME}/index.html \
    s3://${FRONTEND_BUCKET}/index.html \
    --cache-control "no-cache, no-store, must-revalidate"

# Invalidate CloudFront cache
aws cloudfront create-invalidation \
    --distribution-id $CLOUDFRONT_ID \
    --paths "/*"

echo "Frontend deployed successfully!"

echo "====================================="
echo "Deployment to $ENVIRONMENT complete!"
echo "====================================="
```

### Step 3: Configure Pipeline in Jenkins

1. Create new **Multibranch Pipeline** job
2. **Name:** `employee-engagement-platform`
3. **Branch Sources → Add source → GitHub**
   - Credentials: Select `github-pat`
   - Repository HTTPS URL: Your repo URL
4. **Build Configuration:**
   - Mode: by Jenkinsfile
   - Script Path: `Jenkinsfile`
5. **Scan Repository Triggers:**
   - Interval: 1 hour (or use webhooks)
6. **Save** and let it scan

---

## Pipeline Stages Explained

| Stage | Purpose | When |
|-------|---------|------|
| Checkout | Clone code from GitHub | Always |
| Build Backend | Compile Java code | Always |
| Test Backend | Run JUnit tests | Always |
| Build Frontend | npm install + build | Always |
| Test Frontend | Run frontend tests | Always |
| Package | Create JAR, archive artifacts | Always |
| Upload Artifacts | Push to S3 | develop/main only |
| Deploy Staging | Deploy to staging | develop only |
| Approval | Wait for manual approval | main only |
| Deploy Production | Deploy to production | main only (after approval) |

---

## Verification

- [ ] Pipeline triggers on push to any branch
- [ ] Build Backend stage compiles successfully
- [ ] Test Backend stage runs JUnit tests
- [ ] Build Frontend stage creates dist folder
- [ ] Package stage creates JAR file
- [ ] Artifacts archived in Jenkins
- [ ] Push to develop triggers staging deploy
- [ ] Push to main waits for approval
- [ ] Approval unlocks production deploy

---

## Test the Pipeline

```bash
# Push to develop (triggers staging deploy)
git checkout develop
git push origin develop

# Watch Jenkins for automatic build

# Push to main (requires approval)
git checkout main
git merge develop
git push origin main

# Go to Jenkins and approve the deployment
```

---

## Learning Objectives

After completing this story, you should understand:
- [ ] Declarative pipeline syntax
- [ ] Pipeline stages and steps
- [ ] Conditional stage execution (`when`)
- [ ] Credentials injection
- [ ] Artifact archiving
- [ ] Manual approval gates
- [ ] Post-build actions
- [ ] Multibranch pipeline configuration
