# STORY-039: AWS VPC and Networking with Terraform

**Module:** AWS Foundations (312)  
**Date Range:** 4/10 - 4/16  
**Story Points:** 5

---

## What You're Building

The foundational AWS network infrastructure using Terraform. This creates an isolated virtual network with public and private subnets, following AWS best practices for security.

---

## Deliverables

| File | Purpose |
|------|---------|
| `terraform/main.tf` | Provider and backend configuration |
| `terraform/variables.tf` | Input variable definitions |
| `terraform/vpc.tf` | VPC, subnets, gateways |
| `terraform/outputs.tf` | Output values for other modules |
| `terraform/terraform.tfvars.example` | Example variable values |

---

## Network Architecture

```
┌────────────────────────────────────────────────────────────────────┐
│                         AWS REGION (us-east-1)                     │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │                    VPC (10.0.0.0/16)                         │  │
│  │                                                              │  │
│  │  ┌────────────────────┐    ┌────────────────────┐           │  │
│  │  │ Availability Zone A│    │ Availability Zone B│           │  │
│  │  │                    │    │                    │           │  │
│  │  │ ┌────────────────┐ │    │ ┌────────────────┐ │           │  │
│  │  │ │ PUBLIC SUBNET  │ │    │ │ PUBLIC SUBNET  │ │           │  │
│  │  │ │  10.0.1.0/24   │ │    │ │  10.0.2.0/24   │ │           │  │
│  │  │ │                │ │    │ │                │ │           │  │
│  │  │ │ ┌────────────┐ │ │    │ │ ┌────────────┐ │ │           │  │
│  │  │ │ │    ALB     │ │ │    │ │ │    ALB     │ │ │           │  │
│  │  │ │ └────────────┘ │ │    │ │ └────────────┘ │ │           │  │
│  │  │ │ ┌────────────┐ │ │    │ │                │ │           │  │
│  │  │ │ │ NAT Gateway│ │ │    │ │                │ │           │  │
│  │  │ │ └────────────┘ │ │    │ │                │ │           │  │
│  │  │ └────────────────┘ │    │ └────────────────┘ │           │  │
│  │  │                    │    │                    │           │  │
│  │  │ ┌────────────────┐ │    │ ┌────────────────┐ │           │  │
│  │  │ │ PRIVATE SUBNET │ │    │ │ PRIVATE SUBNET │ │           │  │
│  │  │ │  10.0.10.0/24  │ │    │ │  10.0.11.0/24  │ │           │  │
│  │  │ │                │ │    │ │                │ │           │  │
│  │  │ │ ┌────────────┐ │ │    │ │ ┌────────────┐ │ │           │  │
│  │  │ │ │    EC2     │ │ │    │ │ │    EC2     │ │ │           │  │
│  │  │ │ │  (Backend) │ │ │    │ │ │  (Backend) │ │ │           │  │
│  │  │ │ └────────────┘ │ │    │ │ └────────────┘ │ │           │  │
│  │  │ │ ┌────────────┐ │ │    │ │ ┌────────────┐ │ │           │  │
│  │  │ │ │    RDS     │ │ │    │ │ │    RDS     │ │ │           │  │
│  │  │ │ │  (Standby) │ │ │    │ │ │  (Primary) │ │ │           │  │
│  │  │ │ └────────────┘ │ │    │ │ └────────────┘ │ │           │  │
│  │  │ └────────────────┘ │    │ └────────────────┘ │           │  │
│  │  └────────────────────┘    └────────────────────┘           │  │
│  │                                                              │  │
│  │     ┌────────────────────────────────────────────────────┐   │  │
│  │     │              INTERNET GATEWAY                      │   │  │
│  │     └────────────────────────────────────────────────────┘   │  │
│  └──────────────────────────────────────────────────────────────┘  │
│                              ↑                                      │
│                              │                                      │
│                          INTERNET                                   │
└────────────────────────────────────────────────────────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given I have AWS credentials configured
When I run terraform apply
Then a VPC with CIDR 10.0.0.0/16 must be created
And 2 public subnets in different AZs must be created
And 2 private subnets in different AZs must be created
And an Internet Gateway must be attached
And a NAT Gateway must be created for private subnet outbound
And route tables must be correctly configured
And all resources must be tagged properly
```

---

## Your Task

### Step 1: Create Main Configuration

