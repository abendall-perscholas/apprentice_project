# STORY-042: Deployment Scripts and Automation

**Module:** AWS Foundations (312)  
**Date Range:** 4/10 - 4/16  
**Story Points:** 5

---

## What You're Building

Deployment scripts that automate the release process for both frontend and backend. These scripts are called by Jenkins and can also be run manually for hotfixes.

---

## Deliverables

| File | Purpose |
|------|---------|
| `scripts/deploy-frontend.sh` | Deploy React build to S3/CloudFront |
| `scripts/deploy-backend.sh` | Deploy JAR to EC2 via SSM |
| `scripts/rollback.sh` | Rollback to previous version |
| `scripts/health-check.sh` | Verify deployment success |
| `backend/appspec.yml` | AWS CodeDeploy configuration |

---

## Deployment Flow

```
┌─────────────────────────────────────────────────────────────────┐
│                      DEPLOYMENT PIPELINE                        │
│                                                                 │
│  ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐     │
│  │  Build  │───>│ Upload  │───>│ Deploy  │───>│ Verify  │     │
│  │         │    │ to S3   │    │         │    │ Health  │     │
│  └─────────┘    └─────────┘    └─────────┘    └─────────┘     │
│                                     │              │           │
│                                     ▼              ▼           │
│                              ┌─────────────────────────┐       │
│                              │  Success?               │       │
│                              │  ├── Yes → Complete ✓   │       │
│                              │  └── No  → Rollback ✗   │       │
│                              └─────────────────────────┘       │
└─────────────────────────────────────────────────────────────────┘

FRONTEND DEPLOYMENT:
┌─────────────────────────────────────────────────────────────────┐
│                                                                 │
│  1. npm run build                                               │
│          ↓                                                      │
│  2. aws s3 sync dist/ s3://frontend-bucket/                     │
│          ↓                                                      │
│  3. aws cloudfront create-invalidation                          │
│          ↓                                                      │
│  4. Verify site loads                                           │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘

BACKEND DEPLOYMENT:
┌─────────────────────────────────────────────────────────────────┐
│                                                                 │
│  1. mvn package                                                 │
│          ↓                                                      │
│  2. aws s3 cp app.jar s3://artifacts-bucket/                    │
│          ↓                                                      │
│  3. aws ssm send-command (download + restart on EC2)            │
│          ↓                                                      │
│  4. curl /actuator/health (verify)                              │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given the AWS infrastructure is provisioned
When I run the frontend deployment script
Then the React build must be uploaded to S3
And CloudFront cache must be invalidated
And the site must be accessible

Given the AWS infrastructure is provisioned
When I run the backend deployment script
Then the JAR must be uploaded to S3
And EC2 must download and run the new JAR
And health check must pass

Given a deployment fails health check
When I run the rollback script
Then the previous version must be restored
And the service must be healthy
```

---

## Your Task

### Step 1: Create Frontend Deployment Script

**File:** `scripts/deploy-frontend.sh`

```bash
#!/bin/bash
# ==================================================
# FRONTEND DEPLOYMENT SCRIPT
# ==================================================
set -e

# Configuration
ENVIRONMENT=${1:-staging}
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

# Load environment-specific config
case $ENVIRONMENT in
    staging)
        FRONTEND_BUCKET="employee-engagement-frontend-staging"
        CLOUDFRONT_ID="E1234567STAGING"  # Replace with actual ID
        ;;
    production)
        FRONTEND_BUCKET="employee-engagement-frontend-production"
        CLOUDFRONT_ID="E1234567PROD"  # Replace with actual ID
        ;;
    *)
        echo "Usage: $0 <staging|production>"
        exit 1
        ;;
esac

echo "========================================"
echo "Deploying frontend to $ENVIRONMENT"
echo "========================================"

# Step 1: Build frontend
echo "[1/4] Building frontend..."
cd "$PROJECT_ROOT/frontend"

if [ ! -d "node_modules" ]; then
    echo "Installing dependencies..."
    npm ci
fi

# Set environment for build
export VITE_API_URL="https://$(aws cloudfront list-distributions --query "DistributionList.Items[?Comment=='$ENVIRONMENT'].DomainName" --output text)/api"

npm run build

# Step 2: Upload to S3
echo "[2/4] Uploading to S3..."

# Upload assets with long cache (1 year)
aws s3 sync dist/ "s3://$FRONTEND_BUCKET/" \
    --delete \
    --cache-control "public, max-age=31536000" \
    --exclude "index.html" \
    --exclude "*.json"

# Upload index.html with no-cache (for SPA routing)
aws s3 cp dist/index.html "s3://$FRONTEND_BUCKET/index.html" \
    --cache-control "no-cache, no-store, must-revalidate"

# Upload config files with short cache
aws s3 sync dist/ "s3://$FRONTEND_BUCKET/" \
    --exclude "*" \
    --include "*.json" \
    --cache-control "public, max-age=3600"

# Step 3: Invalidate CloudFront cache
echo "[3/4] Invalidating CloudFront cache..."
INVALIDATION_ID=$(aws cloudfront create-invalidation \
    --distribution-id "$CLOUDFRONT_ID" \
    --paths "/*" \
    --query "Invalidation.Id" \
    --output text)

echo "Invalidation ID: $INVALIDATION_ID"

# Step 4: Verify deployment
echo "[4/4] Verifying deployment..."
SITE_URL="https://$(aws cloudfront get-distribution --id "$CLOUDFRONT_ID" --query "Distribution.DomainName" --output text)"

sleep 5  # Wait for propagation

if curl -sf "$SITE_URL" > /dev/null; then
    echo "✓ Frontend deployed successfully!"
    echo "  URL: $SITE_URL"
else
    echo "✗ Frontend verification failed!"
    exit 1
fi

echo "========================================"
echo "Frontend deployment complete!"
echo "========================================"
```

