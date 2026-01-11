# STORY-041: AWS EC2, ALB, and Frontend Hosting

**Module:** AWS Foundations (312)  
**Date Range:** 4/10 - 4/16  
**Story Points:** 8

---

## What You're Building

EC2 instances in private subnets for the backend API, an Application Load Balancer in public subnets, and S3 + CloudFront for frontend hosting. This follows AWS security best practices.

---

## Deliverables

| File | Purpose |
|------|---------|
| `terraform/ec2.tf` | EC2 instances in private subnets |
| `terraform/alb.tf` | Application Load Balancer |
| `terraform/iam.tf` | IAM role for EC2 |
| `terraform/s3.tf` | S3 bucket for frontend |
| `terraform/cloudfront.tf` | CDN for frontend |

---

## Architecture Overview

```
                                 INTERNET
                                    │
                                    ▼
┌───────────────────────────────────────────────────────────────────────┐
│                              CLOUDFRONT                               │
│                    (CDN for frontend static files)                    │
│                         employee-engagement.com                        │
└──────────────────────────────────┬────────────────────────────────────┘
                                   │
           ┌───────────────────────┴───────────────────────┐
           │                                               │
           ▼                                               ▼
┌─────────────────────┐                       ┌─────────────────────┐
│    S3 BUCKET        │                       │   ORIGIN: /api/*    │
│  (Frontend Build)   │                       │        ↓            │
│   - index.html      │                       │   ALB (public)      │
│   - assets/*        │                       │        ↓            │
│   - favicon.ico     │                       │   EC2 (private)     │
└─────────────────────┘                       └─────────────────────┘

Security Flow:
┌──────────────────────────────────────────────────────────────────────┐
│                          PUBLIC SUBNETS                              │
│   ┌────────────────────────────────────────────────────────────┐    │
│   │                APPLICATION LOAD BALANCER                    │    │
│   │   Listeners: 80 (→443), 443 (→Target Group)                │    │
│   └──────────────────────────┬─────────────────────────────────┘    │
└──────────────────────────────┼──────────────────────────────────────┘
                               │ Only ALB can reach EC2
                               ▼
┌──────────────────────────────────────────────────────────────────────┐
│                         PRIVATE SUBNETS                              │
│   ┌───────────────────┐            ┌───────────────────┐            │
│   │    EC2 (AZ-A)     │            │    EC2 (AZ-B)     │            │
│   │   Spring Boot     │            │   Spring Boot     │            │
│   │   Port 8080       │            │   Port 8080       │            │
│   └─────────┬─────────┘            └─────────┬─────────┘            │
│             │                                │                       │
│             │ Only EC2 can reach RDS         │                       │
│             └───────────────┬────────────────┘                       │
│                             ▼                                        │
│             ┌───────────────────────────────┐                        │
│             │          RDS MySQL            │                        │
│             │         Port 3306             │                        │
│             └───────────────────────────────┘                        │
└──────────────────────────────────────────────────────────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given the VPC and RDS infrastructure exists
When I apply the EC2/ALB Terraform configuration
Then EC2 instances must be in PRIVATE subnets
And EC2 must NOT have public IP addresses
And ALB must be in PUBLIC subnets
And ALB must route /api/* to EC2 target group
And EC2 must have IAM role for Secrets Manager access
And health checks must verify /actuator/health
And S3 bucket must host frontend build
And CloudFront must serve frontend with /api/* origin to ALB
```

---

## Your Task

### Step 1: Add EC2 Variables

**Update:** `terraform/variables.tf` (add these)

```hcl
# ==================================================
# EC2 VARIABLES
# ==================================================

variable "ec2_instance_type" {
  description = "EC2 instance type"
  type        = string
  default     = "t3.micro"
}

variable "ec2_key_name" {
  description = "SSH key pair name (for emergency access)"
  type        = string
  default     = null
}

variable "ec2_instance_count" {
  description = "Number of EC2 instances"
  type        = number
  default     = 1
}

variable "domain_name" {
  description = "Domain name for the application"
  type        = string
  default     = ""
}
```

### Step 2: Create IAM Role for EC2

**File:** `terraform/iam.tf`