**File:** `terraform/main.tf`

```hcl
# ==================================================
# TERRAFORM CONFIGURATION
# ==================================================

terraform {
  required_version = ">= 1.0.0"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }

  # TODO: Uncomment for remote state (production)
  # backend "s3" {
  #   bucket         = "employee-engagement-tfstate"
  #   key            = "infrastructure/terraform.tfstate"
  #   region         = "us-east-1"
  #   encrypt        = true
  #   dynamodb_table = "terraform-state-lock"
  # }
}

# ==================================================
# PROVIDER CONFIGURATION
# ==================================================

provider "aws" {
  region = var.aws_region

  default_tags {
    tags = {
      Project     = "employee-engagement"
      Environment = var.environment
      ManagedBy   = "terraform"
    }
  }
}

# ==================================================
# DATA SOURCES
# ==================================================

# Get available AZs in the region
data "aws_availability_zones" "available" {
  state = "available"
}
```

### Step 2: Create Variables

**File:** `terraform/variables.tf`

```hcl
# ==================================================
# VARIABLE DEFINITIONS
# ==================================================

variable "aws_region" {
  description = "AWS region to deploy resources"
  type        = string
  default     = "us-east-1"
}

variable "environment" {
  description = "Environment name (staging, production)"
  type        = string
  default     = "staging"

  validation {
    condition     = contains(["staging", "production"], var.environment)
    error_message = "Environment must be 'staging' or 'production'."
  }
}

variable "project_name" {
  description = "Project name for resource naming"
  type        = string
  default     = "employee-engagement"
}

variable "vpc_cidr" {
  description = "CIDR block for VPC"
  type        = string
  default     = "10.0.0.0/16"
}

variable "public_subnet_cidrs" {
  description = "CIDR blocks for public subnets"
  type        = list(string)
  default     = ["10.0.1.0/24", "10.0.2.0/24"]
}

variable "private_subnet_cidrs" {
  description = "CIDR blocks for private subnets"
  type        = list(string)
  default     = ["10.0.10.0/24", "10.0.11.0/24"]
}
```

### Step 3: Create VPC Configuration

**File:** `terraform/vpc.tf`

```hcl
# ==================================================
# VPC
# ==================================================

resource "aws_vpc" "main" {
  cidr_block           = var.vpc_cidr
  enable_dns_hostnames = true
  enable_dns_support   = true

  tags = {
    Name = "${var.project_name}-vpc-${var.environment}"
  }
}

# ==================================================
# SUBNETS
# ==================================================

# Public Subnets (for ALB, NAT Gateway)
resource "aws_subnet" "public" {
  count = length(var.public_subnet_cidrs)

  vpc_id                  = aws_vpc.main.id
  cidr_block              = var.public_subnet_cidrs[count.index]
  availability_zone       = data.aws_availability_zones.available.names[count.index]
  map_public_ip_on_launch = true

  tags = {
    Name = "${var.project_name}-public-${count.index + 1}-${var.environment}"
    Type = "public"
  }
}

# Private Subnets (for EC2, RDS)
resource "aws_subnet" "private" {
  count = length(var.private_subnet_cidrs)

  vpc_id                  = aws_vpc.main.id
  cidr_block              = var.private_subnet_cidrs[count.index]
  availability_zone       = data.aws_availability_zones.available.names[count.index]
  map_public_ip_on_launch = false

  tags = {
    Name = "${var.project_name}-private-${count.index + 1}-${var.environment}"
    Type = "private"
  }
}

# ==================================================
# INTERNET GATEWAY (for public subnet internet access)
# ==================================================

resource "aws_internet_gateway" "main" {
  vpc_id = aws_vpc.main.id

  tags = {
    Name = "${var.project_name}-igw-${var.environment}"
  }
}

# ==================================================
# NAT GATEWAY (for private subnet outbound internet)
# ==================================================

# Elastic IP for NAT Gateway
resource "aws_eip" "nat" {
  domain = "vpc"

  tags = {
    Name = "${var.project_name}-nat-eip-${var.environment}"
  }

  depends_on = [aws_internet_gateway.main]
}

# NAT Gateway in first public subnet
resource "aws_nat_gateway" "main" {
  allocation_id = aws_eip.nat.id
  subnet_id     = aws_subnet.public[0].id

  tags = {
    Name = "${var.project_name}-nat-${var.environment}"
  }

  depends_on = [aws_internet_gateway.main]
}

# ==================================================
# ROUTE TABLES
# ==================================================

# Public Route Table (routes to Internet Gateway)
resource "aws_route_table" "public" {
  vpc_id = aws_vpc.main.id

  route {
    cidr_block = "0.0.0.0/0"
    gateway_id = aws_internet_gateway.main.id
  }

  tags = {
    Name = "${var.project_name}-public-rt-${var.environment}"
  }
}

# Associate public subnets with public route table
resource "aws_route_table_association" "public" {
  count = length(aws_subnet.public)

  subnet_id      = aws_subnet.public[count.index].id
  route_table_id = aws_route_table.public.id
}

# Private Route Table (routes to NAT Gateway)
resource "aws_route_table" "private" {
  vpc_id = aws_vpc.main.id

  route {
    cidr_block     = "0.0.0.0/0"
    nat_gateway_id = aws_nat_gateway.main.id
  }

  tags = {
    Name = "${var.project_name}-private-rt-${var.environment}"
  }
}

# Associate private subnets with private route table
resource "aws_route_table_association" "private" {
  count = length(aws_subnet.private)

  subnet_id      = aws_subnet.private[count.index].id
  route_table_id = aws_route_table.private.id
}
```