### Step 2: Create Backend Deployment Script

**File:** `scripts/deploy-backend.sh`

```bash
#!/bin/bash
# ==================================================
# BACKEND DEPLOYMENT SCRIPT
# ==================================================
set -e

# Configuration
ENVIRONMENT=${1:-staging}
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

# Load environment-specific config
case $ENVIRONMENT in
    staging)
        EC2_INSTANCE_ID="i-staging12345"  # Replace with actual
        ARTIFACTS_BUCKET="employee-engagement-artifacts-staging"
        ;;
    production)
        EC2_INSTANCE_ID="i-prod12345"  # Replace with actual
        ARTIFACTS_BUCKET="employee-engagement-artifacts-production"
        ;;
    *)
        echo "Usage: $0 <staging|production>"
        exit 1
        ;;
esac

TIMESTAMP=$(date +%Y%m%d-%H%M%S)
JAR_NAME="app-$TIMESTAMP.jar"

echo "========================================"
echo "Deploying backend to $ENVIRONMENT"
echo "========================================"

# Step 1: Build backend
echo "[1/5] Building backend..."
cd "$PROJECT_ROOT/backend"

mvn clean package -DskipTests -Pprod

JAR_PATH=$(find target -name "*.jar" -not -name "*-sources.jar" | head -1)
if [ -z "$JAR_PATH" ]; then
    echo "Error: No JAR file found!"
    exit 1
fi

# Step 2: Upload to S3
echo "[2/5] Uploading to S3..."
aws s3 cp "$JAR_PATH" "s3://$ARTIFACTS_BUCKET/backend/$JAR_NAME"
aws s3 cp "$JAR_PATH" "s3://$ARTIFACTS_BUCKET/backend/latest.jar"

# Save the version for rollback
echo "$JAR_NAME" | aws s3 cp - "s3://$ARTIFACTS_BUCKET/backend/current-version.txt"

# Step 3: Deploy to EC2 via SSM
echo "[3/5] Deploying to EC2..."
COMMAND_ID=$(aws ssm send-command \
    --instance-ids "$EC2_INSTANCE_ID" \
    --document-name "AWS-RunShellScript" \
    --comment "Deploy $JAR_NAME" \
    --parameters "commands=[
        'set -e',
        'cd /opt/employee-engagement',
        'echo Backing up current version...',
        'cp -f app.jar app-previous.jar 2>/dev/null || true',
        'echo Downloading new version...',
        'aws s3 cp s3://$ARTIFACTS_BUCKET/backend/latest.jar app-new.jar',
        'echo Stopping service...',
        'sudo systemctl stop employee-engagement || true',
        'echo Installing new version...',
        'mv app-new.jar app.jar',
        'echo Starting service...',
        'sudo systemctl start employee-engagement',
        'echo Waiting for startup...',
        'sleep 15'
    ]" \
    --query "Command.CommandId" \
    --output text)

echo "SSM Command ID: $COMMAND_ID"

# Step 4: Wait for command completion
echo "[4/5] Waiting for deployment..."
aws ssm wait command-executed \
    --command-id "$COMMAND_ID" \
    --instance-id "$EC2_INSTANCE_ID" || true

# Get command status
STATUS=$(aws ssm get-command-invocation \
    --command-id "$COMMAND_ID" \
    --instance-id "$EC2_INSTANCE_ID" \
    --query "Status" \
    --output text)

if [ "$STATUS" != "Success" ]; then
    echo "✗ Deployment command failed! Status: $STATUS"
    echo "Running rollback..."
    "$SCRIPT_DIR/rollback.sh" "$ENVIRONMENT"
    exit 1
fi

# Step 5: Health check
echo "[5/5] Running health check..."
"$SCRIPT_DIR/health-check.sh" "$ENVIRONMENT"

if [ $? -ne 0 ]; then
    echo "✗ Health check failed! Rolling back..."
    "$SCRIPT_DIR/rollback.sh" "$ENVIRONMENT"
    exit 1
fi

echo "========================================"
echo "✓ Backend deployed successfully!"
echo "  Version: $JAR_NAME"
echo "========================================"
```