```hcl
# ==================================================
# IAM ROLE FOR EC2
# ==================================================

# IAM Role for EC2 instances
resource "aws_iam_role" "ec2_role" {
  name = "${var.project_name}-ec2-role-${var.environment}"

  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Action = "sts:AssumeRole"
        Effect = "Allow"
        Principal = {
          Service = "ec2.amazonaws.com"
        }
      }
    ]
  })

  tags = {
    Name = "${var.project_name}-ec2-role-${var.environment}"
  }
}

# Policy: Access Secrets Manager
resource "aws_iam_role_policy" "secrets_access" {
  name = "${var.project_name}-secrets-policy"
  role = aws_iam_role.ec2_role.id

  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Effect = "Allow"
        Action = [
          "secretsmanager:GetSecretValue",
          "secretsmanager:DescribeSecret"
        ]
        Resource = [
          aws_secretsmanager_secret.db_credentials.arn,
          aws_secretsmanager_secret.jwt_secret.arn
        ]
      }
    ]
  })
}

# Policy: Download from S3 artifacts bucket
resource "aws_iam_role_policy" "s3_access" {
  name = "${var.project_name}-s3-policy"
  role = aws_iam_role.ec2_role.id

  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Effect = "Allow"
        Action = [
          "s3:GetObject",
          "s3:ListBucket"
        ]
        Resource = [
          "arn:aws:s3:::${var.project_name}-artifacts-${var.environment}",
          "arn:aws:s3:::${var.project_name}-artifacts-${var.environment}/*"
        ]
      }
    ]
  })
}

# Attach SSM managed policy for Session Manager (no SSH needed)
resource "aws_iam_role_policy_attachment" "ssm_policy" {
  role       = aws_iam_role.ec2_role.name
  policy_arn = "arn:aws:iam::aws:policy/AmazonSSMManagedInstanceCore"
}

# Instance profile (required for EC2)
resource "aws_iam_instance_profile" "ec2_profile" {
  name = "${var.project_name}-ec2-profile-${var.environment}"
  role = aws_iam_role.ec2_role.name
}
```

### Step 3: Create EC2 Configuration

**File:** `terraform/ec2.tf`

```hcl
# ==================================================
# EC2 INSTANCES
# ==================================================

# Get latest Amazon Linux 2023 AMI
data "aws_ami" "amazon_linux" {
  most_recent = true
  owners      = ["amazon"]

  filter {
    name   = "name"
    values = ["al2023-ami-*-x86_64"]
  }

  filter {
    name   = "virtualization-type"
    values = ["hvm"]
  }
}

# EC2 instances in private subnets
resource "aws_instance" "backend" {
  count = var.ec2_instance_count

  ami                    = data.aws_ami.amazon_linux.id
  instance_type          = var.ec2_instance_type
  subnet_id              = aws_subnet.private[count.index % length(aws_subnet.private)].id
  vpc_security_group_ids = [aws_security_group.app.id]
  iam_instance_profile   = aws_iam_instance_profile.ec2_profile.name
  key_name               = var.ec2_key_name

  # NO PUBLIC IP - this is critical for security
  associate_public_ip_address = false

  user_data = base64encode(<<-EOF
    #!/bin/bash
    set -e

    # Install Java 17
    dnf install -y java-17-amazon-corretto-headless

    # Create app directory
    mkdir -p /opt/employee-engagement
    cd /opt/employee-engagement

    # Install AWS CLI (for S3 download)
    dnf install -y aws-cli

    # Create systemd service
    cat > /etc/systemd/system/employee-engagement.service << 'SERVICE'
    [Unit]
    Description=Employee Engagement Platform
    After=network.target

    [Service]
    Type=simple
    User=ec2-user
    WorkingDirectory=/opt/employee-engagement
    ExecStart=/usr/bin/java -jar app.jar --spring.profiles.active=prod
    Restart=always
    RestartSec=10

    [Install]
    WantedBy=multi-user.target
    SERVICE

    systemctl daemon-reload
    systemctl enable employee-engagement

    echo "EC2 setup complete. Deploy JAR to /opt/employee-engagement/app.jar"
  EOF
  )

  root_block_device {
    volume_size = 20
    volume_type = "gp3"
    encrypted   = true
  }

  tags = {
    Name = "${var.project_name}-backend-${count.index + 1}-${var.environment}"
  }
}
```

### Step 4: Create ALB Configuration

**File:** `terraform/alb.tf`

