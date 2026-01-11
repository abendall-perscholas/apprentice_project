#!/bin/bash
# ═══════════════════════════════════════════════════════════════════════════════
# STOP SERVER SCRIPT - Gracefully stop Spring Boot application
# ═══════════════════════════════════════════════════════════════════════════════
#
# INSTRUCTOR NOTES - See Lesson 311.3: AWS CodePipeline
#
# This script is called during the ApplicationStop lifecycle event.
# It gracefully stops the running Spring Boot application.
#
# ═══════════════════════════════════════════════════════════════════════════════

set -e

APP_NAME="employee-engagement"
PID_FILE="/opt/${APP_NAME}/app.pid"
LOG_FILE="/var/log/${APP_NAME}/deploy.log"

echo "$(date): Stopping ${APP_NAME} application..." >> $LOG_FILE

# Find and stop the Java process
if [ -f "$PID_FILE" ]; then
    PID=$(cat $PID_FILE)
    if ps -p $PID > /dev/null 2>&1; then
        echo "$(date): Stopping process $PID..." >> $LOG_FILE
        kill $PID
        
        # Wait for graceful shutdown (Spring Boot default is 30 seconds)
        sleep 10
        
        # Force kill if still running
        if ps -p $PID > /dev/null 2>&1; then
            echo "$(date): Force killing process $PID..." >> $LOG_FILE
            kill -9 $PID
        fi
    fi
    rm -f $PID_FILE
else
    # Fallback: find by process name
    pkill -f 'java.*application.jar' || true
fi

echo "$(date): Application stopped successfully" >> $LOG_FILE
exit 0