### Step 4: Create Outputs

**File:** `terraform/outputs.tf`

```hcl
# ==================================================
# OUTPUT VALUES
# ==================================================

output "vpc_id" {
  description = "ID of the VPC"
  value       = aws_vpc.main.id
}

output "vpc_cidr" {
  description = "CIDR block of the VPC"
  value       = aws_vpc.main.cidr_block
}

output "public_subnet_ids" {
  description = "IDs of public subnets"
  value       = aws_subnet.public[*].id
}

output "private_subnet_ids" {
  description = "IDs of private subnets"
  value       = aws_subnet.private[*].id
}

output "internet_gateway_id" {
  description = "ID of Internet Gateway"
  value       = aws_internet_gateway.main.id
}

output "nat_gateway_id" {
  description = "ID of NAT Gateway"
  value       = aws_nat_gateway.main.id
}

output "availability_zones" {
  description = "Availability zones used"
  value       = data.aws_availability_zones.available.names
}
```

### Step 5: Create Example tfvars

**File:** `terraform/terraform.tfvars.example`

```hcl
# Copy this file to terraform.tfvars and fill in values
# DO NOT commit terraform.tfvars to version control

aws_region   = "us-east-1"
environment  = "staging"
project_name = "employee-engagement"

# Network configuration
vpc_cidr             = "10.0.0.0/16"
public_subnet_cidrs  = ["10.0.1.0/24", "10.0.2.0/24"]
private_subnet_cidrs = ["10.0.10.0/24", "10.0.11.0/24"]
```

---

## Running Terraform

```bash
# Navigate to terraform directory
cd terraform

# Initialize Terraform (downloads providers)
terraform init

# Format code (optional, but good practice)
terraform fmt

# Validate configuration
terraform validate

# Preview changes
terraform plan

# Apply changes (type "yes" to confirm)
terraform apply

# View outputs
terraform output
```

---

## Verification

- [ ] `terraform init` succeeds
- [ ] `terraform validate` shows no errors
- [ ] `terraform plan` shows expected resources
- [ ] VPC created with correct CIDR
- [ ] 2 public subnets in different AZs
- [ ] 2 private subnets in different AZs
- [ ] Internet Gateway attached
- [ ] NAT Gateway created
- [ ] Route tables configured correctly
- [ ] All resources tagged

---

## Check in AWS Console

1. **VPC Dashboard** → Your VPCs → Find `employee-engagement-vpc-staging`
2. **Subnets** → Should see 4 subnets (2 public, 2 private)
3. **Internet Gateways** → Should be attached to VPC
4. **NAT Gateways** → Should be in public subnet
5. **Route Tables** → Public routes to IGW, Private routes to NAT

---

## Learning Objectives

After completing this story, you should understand:
- [ ] VPC and CIDR block design
- [ ] Public vs private subnet differences
- [ ] Internet Gateway vs NAT Gateway
- [ ] Route table configuration
- [ ] Terraform resource syntax
- [ ] Terraform variables and outputs
- [ ] Infrastructure tagging best practices
