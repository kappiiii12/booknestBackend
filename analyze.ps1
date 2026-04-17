# PowerShell Script to run Clean Verify and SonarQube analysis for all microservices.
# Run this inside the D:\booknest directory.
#
# Pre-requisite: Make sure your SonarQube server is running on http://localhost:9000
# Usage: .\analyze.ps1

$services = @("auth-service", "book-service", "cart-service", "order-service", "wishlist-service", "wallet-service", "notification-service")

foreach ($service in $services) {
    Write-Host "`n========================================================" -ForegroundColor Green
    Write-Host "🚀 Analyzing service: $service" -ForegroundColor Green
    Write-Host "========================================================" -ForegroundColor Green
    
    # Run maven verification, tests, JaCoCo, and push to Sonar
    mvn -f "$PWD\$service\pom.xml" clean verify sonar:sonar
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host "❌ Failed on service: $service" -ForegroundColor Red
        exit $LASTEXITCODE
    }
}

Write-Host "`n🎉 Analysis completed successfully for all services!" -ForegroundColor Green
Write-Host "📊 View your projects dashboard on: http://localhost:9000" -ForegroundColor Cyan
