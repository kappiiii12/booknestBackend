# PowerShell Script to clean build and start all Booknest backend microservices in the background.
# Run this inside the D:\booknest directory.
#
# Usage: .\start-backend.ps1

$ErrorActionPreference = "Stop"

# Create logs directory if not exists
$logDir = "D:\booknest\logs"
if (!(Test-Path $logDir)) {
    New-Item -ItemType Directory -Path $logDir | Out-Null
}

function Start-Service-Background($name, $path, $port) {
    Write-Host "🚀 Starting $name on port $port..." -ForegroundColor Green
    $logFile = "$logDir\$name.log"
    
    # Start the Spring Boot application in background and redirect output to a log file
    Start-Process powershell -ArgumentList "-NoProfile", "-Command", "cd '$path'; mvn spring-boot:run > '$logFile' 2>&1" -WindowStyle Hidden
}

# 1. Start Eureka Server first
Start-Service-Background "eureka-server" "D:\booknest\eureka-server" 8761

# Wait for Eureka Server to be up and listening on port 8761
Write-Host "⏳ Waiting for Eureka Server to bind to port 8761..." -ForegroundColor Yellow
while ($true) {
    $conn = Get-NetTCPConnection -LocalPort 8761 -State Listen -ErrorAction SilentlyContinue
    if ($conn) {
        Write-Host "✅ Eureka Server is UP!" -ForegroundColor Green
        break
    }
    Start-Sleep -Seconds 2
}

# 2. Start API Gateway and other microservices
$services = @(
    [PSCustomObject]@{ name = "api-gateway";          path = "D:\booknest\api-gateway";          port = 8080 },
    [PSCustomObject]@{ name = "auth-service";         path = "D:\booknest\auth-service";         port = 8081 },
    [PSCustomObject]@{ name = "book-service";         path = "D:\booknest\book-service";         port = 8082 },
    [PSCustomObject]@{ name = "cart-service";         path = "D:\booknest\cart-service";         port = 8083 },
    [PSCustomObject]@{ name = "order-service";        path = "D:\booknest\order-service";        port = 8084 },
    [PSCustomObject]@{ name = "wallet-service";       path = "D:\booknest\wallet-service";       port = 8085 },
    [PSCustomObject]@{ name = "wishlist-service";     path = "D:\booknest\wishlist-service";     port = 8088 },
    [PSCustomObject]@{ name = "review-service";       path = "D:\booknest\review-service";       port = 8086 },
    [PSCustomObject]@{ name = "notification-service"; path = "D:\booknest\notification-service"; port = 8087 }
)

foreach ($service in $services) {
    Start-Service-Background $service.name $service.path $service.port
    # Give a small 2-second gap between starting services to avoid high CPU spikes
    Start-Sleep -Seconds 2
}

Write-Host "`n🎉 All microservices are launching in the background!" -ForegroundColor Green
Write-Host "📝 Logs are being written to: $logDir" -ForegroundColor Cyan
Write-Host "🔍 Run 'Get-NetTCPConnection -State Listen' after a minute to verify all ports are active." -ForegroundColor Yellow
