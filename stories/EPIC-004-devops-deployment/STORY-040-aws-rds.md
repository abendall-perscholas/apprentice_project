# STORY-040: AWS RDS MySQL with Terraform

**Module:** AWS Foundations (312)  
**Date Range:** 4/10 - 4/16  
**Story Points:** 5

---

## What You're Building

A managed MySQL database using AWS RDS, placed in private subnets for security. The database credentials are stored in AWS Secrets Manager and outputs are provided for application configuration.

---

## Deliverables

| File | Purpose |
|------|---------|
| `terraform/rds.tf` | RDS instance and subnet group |
| `terraform/security_groups.tf` | Security group for RDS |
| `terraform/secrets.tf` | Secrets Manager for credentials |
| Updated `variables.tf` | Database-specific variables |
| Updated `outputs.tf` | Database connection outputs |

---

## Database Architecture

```
┌────────────────────────────────────────────────────────────────┐
│                         PRIVATE SUBNETS                        │
│                                                                │
│   ┌──────────────────────────┐   ┌──────────────────────────┐ │
│   │   Private Subnet AZ-A    │   │   Private Subnet AZ-B    │ │
│   │                          │   │                          │ │
│   │   ┌──────────────────┐   │   │   ┌──────────────────┐   │ │
│   │   │   EC2 Backend    │   │   │   │   EC2 Backend    │   │ │
│   │   │   (Port 8080)    │   │   │   │   (Port 8080)    │   │ │
│   │   └────────┬─────────┘   │   │   └────────┬─────────┘   │ │
│   │            │             │   │            │             │ │
│   │            │ Port 3306   │   │            │ Port 3306   │ │
│   │            ▼             │   │            ▼             │ │
│   │   ┌──────────────────┐   │   │   ┌──────────────────┐   │ │
│   │   │   RDS MySQL      │   │   │   │   RDS MySQL      │   │ │
│   │   │   (Primary)      │◄──┼───┼──►│   (Standby)      │   │ │
│   │   │                  │   │   │   │   Multi-AZ       │   │ │
│   │   └──────────────────┘   │   │   └──────────────────┘   │ │
│   │                          │   │                          │ │
│   └──────────────────────────┘   └──────────────────────────┘ │
│                                                                │
│   ┌────────────────────────────────────────────────────────┐  │
│   │                  DB SUBNET GROUP                        │  │
│   │        (Spans both private subnets for HA)              │  │
│   └────────────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────────────┘

Security:
✓ RDS in PRIVATE subnets (no public access)
✓ Security group allows port 3306 ONLY from backend security group
✓ Credentials stored in AWS Secrets Manager
✓ Automated backups enabled
✓ Multi-AZ for production (standby in second AZ)
```

---

## Acceptance Criteria

```gherkin
Given the VPC infrastructure exists
When I apply the RDS Terraform configuration
Then an RDS MySQL 8.0 instance must be created
And the instance must be in a DB subnet group spanning private subnets
And security group must allow port 3306 only from application servers
And automated backups must be enabled
And credentials must be stored in Secrets Manager
And connection details must be output for application configuration
```

---

## Your Task

### Step 1: Add Database Variables

**Update:** `terraform/variables.tf` (add these variables)

```hcl
# ==================================================
# DATABASE VARIABLES
# ==================================================

variable "db_instance_class" {
  description = "RDS instance type"
  type        = string
  default     = "db.t3.micro"
}

variable "db_allocated_storage" {
  description = "Allocated storage in GB"
  type        = number
  default     = 20
}

variable "db_name" {
  description = "Name of the database"
  type        = string
  default     = "employee_engagement"
}

variable "db_username" {
  description = "Master database username"
  type        = string
  default     = "admin"
  sensitive   = true
}

variable "db_password" {
  description = "Master database password"
  type        = string
  sensitive   = true
}

variable "db_multi_az" {
  description = "Enable Multi-AZ deployment"
  type        = bool
  default     = false
}
```

### Step 2: Create Security Groups

**File:** `terraform/security_groups.tf`

