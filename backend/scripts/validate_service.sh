#!/bin/bash
# ═══════════════════════════════════════════════════════════════════════════════
# VALIDATE SERVICE SCRIPT - Health check after deployment
# ═══════════════════════════════════════════════════════════════════════════════
#
# INSTRUCTOR NOTES - See Lesson 311.3: AWS CodePipeline
#
# This script validates that the application is healthy after deployment.
# It's called during the ValidateService lifecycle event.
#
# CAPSTONE REQUIREMENT:
# "Configure CloudWatch Logs for application logs" - Health checks are monitored
#
# ═══════════════════════════════════════════════════════════════════════════════

set -e

APP_NAME="employee-engagement"
LOG_DIR="/var/log/${APP_NAME}"
PORT=${SERVER_PORT:-8080}
MAX_RETRIES=30
RETRY_INTERVAL=5

echo "$(date): Validating service health..." >> $LOG_DIR/deploy.log

# ─────────────────────────────────────────────────────────────────────────────
# HEALTH CHECK - Spring Boot Actuator endpoint
# ─────────────────────────────────────────────────────────────────────────────
# Note: Ensure actuator health endpoint is exposed in application.properties
# management.endpoints.web.exposure.include=health,info

HEALTH_URL="http://localhost:${PORT}/actuator/health"

for i in $(seq 1 $MAX_RETRIES); do
    echo "$(date): Health check attempt $i of $MAX_RETRIES..." >> $LOG_DIR/deploy.log
    
    # Check health endpoint
    HTTP_STATUS=$(curl -s -o /dev/null -w "%{http_code}" $HEALTH_URL 2>/dev/null || echo "000")
    
    if [ "$HTTP_STATUS" = "200" ]; then
        # Get health details
        HEALTH_RESPONSE=$(curl -s $HEALTH_URL)
        echo "$(date): Health check passed! Response: $HEALTH_RESPONSE" >> $LOG_DIR/deploy.log
        
        # Verify database connectivity (if applicable)
        if echo "$HEALTH_RESPONSE" | grep -q '"db":'; then
            DB_STATUS=$(echo "$HEALTH_RESPONSE" | grep -o '"db":{[^}]*}' | grep -o '"status":"[^"]*"' | cut -d'"' -f4)
            if [ "$DB_STATUS" != "UP" ]; then
                echo "$(date): WARNING - Database status: $DB_STATUS" >> $LOG_DIR/deploy.log
            fi
        fi
        
        echo "$(date): Service validation PASSED" >> $LOG_DIR/deploy.log
        exit 0
    fi
    
    echo "$(date): Health check returned HTTP $HTTP_STATUS, retrying in ${RETRY_INTERVAL}s..." >> $LOG_DIR/deploy.log
    sleep $RETRY_INTERVAL
done

# ─────────────────────────────────────────────────────────────────────────────
# FAILURE HANDLING
# ─────────────────────────────────────────────────────────────────────────────
echo "$(date): ERROR - Service validation FAILED after $MAX_RETRIES attempts" >> $LOG_DIR/deploy.log

# Log last 50 lines of application log for debugging
echo "$(date): Last 50 lines of application log:" >> $LOG_DIR/deploy.log
tail -50 $LOG_DIR/app.log >> $LOG_DIR/deploy.log 2>/dev/null || echo "No app log found"

exit 1
