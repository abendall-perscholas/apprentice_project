# Employee Engagement Platform

A full-stack web application where employees earn recognition points and redeem rewards. Built with React + TypeScript frontend and Spring Boot backend.

---

## 📋 Prerequisites

Before you begin, ensure you have the following installed:

| Tool | Version | Download |
|------|---------|----------|
| **Node.js** | 18.x or higher | [nodejs.org](https://nodejs.org/) |
| **Java JDK** | 17 | [Adoptium](https://adoptium.net/) |
| **Maven** | 3.8+ | [maven.apache.org](https://maven.apache.org/) |
| **MySQL** | 8.x | [mysql.com](https://dev.mysql.com/downloads/) |
| **Git** | Latest | [git-scm.com](https://git-scm.com/) |

Optional (for rate limiting features):
- **Docker** - for running Redis locally

---

## 🚀 Quick Start

### 1. Clone the Repository

```bash
git clone <repository-url>
cd employee_engagement
```

### 2. One-Command Startup (Recommended)

```powershell
# Start everything (MySQL, Redis, Backend, Frontend)
.\start-local.ps1
```

This script will:
- Start MySQL and Redis Docker containers
- Build the backend (if needed)
- Launch the Spring Boot backend
- Install frontend dependencies (if needed)
- Launch the React frontend
- Open your browser to the application

**Options:**
```powershell
.\start-local.ps1 -SkipDocker      # Skip Docker containers
.\start-local.ps1 -BackendOnly     # Only start backend
.\start-local.ps1 -FrontendOnly    # Only start frontend
```

**To stop everything:**
```powershell
.\stop-local.ps1
```

---

### Manual Setup (Alternative)

## 🗄️ Database Setup (MySQL)

### Option A: Local MySQL Installation

1. **Start MySQL Service**
   ```bash
   # Windows (if installed as service)
   net start mysql
   
   # Or open MySQL Workbench
   ```

2. **Create the Database**
   ```sql
   CREATE DATABASE employee_engagement;
   ```

3. **Verify Connection**
   ```bash
   mysql -u root -p -e "SHOW DATABASES;"
   ```

### Option B: Docker (Recommended)

```powershell
# PowerShell (Windows)
docker run -d --name mysql-engagement -e MYSQL_ROOT_PASSWORD=password -e MYSQL_DATABASE=employee_engagement -p 3306:3306 mysql:8
```

```bash
# Git Bash / Linux / Mac
docker run -d \
  --name mysql-engagement \
  -e MYSQL_ROOT_PASSWORD=password \
  -e MYSQL_DATABASE=employee_engagement \
  -p 3306:3306 \
  mysql:8
```

### Default Database Credentials

| Setting | Value |
|---------|-------|
| Host | `localhost` |
| Port | `3306` |
| Database | `employee_engagement` |
| Username | `root` |
| Password | `password` |

> 💡 The backend will auto-create tables on first startup (`ddl-auto=update`)

---

## ⚙️ Backend Setup (Spring Boot)

### 1. Navigate to Backend Directory

```bash
cd backend
```

### 2. Configure Environment (Optional)

The default settings work out of the box with local MySQL. To customize, set environment variables:

```bash
# Windows PowerShell
$env:DB_HOST="localhost"
$env:DB_PORT="3306"
$env:DB_NAME="employee_engagement"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="password"
```

```bash
# Git Bash / Linux / Mac
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=employee_engagement
export DB_USERNAME=root
export DB_PASSWORD=password
```

### 3. Build the Application

```bash
mvn clean install
```

### 4. Run the Backend

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

Or run the JAR directly:

```bash
java -jar target/employee-engagement-platform-0.0.1-SNAPSHOT.jar --spring.profiles.active=local
```

### 5. Verify Backend is Running

- **Health Check:** http://localhost:8080/actuator/health
- **API Base:** http://localhost:8080/api

---

## 🎨 Frontend Setup (React + TypeScript)

### 1. Navigate to Frontend Directory

```bash
cd frontend
```

### 2. Install Dependencies

```bash
npm install
```

### 3. Start Development Server

```bash
npm run dev
```

### 4. Access the Application

Open your browser to: **http://localhost:5173**

### Available Scripts

| Command | Description |
|---------|-------------|
| `npm run dev` | Start development server (hot reload) |
| `npm run build` | Build for production |
| `npm run preview` | Preview production build |
| `npm run lint` | Run ESLint |
| `npm run type-check` | TypeScript type checking |

---

## 🔴 Redis Setup (Optional - For Rate Limiting)

Rate limiting requires Redis. Skip this if not using rate limiting features.

### Using Docker

```bash
docker run -d --name redis-local -p 6379:6379 redis:7-alpine
```

### Verify Redis

```bash
docker exec -it redis-local redis-cli ping
# Should return: PONG
```

---

## 📁 Project Structure

```
employee_engagement/
├── backend/                 # Spring Boot API
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/       # Java source code
│   │   │   └── resources/  # Configuration files
│   │   └── test/           # Unit & integration tests
│   └── pom.xml             # Maven dependencies
│
├── frontend/               # React + TypeScript UI
│   ├── src/
│   │   ├── components/     # Reusable UI components
│   │   ├── pages/          # Page components
│   │   ├── services/       # API service layer
│   │   ├── context/        # React context providers
│   │   ├── types/          # TypeScript interfaces
│   │   └── utils/          # Utility functions
│   └── package.json        # NPM dependencies
│
├── docs/                   # Documentation
├── lessons/                # Course lesson materials
└── stories/                # User stories by Epic
```

---

## 🔧 Troubleshooting

### MySQL Connection Refused

```
Communications link failure
```

**Solution:** Ensure MySQL is running:
```bash
# Windows
net start mysql

# Check if MySQL is listening
netstat -an | findstr 3306
```

### Port Already in Use

```
Port 8080 is already in use
```

**Solution:** Kill the process or use a different port:
```bash
# Find process using port 8080
netstat -ano | findstr 8080

# Kill by PID
taskkill /PID <pid> /F

# Or run on different port
mvn spring-boot:run -Dserver.port=8081
```

### Frontend Can't Connect to Backend

**Solution:** Ensure CORS is configured. The backend allows:
- `http://localhost:3000`
- `http://localhost:5173`
- `http://localhost:4200`

---

## 🧪 Running Tests

### Backend Tests

```bash
cd backend
mvn test
```

### Frontend Lint

```bash
cd frontend
npm run lint
```

---

## 📚 Related Documentation

- [Architecture Overview](docs/architecture.md)
- [API Documentation](backend/postman_collection.json) - Import into Postman
- [User Stories](stories/) - Feature requirements by Epic

---

## 👥 Course Context

This application is the reference implementation for the **Per Scholas Cloud Engineering** bootcamp, covering:

| Module | Technology |
|--------|------------|
| 304 | SQL Foundations (MySQL) |
| 305 | JDBC and Hibernate |
| 306 | JUnit Testing |
| 308-317 | Frontend (React + TypeScript) |
| 309 | Java EE / Spring Boot |
| 310 | Web Services (REST APIs) |
| 311 | AWS & Terraform Deployment |

---

*Happy coding! 🚀*
