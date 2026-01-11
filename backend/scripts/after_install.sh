#!/bin/bash
# ═══════════════════════════════════════════════════════════════════════════════
# AFTER INSTALL SCRIPT - Configure application after file copy
# ═══════════════════════════════════════════════════════════════════════════════
#
# INSTRUCTOR NOTES - See Lesson 311.3: AWS CodePipeline
#
# This script runs after files are copied during deployment.
# It configures the application for the target environment.
#
# CAPSTONE REQUIREMENT:
# "Store secrets in SSM Parameter Store (not in code)"
#
# ═══════════════════════════════════════════════════════════════════════════════

set -e

APP_NAME="employee-engagement"
APP_DIR="/opt/${APP_NAME}"
LOG_DIR="/var/log/${APP_NAME}"
REGION="us-east-1"

echo "$(date): Running after_install script..." >> $LOG_DIR/deploy.log

# Make scripts executable
chmod +x $APP_DIR/scripts/*.sh

# ─────────────────────────────────────────────────────────────────────────────
# RETRIEVE SECRETS FROM SSM PARAMETER STORE (CAPSTONE REQUIREMENT)
# ─────────────────────────────────────────────────────────────────────────────
echo "$(date): Retrieving secrets from SSM Parameter Store..." >> $LOG_DIR/deploy.log

# Create environment file with secrets
# Note: In production, use AWS SDK in the application instead
cat > $APP_DIR/.env << EOF
# Database configuration (from SSM)
DB_HOST=$(aws ssm get-parameter --name "/${APP_NAME}/prod/db-host" --region $REGION --query "Parameter.Value" --output text 2>/dev/null || echo "localhost")
DB_NAME=$(aws ssm get-parameter --name "/${APP_NAME}/prod/db-name" --region $REGION --query "Parameter.Value" --output text 2>/dev/null || echo "employee_engagement")
DB_USERNAME=$(aws ssm get-parameter --name "/${APP_NAME}/prod/db-username" --region $REGION --query "Parameter.Value" --output text 2>/dev/null || echo "admin")
DB_PASSWORD=$(aws ssm get-parameter --name "/${APP_NAME}/prod/db-password" --with-decryption --region $REGION --query "Parameter.Value" --output text 2>/dev/null || echo "")

# JWT configuration (from SSM)
JWT_SECRET=$(aws ssm get-parameter --name "/${APP_NAME}/prod/jwt-secret" --with-decryption --region $REGION --query "Parameter.Value" --output text 2>/dev/null || echo "")
JWT_EXPIRATION=86400000

# Application configuration
SPRING_PROFILES_ACTIVE=prod
SERVER_PORT=8080
EOF

# Secure the environment file
chmod 600 $APP_DIR/.env
chown ec2-user:ec2-user $APP_DIR/.env

echo "$(date): After install completed successfully" >> $LOG_DIR/deploy.log
exit 0
