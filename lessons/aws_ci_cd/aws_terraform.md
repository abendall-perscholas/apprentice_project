# AWS Foundations and Full-Stack Deployment

## Module 312: AWS & Terraform

### Overview

This module teaches how to deploy the Employee Engagement Platform to AWS using Infrastructure as Code (Terraform). Students will learn cloud architecture best practices, security principles, and automated provisioning.

---

## Lesson Structure

### Lesson 312.1: AWS Cloud Fundamentals
**Topics:**
- AWS Global Infrastructure (Regions, AZs)
- Core Services Overview (VPC, EC2, RDS, S3)
- IAM and Security Best Practices
- AWS Free Tier and Cost Management

**Project Application:**
- Understand where each component of our app will live
- Plan the network architecture for security

---

### Lesson 312.2: Virtual Private Cloud (VPC)
**Topics:**
- VPC Design and CIDR Blocks
- Public vs Private Subnets
- Internet Gateway and NAT Gateway
- Route Tables and Network ACLs

**Project Application:**
- Create isolated network for application
- Public subnets for ALB only
- Private subnets for backend and database

---

### Lesson 312.3: EC2 and Application Deployment
**Topics:**
- EC2 Instance Types and AMIs
- Security Groups (Stateful Firewall)
- User Data Scripts for Bootstrapping
- IAM Roles for EC2

**Project Application:**
- Deploy Spring Boot backend in private subnet
- Configure security groups for ALB → Backend → RDS
- Use SSM Session Manager for secure access

---

### Lesson 312.4: RDS Database
**Topics:**
- RDS MySQL Configuration
- Multi-AZ Deployments
- Automated Backups
- Secrets Management

**Project Application:**
- Deploy MySQL in private subnet
- Configure security for backend-only access
- Store credentials in AWS Secrets Manager

---

### Lesson 312.5: S3 and CloudFront
**Topics:**
- S3 Static Website Hosting
- CloudFront CDN
- Origin Access Control
- HTTPS and Custom Domains

**Project Application:**
- Host React frontend in S3
- Serve via CloudFront for performance
- Route API requests to backend ALB

---

### Lesson 312.6: Terraform Infrastructure as Code
**Topics:**
- Terraform Basics (HCL Syntax)
- Resources, Variables, Outputs
- State Management
- Terraform Workflow (init, plan, apply)

**Project Application:**
- Write Terraform for entire infrastructure
- Use variables for environment separation
- Manage state for team collaboration

---

## Architecture Best Practices

### Security Layers (Defense in Depth)

```
Internet
    │
    ▼
┌─────────────────────────────────────────────┐
│           CloudFront (CDN)                  │  ← HTTPS, DDoS Protection
│   - Serves frontend static files            │
│   - Routes /api/* to ALB                    │
└─────────────────────────────────────────────┘
                    │
                    ▼
┌─────────────────────────────────────────────┐
│      Application Load Balancer (ALB)        │  ← Public Subnet
│   - HTTPS termination                       │
│   - Routes to backend targets               │
│   - Security Group: 443 from internet       │
└─────────────────────────────────────────────┘
                    │
                    ▼
┌─────────────────────────────────────────────┐
│      EC2 Backend (Spring Boot)              │  ← Private Subnet
│   - No public IP                            │
│   - Security Group: 8080 from ALB only      │
│   - Internet via NAT Gateway (outbound)     │
└─────────────────────────────────────────────┘
                    │
                    ▼
┌─────────────────────────────────────────────┐
│      RDS MySQL Database                     │  ← Private Subnet
│   - No public access                        │
│   - Security Group: 3306 from backend only  │
│   - Encrypted at rest                       │
└─────────────────────────────────────────────┘
```

### Why This Architecture?

| Component | Subnet | Why |
|-----------|--------|-----|
| CloudFront | Global Edge | CDN for performance, DDoS protection |
| ALB | Public | Needs internet-facing endpoint |
| Backend EC2 | **Private** | No direct internet access = reduced attack surface |
| RDS MySQL | **Private** | Database should never be public |
| NAT Gateway | Public | Allows private instances to reach internet (updates, etc.) |

