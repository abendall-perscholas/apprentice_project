# ===========================================
# Employee Engagement Platform - Local Startup Script
# ===========================================
# Run this script from the employee_engagement folder:
#   .\start-local.ps1
# ===========================================

param(
    [switch]$SkipDocker,
    [switch]$BackendOnly,
    [switch]$FrontendOnly
)

$ErrorActionPreference = "Continue"
$RootDir = $PSScriptRoot

Write-Host ""
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "  Employee Engagement Platform Startup  " -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""

# ===========================================
# Step 1: Start Docker containers (MySQL & Redis)
# ===========================================
if (-not $SkipDocker -and -not $FrontendOnly) {
    Write-Host "[1/4] Starting Docker containers..." -ForegroundColor Yellow
    
    # Check if Docker is running
    $dockerRunning = docker info 2>&1
    if ($LASTEXITCODE -ne 0) {
        Write-Host "  ERROR: Docker is not running. Please start Docker Desktop." -ForegroundColor Red
        Write-Host "  You can skip Docker with: .\start-local.ps1 -SkipDocker" -ForegroundColor Gray
        exit 1
    }
    
    # MySQL Container
    $mysqlExists = docker ps -a --filter "name=mysql-engagement" --format "{{.Names}}" 2>$null
    if ($mysqlExists -eq "mysql-engagement") {
        $mysqlRunning = docker ps --filter "name=mysql-engagement" --format "{{.Names}}" 2>$null
        if ($mysqlRunning -eq "mysql-engagement") {
            Write-Host "  MySQL container already running" -ForegroundColor Green
        }
        else {
            Write-Host "  Starting existing MySQL container..." -ForegroundColor Gray
            docker start mysql-engagement | Out-Null
            Write-Host "  MySQL container started" -ForegroundColor Green
        }
    }
    else {
        Write-Host "  Creating MySQL container..." -ForegroundColor Gray
        docker run -d --name mysql-engagement -e MYSQL_ROOT_PASSWORD=password -e MYSQL_DATABASE=employee_engagement -p 3306:3306 mysql:8 | Out-Null
        Write-Host "  MySQL container created and started" -ForegroundColor Green
        Write-Host "  Waiting for MySQL to initialize (15 seconds)..." -ForegroundColor Gray
        Start-Sleep -Seconds 15
    }
    
    # Redis Container
    $redisExists = docker ps -a --filter "name=redis-local" --format "{{.Names}}" 2>$null
    if ($redisExists -eq "redis-local") {
        $redisRunning = docker ps --filter "name=redis-local" --format "{{.Names}}" 2>$null
        if ($redisRunning -eq "redis-local") {
            Write-Host "  Redis container already running" -ForegroundColor Green
        }
        else {
            Write-Host "  Starting existing Redis container..." -ForegroundColor Gray
            docker start redis-local | Out-Null
            Write-Host "  Redis container started" -ForegroundColor Green
        }
    }
    else {
        Write-Host "  Creating Redis container..." -ForegroundColor Gray
        docker run -d --name redis-local -p 6379:6379 redis:7-alpine | Out-Null
        Write-Host "  Redis container created and started" -ForegroundColor Green
    }
    
    Write-Host ""
}
else {
    Write-Host "[1/4] Skipping Docker containers" -ForegroundColor Gray
    Write-Host ""
}

# ===========================================
# Step 2: Build Backend (if needed)
# ===========================================
if (-not $FrontendOnly) {
    Write-Host "[2/4] Checking backend build..." -ForegroundColor Yellow
    
    $jarPath = Join-Path $RootDir "backend\target\employee-engagement-platform-0.0.1-SNAPSHOT.jar"
    if (-not (Test-Path $jarPath)) {
        Write-Host "  Building backend (this may take a minute)..." -ForegroundColor Gray
        Push-Location (Join-Path $RootDir "backend")
        mvn clean install -DskipTests -q
        if ($LASTEXITCODE -ne 0) {
            Write-Host "  ERROR: Backend build failed!" -ForegroundColor Red
            Pop-Location
            exit 1
        }
        Pop-Location
        Write-Host "  Backend built successfully" -ForegroundColor Green
    }
    else {
        Write-Host "  Backend JAR already exists" -ForegroundColor Green
    }
    Write-Host ""
}

# ===========================================
# Step 3: Start Backend
# ===========================================
if (-not $FrontendOnly) {
    Write-Host "[3/4] Starting Backend (Spring Boot)..." -ForegroundColor Yellow
    
    $backendDir = Join-Path $RootDir "backend"
    $jarPath = Join-Path $backendDir "target\employee-engagement-platform-0.0.1-SNAPSHOT.jar"
    
    # Start backend in a new window
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$backendDir'; Write-Host 'Starting Spring Boot Backend...' -ForegroundColor Cyan; java -jar '$jarPath' --spring.profiles.active=local"
    
    Write-Host "  Backend starting in new window..." -ForegroundColor Green
    Write-Host "  API will be available at: http://localhost:8080" -ForegroundColor Gray
    Write-Host "  Health check: http://localhost:8080/actuator/health" -ForegroundColor Gray
    Write-Host ""
    
    # Wait for backend to start
    Write-Host "  Waiting for backend to initialize (10 seconds)..." -ForegroundColor Gray
    Start-Sleep -Seconds 10
}

# ===========================================
# Step 4: Start Frontend
# ===========================================
if (-not $BackendOnly) {
    Write-Host "[4/4] Starting Frontend (React + Vite)..." -ForegroundColor Yellow
    
    $frontendDir = Join-Path $RootDir "frontend"
    
    # Check if node_modules exists
    $nodeModules = Join-Path $frontendDir "node_modules"
    if (-not (Test-Path $nodeModules)) {
        Write-Host "  Installing frontend dependencies..." -ForegroundColor Gray
        Push-Location $frontendDir
        npm install
        Pop-Location
    }
    
    # Start frontend in a new window
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$frontendDir'; Write-Host 'Starting React Frontend...' -ForegroundColor Cyan; npm run dev"
    
    Write-Host "  Frontend starting in new window..." -ForegroundColor Green
    Write-Host "  UI will be available at: http://localhost:5173" -ForegroundColor Gray
    Write-Host ""
}

# ===========================================
# Summary
# ===========================================
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "  Startup Complete!                     " -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "  Services:" -ForegroundColor White
Write-Host "  - MySQL:    localhost:3306" -ForegroundColor Gray
Write-Host "  - Redis:    localhost:6379" -ForegroundColor Gray
Write-Host "  - Backend:  http://localhost:8080" -ForegroundColor Gray
Write-Host "  - Frontend: http://localhost:5173" -ForegroundColor Gray
Write-Host ""
Write-Host "  To stop everything:" -ForegroundColor White
Write-Host "  - Close the PowerShell windows" -ForegroundColor Gray
Write-Host "  - Run: docker stop mysql-engagement redis-local" -ForegroundColor Gray
Write-Host ""
Write-Host "  Opening browser in 5 seconds..." -ForegroundColor Yellow
Start-Sleep -Seconds 5
Start-Process "http://localhost:5173"
