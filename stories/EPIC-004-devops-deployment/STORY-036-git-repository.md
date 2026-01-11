# STORY-036: Git Repository and Branching Strategy

**Module:** CI/CD and Code Quality (311)  
**Date Range:** 4/8 - 4/9  
**Story Points:** 3

---

## What You're Building

A professional Git workflow with branching strategy, commit conventions, and pull request templates. This establishes team collaboration practices for the project.

---

## Deliverables

| File | Purpose |
|------|---------|
| `.gitignore` | Exclude build artifacts, secrets, IDE files |
| `.github/PULL_REQUEST_TEMPLATE.md` | Standardized PR descriptions |
| `.github/CODEOWNERS` | Automatic reviewer assignment |
| `README.md` (repository root) | Project overview and setup instructions |
| `CONTRIBUTING.md` | Contribution guidelines |

---

## Git Workflow Overview

```
main ─────────●────────────────────●────────────────────●─── (production releases)
              │                    ↑                    ↑
              │                    │                    │
develop ──────●────●────●────●────●────●────●────●────●─── (integration branch)
                   │              ↑    │              ↑
                   │    ┌─────────┘    │    ┌─────────┘
feature/STORY-001 ─┴────●              │    │
                                       │    │
feature/STORY-002 ─────────────────────┴────●


Branches:
- main      → Production code (protected, requires PR + approval)
- develop   → Integration branch (protected, requires PR)
- feature/* → Individual story work (feature/STORY-036-git-setup)
- hotfix/*  → Emergency fixes (hotfix/fix-critical-bug)
- release/* → Release preparation (release/v1.0.0)
```

---

## Acceptance Criteria

```gherkin
Given I initialize a Git repository
When I check the repository structure
Then a comprehensive .gitignore must exist
And a README with setup instructions must exist
And PR templates must be configured
And commit message format must be documented

Given I create a feature branch
When I name the branch
Then it must follow the pattern "feature/STORY-XXX-description"

Given I make a commit
When I write the message
Then it must follow conventional commit format
```

---

## Your Task

### Step 1: Create .gitignore

**File:** `.gitignore` (repository root)

```gitignore
# === IDE Files ===
.idea/
*.iml
.vscode/
*.swp
*.swo

# === Java Backend ===
backend/target/
*.class
*.jar
*.war
*.log

# === Node/Frontend ===
node_modules/
frontend/dist/
frontend/coverage/
*.tsbuildinfo

# === Environment & Secrets ===
.env
.env.local
.env.*.local
*.pem
*.key
application-local.properties

# === OS Files ===
.DS_Store
Thumbs.db

# === Terraform ===
.terraform/
*.tfstate
*.tfstate.*
*.tfvars
!example.tfvars

# === Testing ===
coverage/
*.lcov
test-results/
```

### Step 2: Create README

**File:** `README.md` (repository root)

```markdown
# Employee Engagement Platform

A points-based rewards system for employee recognition.

## Project Structure

```
├── frontend/       # React + TypeScript (Vite)
├── backend/        # Spring Boot 3.2 (Java 17)
├── terraform/      # AWS Infrastructure as Code
└── scripts/        # Deployment automation
```

## Quick Start

### Prerequisites
- Java 17+
- Node.js 18+
- Maven 3.9+
- MySQL 8.x (or H2 for development)

### Backend
```bash
cd backend
mvn spring-boot:run -Dspring.profiles.active=dev
```
Backend runs at http://localhost:8080

### Frontend
```bash
cd frontend
npm install
npm run dev
```
Frontend runs at http://localhost:5173

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.
```

### Step 3: Create CONTRIBUTING.md

**File:** `CONTRIBUTING.md`

```markdown
# Contributing Guidelines

## Branch Naming

| Type | Pattern | Example |
|------|---------|---------|
| Feature | `feature/STORY-XXX-description` | `feature/STORY-036-git-setup` |
| Bug Fix | `fix/STORY-XXX-description` | `fix/STORY-045-login-error` |
| Hotfix | `hotfix/description` | `hotfix/critical-security-patch` |
| Release | `release/vX.Y.Z` | `release/v1.0.0` |

## Commit Messages

We use [Conventional Commits](https://conventionalcommits.org/):

```
<type>(<scope>): <description>

[optional body]
```

### Types
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation only
- `style`: Formatting (no code change)
- `refactor`: Code restructuring
- `test`: Adding tests
- `chore`: Maintenance tasks

### Examples
```
feat(auth): add JWT token generation
fix(orders): correct points calculation for partial orders
docs(readme): update setup instructions
test(rewards): add unit tests for RewardService
```

## Pull Request Process

1. Create branch from `develop`
2. Make changes with proper commits
3. Push and create Pull Request
4. Request review from team member
5. Address feedback
6. Squash and merge after approval

## Code Review Checklist

- [ ] Code compiles without warnings
- [ ] Tests pass
- [ ] New code has tests
- [ ] Documentation updated (if needed)
- [ ] No secrets in code
```

### Step 4: Create PR Template

**File:** `.github/PULL_REQUEST_TEMPLATE.md`

```markdown
## Description
<!-- What does this PR do? -->

## Related Story
<!-- Link to story: STORY-XXX -->

## Type of Change
- [ ] Feature (new functionality)
- [ ] Bug fix
- [ ] Refactoring (no functional change)
- [ ] Documentation
- [ ] Configuration

## Testing
<!-- How did you test this? -->
- [ ] Unit tests added/updated
- [ ] Manual testing completed
- [ ] Integration tests pass

## Screenshots
<!-- If UI changes, add screenshots -->

## Checklist
- [ ] Code follows project style guidelines
- [ ] Self-review completed
- [ ] No console.log or debug statements
- [ ] No hardcoded secrets or credentials
- [ ] Documentation updated if needed
```

### Step 5: Create CODEOWNERS

**File:** `.github/CODEOWNERS`

```
# Default reviewers for all files
* @team-leads

# Backend code requires backend team review
/backend/ @backend-team

# Frontend code requires frontend team review
/frontend/ @frontend-team

# Infrastructure changes require DevOps review
/terraform/ @devops-team
*.tf @devops-team

# CI/CD changes require DevOps review
Jenkinsfile @devops-team
/.github/ @devops-team
```

---

## Verification

- [ ] `.gitignore` excludes target/, node_modules/, .env files
- [ ] README provides clear setup instructions
- [ ] CONTRIBUTING explains branch naming and commits
- [ ] PR template includes all required sections
- [ ] CODEOWNERS assigns appropriate reviewers

---

## Git Commands Reference

```bash
# Create and switch to feature branch
git checkout -b feature/STORY-036-git-setup

# Stage all changes
git add .

# Commit with conventional message
git commit -m "feat(devops): add git repository configuration"

# Push branch to remote
git push -u origin feature/STORY-036-git-setup

# Create PR (use GitHub CLI or web interface)
gh pr create --title "feat(devops): add git repository configuration" \
  --body "Adds .gitignore, README, and PR templates"

# After approval, merge via GitHub (squash and merge recommended)
```

---

## Learning Objectives

After completing this story, you should understand:
- [ ] GitFlow branching strategy
- [ ] Conventional commit message format
- [ ] Purpose and structure of .gitignore
- [ ] GitHub PR templates for consistency
- [ ] CODEOWNERS for automatic review assignment