```hcl
# ==================================================
# APPLICATION LOAD BALANCER
# ==================================================

# Application Load Balancer
resource "aws_lb" "main" {
  name               = "${var.project_name}-alb-${var.environment}"
  internal           = false
  load_balancer_type = "application"
  security_groups    = [aws_security_group.alb.id]
  subnets            = aws_subnet.public[*].id

  tags = {
    Name = "${var.project_name}-alb-${var.environment}"
  }
}

# Target Group for backend
resource "aws_lb_target_group" "backend" {
  name     = "${var.project_name}-tg-${var.environment}"
  port     = 8080
  protocol = "HTTP"
  vpc_id   = aws_vpc.main.id

  health_check {
    enabled             = true
    path                = "/actuator/health"
    port                = "traffic-port"
    protocol            = "HTTP"
    healthy_threshold   = 2
    unhealthy_threshold = 3
    timeout             = 5
    interval            = 30
    matcher             = "200"
  }

  tags = {
    Name = "${var.project_name}-tg-${var.environment}"
  }
}

# Register EC2 instances with target group
resource "aws_lb_target_group_attachment" "backend" {
  count = var.ec2_instance_count

  target_group_arn = aws_lb_target_group.backend.arn
  target_id        = aws_instance.backend[count.index].id
  port             = 8080
}

# HTTP Listener (redirects to HTTPS)
resource "aws_lb_listener" "http" {
  load_balancer_arn = aws_lb.main.arn
  port              = 80
  protocol          = "HTTP"

  default_action {
    type = "redirect"
    redirect {
      port        = "443"
      protocol    = "HTTPS"
      status_code = "HTTP_301"
    }
  }
}

# HTTPS Listener (uncomment when you have ACM certificate)
# resource "aws_lb_listener" "https" {
#   load_balancer_arn = aws_lb.main.arn
#   port              = 443
#   protocol          = "HTTPS"
#   ssl_policy        = "ELBSecurityPolicy-TLS13-1-2-2021-06"
#   certificate_arn   = aws_acm_certificate.main.arn
#
#   default_action {
#     type             = "forward"
#     target_group_arn = aws_lb_target_group.backend.arn
#   }
# }

# For development: HTTP listener that forwards (temporary)
resource "aws_lb_listener" "http_forward" {
  load_balancer_arn = aws_lb.main.arn
  port              = 8080
  protocol          = "HTTP"

  default_action {
    type             = "forward"
    target_group_arn = aws_lb_target_group.backend.arn
  }
}
```

### Step 5: Create S3 and CloudFront for Frontend

**File:** `terraform/s3.tf`

```hcl
# ==================================================
# S3 BUCKET FOR FRONTEND
# ==================================================

resource "aws_s3_bucket" "frontend" {
  bucket = "${var.project_name}-frontend-${var.environment}"

  tags = {
    Name = "${var.project_name}-frontend-${var.environment}"
  }
}

# Block all public access (CloudFront will access via OAC)
resource "aws_s3_bucket_public_access_block" "frontend" {
  bucket = aws_s3_bucket.frontend.id

  block_public_acls       = true
  block_public_policy     = true
  ignore_public_acls      = true
  restrict_public_buckets = true
}

# Bucket policy for CloudFront OAC
resource "aws_s3_bucket_policy" "frontend" {
  bucket = aws_s3_bucket.frontend.id

  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Sid       = "AllowCloudFrontOAC"
        Effect    = "Allow"
        Principal = {
          Service = "cloudfront.amazonaws.com"
        }
        Action   = "s3:GetObject"
        Resource = "${aws_s3_bucket.frontend.arn}/*"
        Condition = {
          StringEquals = {
            "AWS:SourceArn" = aws_cloudfront_distribution.main.arn
          }
        }
      }
    ]
  })
}

# S3 bucket for artifacts (JAR files)
resource "aws_s3_bucket" "artifacts" {
  bucket = "${var.project_name}-artifacts-${var.environment}"

  tags = {
    Name = "${var.project_name}-artifacts-${var.environment}"
  }
}
```

### Step 6: Create CloudFront Configuration

**File:** `terraform/cloudfront.tf`