### Step 3: Create Health Check Script

**File:** `scripts/health-check.sh`

```bash
#!/bin/bash
# ==================================================
# HEALTH CHECK SCRIPT
# ==================================================
set -e

ENVIRONMENT=${1:-staging}
MAX_ATTEMPTS=10
SLEEP_SECONDS=5

# Load environment-specific config
case $ENVIRONMENT in
    staging)
        HEALTH_URL="http://internal-alb-staging.example.com:8080/actuator/health"
        ;;
    production)
        HEALTH_URL="http://internal-alb-prod.example.com:8080/actuator/health"
        ;;
    *)
        echo "Usage: $0 <staging|production>"
        exit 1
        ;;
esac

echo "Health checking: $HEALTH_URL"

for i in $(seq 1 $MAX_ATTEMPTS); do
    echo "Attempt $i of $MAX_ATTEMPTS..."
    
    RESPONSE=$(curl -sf "$HEALTH_URL" 2>/dev/null || echo "")
    
    if [ -n "$RESPONSE" ]; then
        STATUS=$(echo "$RESPONSE" | jq -r '.status' 2>/dev/null || echo "")
        
        if [ "$STATUS" = "UP" ]; then
            echo "✓ Health check passed!"
            echo "  Response: $RESPONSE"
            exit 0
        fi
    fi
    
    if [ $i -lt $MAX_ATTEMPTS ]; then
        echo "  Not healthy yet. Waiting ${SLEEP_SECONDS}s..."
        sleep $SLEEP_SECONDS
    fi
done

echo "✗ Health check failed after $MAX_ATTEMPTS attempts"
exit 1
```

### Step 4: Create Rollback Script

**File:** `scripts/rollback.sh`

```bash
#!/bin/bash
# ==================================================
# ROLLBACK SCRIPT
# ==================================================
set -e

ENVIRONMENT=${1:-staging}
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

# Load environment-specific config
case $ENVIRONMENT in
    staging)
        EC2_INSTANCE_ID="i-staging12345"
        ARTIFACTS_BUCKET="employee-engagement-artifacts-staging"
        ;;
    production)
        EC2_INSTANCE_ID="i-prod12345"
        ARTIFACTS_BUCKET="employee-engagement-artifacts-production"
        ;;
    *)
        echo "Usage: $0 <staging|production>"
        exit 1
        ;;
esac

echo "========================================"
echo "Rolling back $ENVIRONMENT"
echo "========================================"

# Option 1: Rollback to previous local version
echo "[1/3] Rolling back on EC2..."
COMMAND_ID=$(aws ssm send-command \
    --instance-ids "$EC2_INSTANCE_ID" \
    --document-name "AWS-RunShellScript" \
    --comment "Rollback deployment" \
    --parameters "commands=[
        'set -e',
        'cd /opt/employee-engagement',
        'if [ -f app-previous.jar ]; then',
        '  echo Rolling back to previous version...',
        '  sudo systemctl stop employee-engagement || true',
        '  cp app.jar app-failed.jar',
        '  mv app-previous.jar app.jar',
        '  sudo systemctl start employee-engagement',
        '  sleep 15',
        'else',
        '  echo No previous version found!',
        '  exit 1',
        'fi'
    ]" \
    --query "Command.CommandId" \
    --output text)

echo "SSM Command ID: $COMMAND_ID"

# Wait for completion
echo "[2/3] Waiting for rollback..."
aws ssm wait command-executed \
    --command-id "$COMMAND_ID" \
    --instance-id "$EC2_INSTANCE_ID" || true

STATUS=$(aws ssm get-command-invocation \
    --command-id "$COMMAND_ID" \
    --instance-id "$EC2_INSTANCE_ID" \
    --query "Status" \
    --output text)

if [ "$STATUS" != "Success" ]; then
    echo "✗ Rollback command failed! Status: $STATUS"
    exit 1
fi

# Health check
echo "[3/3] Verifying rollback..."
"$SCRIPT_DIR/health-check.sh" "$ENVIRONMENT"

if [ $? -eq 0 ]; then
    echo "========================================"
    echo "✓ Rollback successful!"
    echo "========================================"
else
    echo "========================================"
    echo "✗ Rollback verification failed!"
    echo "  Manual intervention required."
    echo "========================================"
    exit 1
fi
```