---

## Key Terraform Files

### Project Structure
```
terraform/
├── main.tf              # Provider configuration
├── variables.tf         # Input variables
├── outputs.tf           # Output values
├── vpc.tf               # VPC, subnets, gateways
├── security_groups.tf   # Firewall rules
├── rds.tf               # MySQL database
├── ec2.tf               # Backend servers
├── alb.tf               # Load balancer
├── s3_frontend.tf       # S3 + CloudFront
├── iam.tf               # Roles and policies
├── cloudwatch.tf        # Monitoring, alarms, dashboards
└── environments/
    ├── dev.tfvars
    ├── staging.tfvars
    └── prod.tfvars
```

---

## Lab Exercises

### Lab 312.1: Create VPC with Public and Private Subnets
- Provision VPC, subnets, IGW, NAT Gateway
- Verify routing table configuration

### Lab 312.2: Deploy RDS in Private Subnet
- Create RDS MySQL instance
- Configure security groups
- Test connection from EC2 in same VPC

### Lab 312.3: Deploy Backend to Private Subnet
- Launch EC2 without public IP
- Configure ALB to route traffic
- Verify backend accessible only via ALB

### Lab 312.4: Host Frontend on S3 + CloudFront
- Build React app
- Deploy to S3
- Configure CloudFront distribution
- Test full application flow

### Lab 312.5: CloudWatch Monitoring & Alarms
- Configure CloudWatch Logs for Spring Boot application
- Create CloudWatch metrics dashboard
- Set up alarms for critical metrics
- Configure AWS Budgets for cost management

---

## Lesson 312.7: CloudWatch Monitoring & Observability

### Learning Objectives
- Configure CloudWatch Logs for application logging
- Create custom CloudWatch dashboards
- Set up alarms for critical metrics (CPU, memory, errors)
- Configure AWS Budgets with spending alerts

### Lecture Content

#### Why Monitoring Matters

```
Without Monitoring                 With Monitoring
──────────────────                ────────────────
"Is the app working?" 🤷          Real-time health visibility ✓
Find issues after users complain  Proactive alerting ✓
Guess at performance problems     Data-driven optimization ✓
Surprise AWS bills                Budget alerts before overspend ✓
```

#### CloudWatch Logs Configuration

**Spring Boot Logging to CloudWatch:**

```properties
# application-prod.properties

# CloudWatch Logs configuration
logging.level.root=INFO
logging.level.com.engagement=DEBUG
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n

# Use AWS CloudWatch Logs agent or configure in EC2 user data
```

**CloudWatch Logs Agent Configuration:**

```json
// /opt/aws/amazon-cloudwatch-agent/etc/amazon-cloudwatch-agent.json
{
  "logs": {
    "logs_collected": {
      "files": {
        "collect_list": [
          {
            "file_path": "/var/log/engagement-platform.log",
            "log_group_name": "/engagement-platform/application",
            "log_stream_name": "{instance_id}",
            "timezone": "UTC"
          },
          {
            "file_path": "/var/log/messages",
            "log_group_name": "/engagement-platform/system",
            "log_stream_name": "{instance_id}"
          }
        ]
      }
    }
  },
  "metrics": {
    "namespace": "EngagementPlatform",
    "metrics_collected": {
      "mem": {
        "measurement": ["mem_used_percent"]
      },
      "disk": {
        "measurement": ["disk_used_percent"],
        "resources": ["/"]
      }
    }
  }
}
```

#### Terraform CloudWatch Configuration

