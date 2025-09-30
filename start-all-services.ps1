# Complete FoodieExpress Microservices Startup Script
Write-Host "🚀 Starting FoodieExpress Microservices Platform..." -ForegroundColor Cyan
Write-Host "=================================================" -ForegroundColor Cyan

$baseDir = "c:\Users\sanji\OneDrive\Desktop\ApcProject - Copy"

# Kill existing Java processes
Write-Host "🧹 Cleaning up existing services..." -ForegroundColor Yellow
Get-Process java -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
Start-Sleep -Seconds 3

# Define services with their details
$services = @(
    @{ Name = "Service Registry"; Path = "Service_Registry"; Port = 8761; Wait = 25 },
    @{ Name = "Auth Service"; Path = "auth-service\auth-service"; Port = 8081; Wait = 20 },
    @{ Name = "User Service"; Path = "user-service"; Port = 8083; Wait = 20 },
    @{ Name = "Restaurant Service"; Path = "restaurant-service"; Port = 8086; Wait = 20 },
    @{ Name = "Menu Service"; Path = "menu-service"; Port = 8087; Wait = 20 },
    @{ Name = "Payment Service"; Path = "payment-service"; Port = 8088; Wait = 20 },
    @{ Name = "Delivery Service"; Path = "delivery-service"; Port = 8085; Wait = 20 },
    @{ Name = "Order Service"; Path = "order-service"; Port = 8084; Wait = 25 }
)

foreach ($service in $services) {
    Write-Host ""
    Write-Host "🚀 Starting $($service.Name)..." -ForegroundColor Green
    
    $servicePath = Join-Path $baseDir $service.Path
    $targetPath = Join-Path $servicePath "target"
    
    # Find JAR file in target directory
    $jarFile = Get-ChildItem -Path $targetPath -Filter "*.jar" -ErrorAction SilentlyContinue | Select-Object -First 1
    
    if ($jarFile) {
        $jarPath = $jarFile.FullName
        
        # Start the service in background
        $processArgs = @{
            FilePath = "java"
            ArgumentList = @("-jar", "`"$jarPath`"")
            WorkingDirectory = $servicePath
            WindowStyle = "Hidden"
            PassThru = $true
        }
        
        try {
            $process = Start-Process @processArgs
            Write-Host "✅ $($service.Name) started (PID: $($process.Id)) on port $($service.Port)" -ForegroundColor Green
            
            # Wait for service to initialize
            Write-Host "⏳ Waiting $($service.Wait) seconds for $($service.Name) to initialize..." -ForegroundColor Yellow
            Start-Sleep -Seconds $service.Wait
            
        } catch {
            Write-Host "❌ Failed to start $($service.Name): $($_.Exception.Message)" -ForegroundColor Red
        }
    } else {
        Write-Host "❌ JAR file not found for $($service.Name) in $targetPath" -ForegroundColor Red
        Write-Host "🔨 Try building the service first with: mvn clean package -DskipTests" -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "🔍 Verifying Service Status..." -ForegroundColor Cyan
Write-Host "------------------------------" -ForegroundColor Cyan

foreach ($service in $services) {
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:$($service.Port)" -UseBasicParsing -TimeoutSec 5
        Write-Host "✅ $($service.Name): RUNNING (Port $($service.Port))" -ForegroundColor Green
    } catch {
        Write-Host "⚠️  $($service.Name): NOT READY (Port $($service.Port))" -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "🌟 FOODIEEXPRESS PLATFORM READY!" -ForegroundColor Green
Write-Host "=================================" -ForegroundColor Green
Write-Host ""
Write-Host "📱 ACCESS POINTS:" -ForegroundColor Cyan
Write-Host "🏠 Main Dashboard: http://localhost:8081" -ForegroundColor White
Write-Host "🍽️  Order Management: http://localhost:8084/orders" -ForegroundColor White
Write-Host "🔧 Service Registry: http://localhost:8761" -ForegroundColor White
Write-Host ""
Write-Host "👤 USER TESTING STEPS:" -ForegroundColor Yellow
Write-Host "1. Open browser → http://localhost:8081" -ForegroundColor White
Write-Host "2. Register/Login" -ForegroundColor White
Write-Host "3. Click 'Orders' tab → Should open Order Management" -ForegroundColor White
Write-Host "4. Test the complete integrated platform!" -ForegroundColor White
Write-Host ""