```hcl
# ==================================================
# SECURITY GROUPS
# ==================================================

# Application Load Balancer Security Group
resource "aws_security_group" "alb" {
  name        = "${var.project_name}-alb-sg-${var.environment}"
  description = "Security group for Application Load Balancer"
  vpc_id      = aws_vpc.main.id

  # Allow HTTP from anywhere
  ingress {
    description = "HTTP from internet"
    from_port   = 80
    to_port     = 80
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  # Allow HTTPS from anywhere
  ingress {
    description = "HTTPS from internet"
    from_port   = 443
    to_port     = 443
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  # Allow all outbound
  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name = "${var.project_name}-alb-sg-${var.environment}"
  }
}

# Backend Application Security Group
resource "aws_security_group" "app" {
  name        = "${var.project_name}-app-sg-${var.environment}"
  description = "Security group for backend application servers"
  vpc_id      = aws_vpc.main.id

  # Allow 8080 ONLY from ALB
  ingress {
    description     = "App port from ALB"
    from_port       = 8080
    to_port         = 8080
    protocol        = "tcp"
    security_groups = [aws_security_group.alb.id]
  }

  # Allow all outbound (for NAT Gateway access)
  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name = "${var.project_name}-app-sg-${var.environment}"
  }
}

# RDS Database Security Group
resource "aws_security_group" "rds" {
  name        = "${var.project_name}-rds-sg-${var.environment}"
  description = "Security group for RDS MySQL"
  vpc_id      = aws_vpc.main.id

  # Allow MySQL port ONLY from app servers
  ingress {
    description     = "MySQL from app servers"
    from_port       = 3306
    to_port         = 3306
    protocol        = "tcp"
    security_groups = [aws_security_group.app.id]
  }

  # No outbound needed for RDS
  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name = "${var.project_name}-rds-sg-${var.environment}"
  }
}
```

### Step 3: Create RDS Configuration

**File:** `terraform/rds.tf`

```hcl
# ==================================================
# RDS MYSQL DATABASE
# ==================================================

# DB Subnet Group (spans multiple AZs for HA)
resource "aws_db_subnet_group" "main" {
  name        = "${var.project_name}-db-subnet-${var.environment}"
  description = "Database subnet group for ${var.project_name}"
  subnet_ids  = aws_subnet.private[*].id

  tags = {
    Name = "${var.project_name}-db-subnet-${var.environment}"
  }
}

# RDS MySQL Instance
resource "aws_db_instance" "main" {
  identifier = "${var.project_name}-db-${var.environment}"

  # Engine configuration
  engine               = "mysql"
  engine_version       = "8.0"
  instance_class       = var.db_instance_class
  parameter_group_name = "default.mysql8.0"

  # Storage configuration
  allocated_storage     = var.db_allocated_storage
  max_allocated_storage = var.db_allocated_storage * 5  # Allow autoscaling
  storage_type          = "gp3"
  storage_encrypted     = true

  # Database configuration
  db_name  = var.db_name
  username = var.db_username
  password = var.db_password
  port     = 3306

  # Network configuration
  db_subnet_group_name   = aws_db_subnet_group.main.name
  vpc_security_group_ids = [aws_security_group.rds.id]
  publicly_accessible    = false  # IMPORTANT: No public access

  # High availability
  multi_az = var.db_multi_az

  # Backup configuration
  backup_retention_period = 7
  backup_window           = "03:00-04:00"
  maintenance_window      = "sun:04:00-sun:05:00"

  # Deletion protection
  deletion_protection = var.environment == "production"
  skip_final_snapshot = var.environment != "production"
  final_snapshot_identifier = var.environment == "production" ? "${var.project_name}-final-snapshot" : null

  # Performance Insights (free tier)
  performance_insights_enabled = true

  tags = {
    Name = "${var.project_name}-db-${var.environment}"
  }
}
```

### Step 4: Create Secrets Manager Configuration

**File:** `terraform/secrets.tf`