```hcl
# cloudwatch.tf

# Log Group for Application Logs
resource "aws_cloudwatch_log_group" "app_logs" {
  name              = "/engagement-platform/application"
  retention_in_days = 30

  tags = {
    Application = "engagement-platform"
    Environment = var.environment
  }
}

# CloudWatch Dashboard
resource "aws_cloudwatch_dashboard" "main" {
  dashboard_name = "engagement-platform-${var.environment}"

  dashboard_body = jsonencode({
    widgets = [
      {
        type   = "metric"
        x      = 0
        y      = 0
        width  = 12
        height = 6
        properties = {
          title  = "EC2 CPU Utilization"
          region = var.aws_region
          metrics = [
            ["AWS/EC2", "CPUUtilization", "InstanceId", aws_instance.backend.id]
          ]
          period = 300
          stat   = "Average"
        }
      },
      {
        type   = "metric"
        x      = 12
        y      = 0
        width  = 12
        height = 6
        properties = {
          title  = "RDS CPU Utilization"
          region = var.aws_region
          metrics = [
            ["AWS/RDS", "CPUUtilization", "DBInstanceIdentifier", aws_db_instance.main.identifier]
          ]
          period = 300
          stat   = "Average"
        }
      },
      {
        type   = "metric"
        x      = 0
        y      = 6
        width  = 12
        height = 6
        properties = {
          title  = "RDS Database Connections"
          region = var.aws_region
          metrics = [
            ["AWS/RDS", "DatabaseConnections", "DBInstanceIdentifier", aws_db_instance.main.identifier]
          ]
          period = 300
          stat   = "Average"
        }
      },
      {
        type   = "metric"
        x      = 12
        y      = 6
        width  = 12
        height = 6
        properties = {
          title  = "Application Load Balancer Request Count"
          region = var.aws_region
          metrics = [
            ["AWS/ApplicationELB", "RequestCount", "LoadBalancer", aws_lb.main.arn_suffix]
          ]
          period = 300
          stat   = "Sum"
        }
      },
      {
        type   = "log"
        x      = 0
        y      = 12
        width  = 24
        height = 6
        properties = {
          title  = "Application Errors (Last Hour)"
          region = var.aws_region
          query  = "SOURCE '/engagement-platform/application' | filter @message like /ERROR/ | sort @timestamp desc | limit 50"
        }
      }
    ]
  })
}

# CPU Utilization Alarm
resource "aws_cloudwatch_metric_alarm" "cpu_high" {
  alarm_name          = "engagement-platform-cpu-high"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = 2
  metric_name         = "CPUUtilization"
  namespace           = "AWS/EC2"
  period              = 300
  statistic           = "Average"
  threshold           = 80
  alarm_description   = "EC2 CPU utilization exceeds 80%"
  
  dimensions = {
    InstanceId = aws_instance.backend.id
  }
  
  alarm_actions = [aws_sns_topic.alerts.arn]
  ok_actions    = [aws_sns_topic.alerts.arn]

  tags = {
    Application = "engagement-platform"
    Environment = var.environment
  }
}

# RDS Storage Alarm
resource "aws_cloudwatch_metric_alarm" "rds_storage_low" {
  alarm_name          = "engagement-platform-rds-storage-low"
  comparison_operator = "LessThanThreshold"
  evaluation_periods  = 1
  metric_name         = "FreeStorageSpace"
  namespace           = "AWS/RDS"
  period              = 300
  statistic           = "Average"
  threshold           = 5000000000  # 5 GB in bytes
  alarm_description   = "RDS free storage space below 5 GB"
  
  dimensions = {
    DBInstanceIdentifier = aws_db_instance.main.identifier
  }
  
  alarm_actions = [aws_sns_topic.alerts.arn]

  tags = {
    Application = "engagement-platform"
    Environment = var.environment
  }
}

# Application Error Rate Alarm (Log-based)
resource "aws_cloudwatch_log_metric_filter" "error_count" {
  name           = "ApplicationErrors"
  pattern        = "ERROR"
  log_group_name = aws_cloudwatch_log_group.app_logs.name

  metric_transformation {
    name      = "ErrorCount"
    namespace = "EngagementPlatform"
    value     = "1"
  }
}

resource "aws_cloudwatch_metric_alarm" "error_rate_high" {
  alarm_name          = "engagement-platform-error-rate-high"
  comparison_operator = "GreaterThanThreshold"
  evaluation_periods  = 2
  metric_name         = "ErrorCount"
  namespace           = "EngagementPlatform"
  period              = 300
  statistic           = "Sum"
  threshold           = 10
  alarm_description   = "More than 10 application errors in 5 minutes"
  
  alarm_actions = [aws_sns_topic.alerts.arn]

  tags = {
    Application = "engagement-platform"
  }
}

# SNS Topic for Alerts
resource "aws_sns_topic" "alerts" {
  name = "engagement-platform-alerts"

  tags = {
    Application = "engagement-platform"
  }
}

resource "aws_sns_topic_subscription" "email" {
  topic_arn = aws_sns_topic.alerts.arn
  protocol  = "email"
  endpoint  = var.alert_email
}
```