### Step 5: Create AppSpec for CodeDeploy (Optional)

**File:** `backend/appspec.yml`

```yaml
# AWS CodeDeploy Application Specification
# This file defines the deployment lifecycle hooks
version: 0.0
os: linux

files:
  - source: /target/*.jar
    destination: /opt/employee-engagement/

hooks:
  BeforeInstall:
    - location: scripts/before_install.sh
      timeout: 60
      runas: root

  AfterInstall:
    - location: scripts/after_install.sh
      timeout: 120
      runas: root

  ApplicationStart:
    - location: scripts/start_server.sh
      timeout: 60
      runas: root

  ValidateService:
    - location: scripts/validate_service.sh
      timeout: 120
      runas: root
```

### Step 6: Create CodeDeploy Hook Scripts

**File:** `backend/scripts/before_install.sh`

```bash
#!/bin/bash
set -e

echo "=== Before Install ==="

# Stop existing service
systemctl stop employee-engagement || true

# Backup current version
if [ -f /opt/employee-engagement/app.jar ]; then
    cp /opt/employee-engagement/app.jar /opt/employee-engagement/app-previous.jar
fi

echo "=== Before Install Complete ==="
```

**File:** `backend/scripts/after_install.sh`

```bash
#!/bin/bash
set -e

echo "=== After Install ==="

cd /opt/employee-engagement

# Find and rename the new JAR
NEW_JAR=$(find . -name "*.jar" -newer app-previous.jar 2>/dev/null | head -1)
if [ -n "$NEW_JAR" ]; then
    mv "$NEW_JAR" app.jar
fi

# Set permissions
chown ec2-user:ec2-user app.jar
chmod 644 app.jar

echo "=== After Install Complete ==="
```

**File:** `backend/scripts/start_server.sh`

```bash
#!/bin/bash
set -e

echo "=== Starting Server ==="

systemctl start employee-engagement

# Wait for startup
sleep 10

echo "=== Server Started ==="
```

**File:** `backend/scripts/validate_service.sh`

```bash
#!/bin/bash
set -e

echo "=== Validating Service ==="

MAX_ATTEMPTS=12
SLEEP_SECONDS=5

for i in $(seq 1 $MAX_ATTEMPTS); do
    echo "Health check attempt $i..."
    
    if curl -sf http://localhost:8080/actuator/health | grep -q '"status":"UP"'; then
        echo "=== Service Healthy ==="
        exit 0
    fi
    
    sleep $SLEEP_SECONDS
done

echo "=== Service Validation Failed ==="
exit 1
```

---

## Usage Examples

```bash
# Deploy frontend to staging
./scripts/deploy-frontend.sh staging

# Deploy backend to staging
./scripts/deploy-backend.sh staging

# Deploy to production
./scripts/deploy-frontend.sh production
./scripts/deploy-backend.sh production

# Rollback if something goes wrong
./scripts/rollback.sh staging

# Check health manually
./scripts/health-check.sh staging
```

---

## Verification

- [ ] Frontend script uploads to S3 correctly
- [ ] Frontend script invalidates CloudFront
- [ ] Backend script uploads JAR to S3
- [ ] Backend script deploys via SSM
- [ ] Health check verifies deployment
- [ ] Rollback restores previous version
- [ ] Scripts handle errors gracefully

---

## Integration with Jenkins

In your Jenkinsfile, call these scripts:

```groovy
stage('Deploy to Staging') {
    when { branch 'develop' }
    steps {
        sh './scripts/deploy-backend.sh staging'
        sh './scripts/deploy-frontend.sh staging'
    }
}

stage('Deploy to Production') {
    when { branch 'main' }
    steps {
        sh './scripts/deploy-backend.sh production'
        sh './scripts/deploy-frontend.sh production'
    }
}
```

---

## Learning Objectives

After completing this story, you should understand:
- [ ] Shell scripting for deployment automation
- [ ] S3 sync with cache headers
- [ ] CloudFront cache invalidation
- [ ] SSM for remote command execution
- [ ] Health check patterns
- [ ] Rollback strategies
- [ ] AWS CodeDeploy lifecycle hooks