```hcl
# ==================================================
# CLOUDFRONT DISTRIBUTION
# ==================================================

# Origin Access Control for S3
resource "aws_cloudfront_origin_access_control" "main" {
  name                              = "${var.project_name}-oac-${var.environment}"
  description                       = "OAC for ${var.project_name}"
  origin_access_control_origin_type = "s3"
  signing_behavior                  = "always"
  signing_protocol                  = "sigv4"
}

# CloudFront Distribution
resource "aws_cloudfront_distribution" "main" {
  enabled             = true
  is_ipv6_enabled     = true
  default_root_object = "index.html"
  price_class         = "PriceClass_100"  # North America & Europe only

  # S3 Origin (for frontend static files)
  origin {
    domain_name              = aws_s3_bucket.frontend.bucket_regional_domain_name
    origin_id                = "S3Origin"
    origin_access_control_id = aws_cloudfront_origin_access_control.main.id
  }

  # ALB Origin (for API calls)
  origin {
    domain_name = aws_lb.main.dns_name
    origin_id   = "ALBOrigin"

    custom_origin_config {
      http_port              = 8080
      https_port             = 443
      origin_protocol_policy = "http-only"  # Change to https-only in production
      origin_ssl_protocols   = ["TLSv1.2"]
    }
  }

  # Default behavior: serve from S3
  default_cache_behavior {
    allowed_methods        = ["GET", "HEAD", "OPTIONS"]
    cached_methods         = ["GET", "HEAD"]
    target_origin_id       = "S3Origin"
    viewer_protocol_policy = "redirect-to-https"

    forwarded_values {
      query_string = false
      cookies {
        forward = "none"
      }
    }

    min_ttl     = 0
    default_ttl = 86400
    max_ttl     = 31536000
  }

  # /api/* behavior: forward to ALB (no caching)
  ordered_cache_behavior {
    path_pattern           = "/api/*"
    allowed_methods        = ["DELETE", "GET", "HEAD", "OPTIONS", "PATCH", "POST", "PUT"]
    cached_methods         = ["GET", "HEAD"]
    target_origin_id       = "ALBOrigin"
    viewer_protocol_policy = "redirect-to-https"

    forwarded_values {
      query_string = true
      headers      = ["Authorization", "Origin", "Access-Control-Request-Headers", "Access-Control-Request-Method"]
      cookies {
        forward = "all"
      }
    }

    min_ttl     = 0
    default_ttl = 0
    max_ttl     = 0  # No caching for API
  }

  # SPA routing: serve index.html for 403/404
  custom_error_response {
    error_code         = 403
    response_code      = 200
    response_page_path = "/index.html"
  }

  custom_error_response {
    error_code         = 404
    response_code      = 200
    response_page_path = "/index.html"
  }

  restrictions {
    geo_restriction {
      restriction_type = "none"
    }
  }

  viewer_certificate {
    cloudfront_default_certificate = true
    # For custom domain, uncomment:
    # acm_certificate_arn      = aws_acm_certificate.main.arn
    # ssl_support_method       = "sni-only"
    # minimum_protocol_version = "TLSv1.2_2021"
  }

  tags = {
    Name = "${var.project_name}-cdn-${var.environment}"
  }
}
```

### Step 7: Update Outputs

**Update:** `terraform/outputs.tf` (add these)

```hcl
# ==================================================
# EC2 OUTPUTS
# ==================================================

output "ec2_instance_ids" {
  description = "IDs of EC2 instances"
  value       = aws_instance.backend[*].id
}

output "ec2_private_ips" {
  description = "Private IPs of EC2 instances"
  value       = aws_instance.backend[*].private_ip
}

# ==================================================
# ALB OUTPUTS
# ==================================================

output "alb_dns_name" {
  description = "DNS name of the ALB"
  value       = aws_lb.main.dns_name
}

output "alb_zone_id" {
  description = "Zone ID of the ALB (for Route53)"
  value       = aws_lb.main.zone_id
}

# ==================================================
# CLOUDFRONT OUTPUTS
# ==================================================

output "cloudfront_domain_name" {
  description = "CloudFront distribution domain"
  value       = aws_cloudfront_distribution.main.domain_name
}

output "cloudfront_distribution_id" {
  description = "CloudFront distribution ID (for cache invalidation)"
  value       = aws_cloudfront_distribution.main.id
}

# ==================================================
# S3 OUTPUTS
# ==================================================

output "frontend_bucket_name" {
  description = "S3 bucket for frontend"
  value       = aws_s3_bucket.frontend.id
}

output "artifacts_bucket_name" {
  description = "S3 bucket for deployment artifacts"
  value       = aws_s3_bucket.artifacts.id
}
```

---

## Apply Changes

```bash
cd terraform

terraform plan
terraform apply

# View outputs
terraform output cloudfront_domain_name
terraform output alb_dns_name
```

---

## Verification

- [ ] EC2 instances are in private subnets
- [ ] EC2 instances have NO public IP
- [ ] ALB is in public subnets
- [ ] ALB health checks pass (/actuator/health)
- [ ] S3 bucket blocks public access
- [ ] CloudFront serves frontend from S3
- [ ] CloudFront forwards /api/* to ALB
- [ ] SPA routing works (404→index.html)

---

## Test the Deployment

```bash
# Access the site via CloudFront
curl https://$(terraform output -raw cloudfront_domain_name)

# Test API through CloudFront
curl https://$(terraform output -raw cloudfront_domain_name)/api/rewards

# Connect to EC2 via SSM (no SSH needed)
aws ssm start-session --target $(terraform output -json ec2_instance_ids | jq -r '.[0]')
```

---

## Learning Objectives

After completing this story, you should understand:
- [ ] Private subnet placement for backend security
- [ ] ALB for load balancing and health checks
- [ ] IAM roles for EC2 (vs access keys)
- [ ] SSM Session Manager for secure access
- [ ] S3 static website hosting
- [ ] CloudFront for CDN and API routing
- [ ] Origin Access Control for S3 security
- [ ] SPA routing with error pages
