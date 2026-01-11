# ===========================================
# Employee Engagement Platform - Stop Script
# ===========================================
# Run this script to stop all services:
#   .\stop-local.ps1
# ===========================================

Write-Host ""
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "  Stopping Employee Engagement Platform " -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""

# Stop Java processes (Spring Boot)
Write-Host "[1/3] Stopping backend processes..." -ForegroundColor Yellow
$javaProcesses = Get-Process -Name "java" -ErrorAction SilentlyContinue
if ($javaProcesses) {
    $javaProcesses | Stop-Process -Force
    Write-Host "  Backend stopped" -ForegroundColor Green
} else {
    Write-Host "  No backend processes found" -ForegroundColor Gray
}

# Stop Node processes (Vite dev server)
Write-Host "[2/3] Stopping frontend processes..." -ForegroundColor Yellow
$nodeProcesses = Get-Process -Name "node" -ErrorAction SilentlyContinue
if ($nodeProcesses) {
    $nodeProcesses | Stop-Process -Force
    Write-Host "  Frontend stopped" -ForegroundColor Green
} else {
    Write-Host "  No frontend processes found" -ForegroundColor Gray
}

# Stop Docker containers
Write-Host "[3/3] Stopping Docker containers..." -ForegroundColor Yellow
$dockerRunning = docker info 2>&1
if ($LASTEXITCODE -eq 0) {
    docker stop mysql-engagement redis-local 2>$null
    Write-Host "  Docker containers stopped" -ForegroundColor Green
} else {
    Write-Host "  Docker not running" -ForegroundColor Gray
}

Write-Host ""
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "  All services stopped!                 " -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""
