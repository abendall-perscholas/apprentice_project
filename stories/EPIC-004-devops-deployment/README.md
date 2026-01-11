# EPIC-004: DevOps and Deployment

**Module Dates:** 4/8 - 4/16  
**Total Story Points:** 34

---

## Epic Overview

This epic covers CI/CD pipeline setup, AWS infrastructure provisioning with Terraform, and deployment automation. Students will learn professional DevOps practices including infrastructure as code, automated testing, and zero-downtime deployments.

---

## Learning Path

```
Week 1: CI/CD Fundamentals (4/8 - 4/9)
├── STORY-036: Git Repository and Branching Strategy (3 pts)
├── STORY-037: Jenkins CI Server Installation (5 pts)
└── STORY-038: Multi-Stage CI/CD Pipeline (8 pts)

Week 2: AWS Infrastructure (4/10 - 4/16)
├── STORY-039: AWS VPC and Networking with Terraform (5 pts)
├── STORY-040: AWS RDS MySQL with Terraform (5 pts)
├── STORY-041: AWS EC2, ALB, and Frontend Hosting (8 pts)
└── STORY-042: Deployment Scripts and Automation (5 pts)
```

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────────────┐
│                           DEVELOPMENT                                   │
│  ┌──────────┐    ┌──────────┐    ┌──────────┐    ┌──────────┐         │
│  │   Git    │───>│  GitHub  │───>│ Jenkins  │───>│   AWS    │         │
│  │ (Local)  │    │  (Repo)  │    │  (CI/CD) │    │ (Deploy) │         │
│  └──────────┘    └──────────┘    └──────────┘    └──────────┘         │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│                         AWS ARCHITECTURE                                │
│                                                                         │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │                        CLOUDFRONT                                │   │
│  │              (CDN - Frontend + API Gateway)                      │   │
│  └──────────────────────────┬──────────────────────────────────────┘   │
│                             │                                           │
│         ┌───────────────────┼───────────────────┐                      │
│         ▼                   ▼                   │                       │
│  ┌─────────────┐    ┌─────────────┐            │                       │
│  │  S3 Bucket  │    │     ALB     │            │                       │
│  │ (Frontend)  │    │ (Public)    │            │                       │
│  └─────────────┘    └──────┬──────┘            │                       │
│                            │                    │                       │
│  ┌─────────────────────────┼────────────────────┼─────────────────────┐│
│  │                PRIVATE SUBNETS               │                     ││
│  │         ┌───────────────┼───────────────┐    │                     ││
│  │         ▼               ▼               │    │                     ││
│  │   ┌──────────┐    ┌──────────┐         │    │                     ││
│  │   │   EC2    │    │   EC2    │         │    │                     ││
│  │   │ Backend  │    │ Backend  │         │    │                     ││
│  │   └────┬─────┘    └────┬─────┘         │    │                     ││
│  │        │               │               │    │                     ││
│  │        └───────┬───────┘               │    │                     ││
│  │                ▼                       │    │                     ││
│  │         ┌──────────┐                   │    │                     ││
│  │         │   RDS    │                   │    │                     ││
│  │         │  MySQL   │                   │    │                     ││
│  │         └──────────┘                   │    │                     ││
│  └────────────────────────────────────────┴────┴─────────────────────┘│
└─────────────────────────────────────────────────────────────────────────┘
```

---

## Stories in This Epic

| Story | Title | Points | Dependencies |
|-------|-------|--------|--------------|
| [STORY-036](STORY-036-git-repository.md) | Git Repository and Branching Strategy | 3 | None |
| [STORY-037](STORY-037-jenkins-setup.md) | Jenkins CI Server Installation | 5 | STORY-036 |
| [STORY-038](STORY-038-cicd-pipeline.md) | Multi-Stage CI/CD Pipeline | 8 | STORY-037 |
| [STORY-039](STORY-039-aws-vpc.md) | AWS VPC and Networking | 5 | STORY-038 |
| [STORY-040](STORY-040-aws-rds.md) | AWS RDS MySQL | 5 | STORY-039 |
| [STORY-041](STORY-041-aws-ec2.md) | AWS EC2, ALB, Frontend Hosting | 8 | STORY-040 |
| [STORY-042](STORY-042-deployment-scripts.md) | Deployment Scripts | 5 | STORY-041 |

---

## Prerequisites

Before starting this epic, ensure:
- [ ] EPIC-001 (Frontend) is complete
- [ ] EPIC-002 (Database) is complete
- [ ] EPIC-003 (Backend) is complete
- [ ] AWS account with appropriate permissions
- [ ] Terraform installed locally
- [ ] AWS CLI configured

---

## Key Technologies

| Technology | Purpose |
|------------|---------|
| Git/GitHub | Version control and collaboration |
| Jenkins | CI/CD automation server |
| Terraform | Infrastructure as Code |
| AWS VPC | Network isolation |
| AWS RDS | Managed MySQL database |
| AWS EC2 | Backend application servers |
| AWS ALB | Load balancing |
| AWS S3 | Frontend static hosting |
| AWS CloudFront | CDN and API routing |
| AWS Secrets Manager | Credential management |
| AWS SSM | Secure EC2 access |

---

## Security Highlights

- ✅ Backend servers in **private subnets** (no public IPs)
- ✅ Database in **private subnets** (no public access)
- ✅ Security groups **chain** (ALB → EC2 → RDS)
- ✅ Credentials in **Secrets Manager** (not in code)
- ✅ SSM for access (no SSH keys to manage)
- ✅ S3 with **Origin Access Control** (not public)
- ✅ HTTPS everywhere via CloudFront