```hcl
# ==================================================
# AWS SECRETS MANAGER
# ==================================================

# Store database credentials
resource "aws_secretsmanager_secret" "db_credentials" {
  name        = "${var.project_name}/db-credentials-${var.environment}"
  description = "Database credentials for ${var.project_name}"

  tags = {
    Name = "${var.project_name}-db-credentials-${var.environment}"
  }
}

resource "aws_secretsmanager_secret_version" "db_credentials" {
  secret_id = aws_secretsmanager_secret.db_credentials.id
  secret_string = jsonencode({
    username = var.db_username
    password = var.db_password
    host     = aws_db_instance.main.address
    port     = aws_db_instance.main.port
    database = var.db_name
    jdbc_url = "jdbc:mysql://${aws_db_instance.main.address}:${aws_db_instance.main.port}/${var.db_name}"
  })
}

# Store JWT secret
resource "aws_secretsmanager_secret" "jwt_secret" {
  name        = "${var.project_name}/jwt-secret-${var.environment}"
  description = "JWT signing secret for ${var.project_name}"

  tags = {
    Name = "${var.project_name}-jwt-secret-${var.environment}"
  }
}

resource "aws_secretsmanager_secret_version" "jwt_secret" {
  secret_id     = aws_secretsmanager_secret.jwt_secret.id
  secret_string = jsonencode({
    secret = random_password.jwt_secret.result
  })
}

# Generate random JWT secret
resource "random_password" "jwt_secret" {
  length  = 64
  special = false
}
```

### Step 5: Update Outputs

**Update:** `terraform/outputs.tf` (add these outputs)

```hcl
# ==================================================
# DATABASE OUTPUTS
# ==================================================

output "rds_endpoint" {
  description = "RDS instance endpoint"
  value       = aws_db_instance.main.address
}

output "rds_port" {
  description = "RDS instance port"
  value       = aws_db_instance.main.port
}

output "rds_database_name" {
  description = "Name of the database"
  value       = aws_db_instance.main.db_name
}

output "db_credentials_secret_arn" {
  description = "ARN of database credentials secret"
  value       = aws_secretsmanager_secret.db_credentials.arn
}

output "jwt_secret_arn" {
  description = "ARN of JWT secret"
  value       = aws_secretsmanager_secret.jwt_secret.arn
}

# ==================================================
# SECURITY GROUP OUTPUTS
# ==================================================

output "alb_security_group_id" {
  description = "ID of ALB security group"
  value       = aws_security_group.alb.id
}

output "app_security_group_id" {
  description = "ID of application security group"
  value       = aws_security_group.app.id
}

output "rds_security_group_id" {
  description = "ID of RDS security group"
  value       = aws_security_group.rds.id
}
```

### Step 6: Update tfvars Example

**Update:** `terraform/terraform.tfvars.example` (add these)

```hcl
# Database configuration
db_instance_class    = "db.t3.micro"
db_allocated_storage = 20
db_name              = "employee_engagement"
db_username          = "admin"
db_password          = "CHANGE_THIS_PASSWORD!"  # Use a strong password
db_multi_az          = false  # Set true for production
```

---

## Apply Changes

```bash
cd terraform

# Copy example vars and set password
cp terraform.tfvars.example terraform.tfvars
# Edit terraform.tfvars and set db_password

# Plan and apply
terraform plan
terraform apply

# View outputs
terraform output rds_endpoint
terraform output db_credentials_secret_arn
```

---

## Verification

- [ ] DB Subnet Group spans both private subnets
- [ ] RDS instance is NOT publicly accessible
- [ ] Security group only allows port 3306 from app SG
- [ ] Automated backups are enabled
- [ ] Storage encryption is enabled
- [ ] Credentials are in Secrets Manager
- [ ] Can connect from EC2 in private subnet

---

## Connect from Spring Boot

**application-prod.properties:**
```properties
# Get these values from Terraform outputs
spring.datasource.url=jdbc:mysql://${RDS_ENDPOINT}:3306/employee_engagement
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

# Or use Secrets Manager integration
# spring.cloud.aws.secretsmanager.enabled=true
```

---

## Learning Objectives

After completing this story, you should understand:
- [ ] DB Subnet Groups for Multi-AZ
- [ ] RDS security group chaining
- [ ] Why RDS should not be publicly accessible
- [ ] AWS Secrets Manager for credentials
- [ ] RDS backup and maintenance windows
- [ ] Multi-AZ for high availability
- [ ] Terraform sensitive variables