#### AWS Budgets Configuration

```hcl
# budgets.tf

resource "aws_budgets_budget" "monthly" {
  name              = "engagement-platform-monthly"
  budget_type       = "COST"
  limit_amount      = "50"
  limit_unit        = "USD"
  time_unit         = "MONTHLY"
  time_period_start = "2024-01-01_00:00"

  cost_filter {
    name = "TagKeyValue"
    values = [
      "user:Application$engagement-platform"
    ]
  }

  notification {
    comparison_operator        = "GREATER_THAN"
    threshold                  = 80
    threshold_type             = "PERCENTAGE"
    notification_type          = "FORECASTED"
    subscriber_email_addresses = [var.alert_email]
  }

  notification {
    comparison_operator        = "GREATER_THAN"
    threshold                  = 100
    threshold_type             = "PERCENTAGE"
    notification_type          = "ACTUAL"
    subscriber_email_addresses = [var.alert_email]
  }
}
```

#### Manual Dashboard Creation (AWS Console)

1. Navigate to CloudWatch → Dashboards → Create dashboard
2. Add widgets for:
   - **Line chart**: EC2 CPU Utilization
   - **Line chart**: RDS Database Connections
   - **Number**: Current Active ALB Connections
   - **Logs table**: Recent application errors
3. Configure auto-refresh (1 minute for production monitoring)

#### Key Metrics to Monitor

| Resource | Metric | Alarm Threshold | Why It Matters |
|----------|--------|-----------------|----------------|
| EC2 | CPUUtilization | > 80% | Server overloaded |
| EC2 | StatusCheckFailed | > 0 | Instance unhealthy |
| RDS | CPUUtilization | > 80% | Database overloaded |
| RDS | FreeStorageSpace | < 5 GB | Running out of disk |
| RDS | DatabaseConnections | > 90% of max | Connection pool exhausted |
| ALB | HTTPCode_Target_5XX_Count | > 10/min | Application errors |
| ALB | TargetResponseTime | > 2 seconds | Slow responses |

---

## Integration with CI/CD (Module 311)

The Terraform infrastructure integrates with AWS CodePipeline:

1. **CodePipeline builds** → Artifacts to S3
2. **Terraform provisions** → Infrastructure in AWS
3. **CodeDeploy deploys** → Application to EC2
4. **CloudWatch monitors** → Health and performance
5. **Alarms notify** → Team of issues

See [EPIC-004: DevOps & Cloud Deployment](../../stories/EPIC-004-devops-deployment.md) for complete implementation.

---

## Resources

- [AWS VPC Documentation](https://docs.aws.amazon.com/vpc/latest/userguide/)
- [Terraform AWS Provider](https://registry.terraform.io/providers/hashicorp/aws/latest/docs)
- [AWS Well-Architected Framework](https://aws.amazon.com/architecture/well-architected/)
- [AWS Security Best Practices](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html)
- [CloudWatch User Guide](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/)
- [AWS Budgets Documentation](https://docs.aws.amazon.com/cost-management/latest/userguide/budgets-managing-costs.html)