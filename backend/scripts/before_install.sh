#!/bin/bash
# ═══════════════════════════════════════════════════════════════════════════════
# BEFORE INSTALL SCRIPT - Prepare environment for deployment
# ═══════════════════════════════════════════════════════════════════════════════
#
# INSTRUCTOR NOTES - See Lesson 311.3: AWS CodePipeline
#
# This script runs before files are copied during deployment.
# It prepares the EC2 instance for the new application version.
#
# ═══════════════════════════════════════════════════════════════════════════════

set -e

APP_NAME="employee-engagement"
APP_DIR="/opt/${APP_NAME}"
LOG_DIR="/var/log/${APP_NAME}"

echo "$(date): Running before_install script..."

# Create application directory if it doesn't exist
if [ ! -d "$APP_DIR" ]; then
    echo "Creating application directory: $APP_DIR"
    mkdir -p $APP_DIR
    chown ec2-user:ec2-user $APP_DIR
fi

# Create log directory if it doesn't exist
if [ ! -d "$LOG_DIR" ]; then
    echo "Creating log directory: $LOG_DIR"
    mkdir -p $LOG_DIR
    chown ec2-user:ec2-user $LOG_DIR
fi

# Clean up old deployment artifacts (keep the JAR for rollback)
if [ -f "$APP_DIR/application.jar" ]; then
    echo "Backing up current JAR for rollback..."
    cp $APP_DIR/application.jar $APP_DIR/application.jar.bak
fi

# Remove old scripts (they'll be replaced)
rm -rf $APP_DIR/scripts

echo "$(date): Before install completed successfully"
exit 0
