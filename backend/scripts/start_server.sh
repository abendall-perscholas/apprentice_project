#!/bin/bash
# ═══════════════════════════════════════════════════════════════════════════════
# START SERVER SCRIPT - Start Spring Boot application
# ═══════════════════════════════════════════════════════════════════════════════
#
# INSTRUCTOR NOTES - See Lesson 311.3: AWS CodePipeline
#
# This script starts the Spring Boot application during deployment.
# It configures JVM options and starts the process in the background.
#
# CAPSTONE REQUIREMENT:
# "Deploy Spring Boot application to EC2"
#
# ═══════════════════════════════════════════════════════════════════════════════

set -e

APP_NAME="employee-engagement"
APP_DIR="/opt/${APP_NAME}"
LOG_DIR="/var/log/${APP_NAME}"
PID_FILE="${APP_DIR}/app.pid"

echo "$(date): Starting ${APP_NAME} application..." >> $LOG_DIR/deploy.log

# Change to application directory
cd $APP_DIR

# Load environment variables
if [ -f .env ]; then
    export $(cat .env | grep -v '^#' | xargs)
fi

# ─────────────────────────────────────────────────────────────────────────────
# JVM OPTIONS - Configure for production
# ─────────────────────────────────────────────────────────────────────────────
# Note: Adjust memory settings based on EC2 instance size
# t2.micro: -Xmx256m, t2.small: -Xmx512m, t2.medium: -Xmx1024m

JVM_OPTS="-Xms256m -Xmx512m"
JVM_OPTS="$JVM_OPTS -XX:+UseG1GC"
JVM_OPTS="$JVM_OPTS -XX:+HeapDumpOnOutOfMemoryError"
JVM_OPTS="$JVM_OPTS -XX:HeapDumpPath=${LOG_DIR}/heap-dump.hprof"

# ─────────────────────────────────────────────────────────────────────────────
# SPRING BOOT OPTIONS
# ─────────────────────────────────────────────────────────────────────────────
SPRING_OPTS="--spring.profiles.active=${SPRING_PROFILES_ACTIVE:-prod}"
SPRING_OPTS="$SPRING_OPTS --server.port=${SERVER_PORT:-8080}"

# Database configuration
if [ -n "$DB_HOST" ]; then
    SPRING_OPTS="$SPRING_OPTS --spring.datasource.url=jdbc:mysql://${DB_HOST}:3306/${DB_NAME}"
    SPRING_OPTS="$SPRING_OPTS --spring.datasource.username=${DB_USERNAME}"
    SPRING_OPTS="$SPRING_OPTS --spring.datasource.password=${DB_PASSWORD}"
fi

# JWT configuration
if [ -n "$JWT_SECRET" ]; then
    SPRING_OPTS="$SPRING_OPTS --jwt.secret=${JWT_SECRET}"
    SPRING_OPTS="$SPRING_OPTS --jwt.expiration=${JWT_EXPIRATION:-86400000}"
fi

# ─────────────────────────────────────────────────────────────────────────────
# START APPLICATION
# ─────────────────────────────────────────────────────────────────────────────
echo "$(date): Starting with JVM_OPTS: $JVM_OPTS" >> $LOG_DIR/deploy.log
echo "$(date): Starting with SPRING_OPTS: $SPRING_OPTS" >> $LOG_DIR/deploy.log

nohup java $JVM_OPTS -jar application.jar $SPRING_OPTS \
    > $LOG_DIR/app.log 2>&1 &

# Save PID for later shutdown
PID=$!
echo $PID > $PID_FILE

echo "$(date): Application started with PID $PID" >> $LOG_DIR/deploy.log

# Wait a moment for startup
sleep 5

# Verify process is running
if ps -p $PID > /dev/null 2>&1; then
    echo "$(date): Application startup successful" >> $LOG_DIR/deploy.log
    exit 0
else
    echo "$(date): ERROR - Application failed to start" >> $LOG_DIR/deploy.log
    exit 1
fi
