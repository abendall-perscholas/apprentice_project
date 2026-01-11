# STORY-037: Jenkins CI Server Installation

**Module:** CI/CD and Code Quality (311)  
**Date Range:** 4/8 - 4/9  
**Story Points:** 5

---

## What You're Building

A Jenkins CI server with all plugins and tools configured to build both the Java backend and React frontend. This becomes the automation hub for testing and deployment.

---

## Deliverables

| Configuration | Purpose |
|---------------|---------|
| Jenkins installation | CI/CD server |
| Global tool configuration | JDK 17, Maven 3.9, Node.js 18 |
| Required plugins | Git, Pipeline, Maven, NodeJS, Docker |
| Credentials store | GitHub PAT, AWS credentials, Docker Hub |
| First pipeline job | Verify configuration works |

---

## Jenkins Architecture

```
┌──────────────────────────────────────────────────────────────┐
│                       JENKINS SERVER                         │
├──────────────────────────────────────────────────────────────┤
│                                                              │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐          │
│  │   PLUGINS   │  │    TOOLS    │  │ CREDENTIALS │          │
│  ├─────────────┤  ├─────────────┤  ├─────────────┤          │
│  │ Git         │  │ JDK 17      │  │ github-pat  │          │
│  │ Pipeline    │  │ Maven 3.9   │  │ aws-creds   │          │
│  │ Maven Int.  │  │ Node 18     │  │ docker-hub  │          │
│  │ NodeJS      │  │ npm         │  │ sonar-token │          │
│  │ Docker      │  │ Docker      │  │             │          │
│  │ AWS Steps   │  │             │  │             │          │
│  └─────────────┘  └─────────────┘  └─────────────┘          │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐   │
│  │                    PIPELINE JOBS                      │   │
│  ├──────────────────────────────────────────────────────┤   │
│  │ employee-engagement-backend   │ Builds Java backend   │   │
│  │ employee-engagement-frontend  │ Builds React frontend │   │
│  │ employee-engagement-deploy    │ Deploys to AWS        │   │
│  └──────────────────────────────────────────────────────┘   │
│                                                              │
└──────────────────────────────────────────────────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given a clean server environment
When I install Jenkins
Then Jenkins must be accessible at http://localhost:8081
And I can login with admin credentials

Given Jenkins is installed
When I configure global tools
Then JDK 17 must be available
And Maven 3.9 must be available
And Node.js 18 must be available

Given required plugins are installed
When I check plugin status
Then Git, Pipeline, Maven, NodeJS plugins are active

Given credentials are configured
When a pipeline runs
Then it can clone from GitHub
And it can push to AWS
```

---

## Your Task

### Step 1: Install Jenkins

**Windows:**
```powershell
# Download Jenkins WAR file
Invoke-WebRequest -Uri "https://get.jenkins.io/war-stable/latest/jenkins.war" -OutFile "jenkins.war"

# Create Jenkins home directory
mkdir C:\Jenkins

# Set environment variable
$env:JENKINS_HOME = "C:\Jenkins"

# Run Jenkins (use port 8081 to avoid conflicts with Spring Boot)
java -jar jenkins.war --httpPort=8081
```

**macOS/Linux:**
```bash
# Download Jenkins WAR
wget https://get.jenkins.io/war-stable/latest/jenkins.war

# Create Jenkins home
mkdir -p ~/jenkins_home
export JENKINS_HOME=~/jenkins_home

# Run Jenkins
java -jar jenkins.war --httpPort=8081
```

**First-Time Setup:**
1. Navigate to http://localhost:8081
2. Copy initial admin password from console or `$JENKINS_HOME/secrets/initialAdminPassword`
3. Install suggested plugins
4. Create admin user

### Step 2: Install Required Plugins

Navigate to **Manage Jenkins → Plugins → Available Plugins**

Install these plugins:

| Plugin | Purpose |
|--------|---------|
| Git | Clone repositories |
| GitHub | GitHub integration |
| Pipeline | Jenkinsfile support |
| Pipeline: Stage View | Visual pipeline stages |
| Maven Integration | Maven builds |
| NodeJS | Node.js builds |
| Docker Pipeline | Docker support |
| Amazon Web Services SDK | AWS deployments |
| Credentials Binding | Inject credentials |
| JUnit | Test result publishing |
| HTML Publisher | Coverage reports |

### Step 3: Configure Global Tools

Navigate to **Manage Jenkins → Tools**

**JDK Configuration:**
```
Name: JDK17
☑ Install automatically
  Installer: adoptium.net
  Version: jdk-17.x.x+xx
```

**Maven Configuration:**
```
Name: Maven3
☑ Install automatically
  Version: 3.9.x
```

**NodeJS Configuration:**
```
Name: NodeJS18
☑ Install automatically
  Version: 18.x.x
  Global npm packages: (leave empty)
```

### Step 4: Configure Credentials

Navigate to **Manage Jenkins → Credentials → System → Global credentials**

**GitHub Personal Access Token:**
```
Kind: Secret text
Scope: Global
ID: github-pat
Secret: <your GitHub PAT>
Description: GitHub Personal Access Token
```

**AWS Credentials:**
```
Kind: AWS Credentials
Scope: Global
ID: aws-credentials
Access Key ID: <your AWS access key>
Secret Access Key: <your AWS secret key>
Description: AWS Deployment Credentials
```

**Docker Hub (if using Docker):**
```
Kind: Username with password
Scope: Global
ID: dockerhub
Username: <your Docker Hub username>
Password: <your Docker Hub token>
Description: Docker Hub Credentials
```

### Step 5: Create Test Pipeline Job

Navigate to **New Item → Pipeline**

**Name:** `test-jenkins-config`

**Pipeline Script:**
```groovy
pipeline {
    agent any

    tools {
        jdk 'JDK17'
        maven 'Maven3'
        nodejs 'NodeJS18'
    }

    stages {
        stage('Verify Tools') {
            steps {
                echo 'Checking Java...'
                sh 'java -version'

                echo 'Checking Maven...'
                sh 'mvn -version'

                echo 'Checking Node.js...'
                sh 'node --version'
                sh 'npm --version'
            }
        }

        stage('Test Credentials') {
            steps {
                withCredentials([string(credentialsId: 'github-pat', variable: 'GITHUB_TOKEN')]) {
                    echo 'GitHub token is configured (not printing for security)'
                }
            }
        }

        stage('Success') {
            steps {
                echo '✓ Jenkins is configured correctly!'
                echo '✓ All tools are available'
                echo '✓ Credentials are accessible'
            }
        }
    }

    post {
        success {
            echo 'Jenkins configuration verified successfully!'
        }
        failure {
            echo 'Something is not configured correctly. Check the logs.'
        }
    }
}
```

---

## Verification Checklist

- [ ] Jenkins accessible at http://localhost:8081
- [ ] Can login with admin credentials
- [ ] Git plugin installed and configured
- [ ] Pipeline plugin installed
- [ ] Maven Integration plugin installed
- [ ] NodeJS plugin installed
- [ ] JDK17 tool configured
- [ ] Maven3 tool configured
- [ ] NodeJS18 tool configured
- [ ] GitHub credentials stored
- [ ] AWS credentials stored
- [ ] Test pipeline runs successfully

---

## Run the Test Pipeline

1. Open `test-jenkins-config` job
2. Click **Build Now**
3. Watch the console output
4. Verify all stages pass green

**Expected Output:**
```
Checking Java...
openjdk version "17.0.x"

Checking Maven...
Apache Maven 3.9.x

Checking Node.js...
v18.x.x
10.x.x

✓ Jenkins is configured correctly!
✓ All tools are available
✓ Credentials are accessible
```

---

## Troubleshooting

**Jenkins won't start:**
- Check Java is installed: `java -version`
- Check port 8081 is free: `netstat -an | findstr 8081`
- Check JENKINS_HOME is writable

**Plugin installation fails:**
- Check internet connectivity
- Try **Manage Jenkins → Plugins → Advanced → Check now**

**Tools not found in pipeline:**
- Verify tool names match exactly (case-sensitive)
- Check "Install automatically" is enabled

---

## Learning Objectives

After completing this story, you should understand:
- [ ] Jenkins installation and initial configuration
- [ ] Plugin management for CI/CD
- [ ] Global tool configuration (JDK, Maven, Node)
- [ ] Credential management in Jenkins
- [ ] Basic pipeline syntax
- [ ] Pipeline stages and steps
