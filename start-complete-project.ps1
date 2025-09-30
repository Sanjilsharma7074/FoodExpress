# Complete FoodieExpress Microservices Startup Script
# This script starts all services in the correct order

Write-Host "🚀 Starting FoodieExpress Microservices Platform..." -ForegroundColor Cyan
Write-Host "=================================================" -ForegroundColor Cyan
Write-Host ""

# Define services in startup order
$services = @(
    @{
        Name = "Service Registry (Eureka)"
        Path = "Service_Registry"
        Port = 8761
        Jar = "service_registry-0.0.1-SNAPSHOT.jar"
        StartupTime = 15
        Priority = 1
    },
    @{
        Name = "Auth Service (Dashboard)"
        Path = "auth-service\auth-service"
        Port = 8081
        Jar = "auth-service-0.0.1-SNAPSHOT.jar"
        StartupTime = 20
        Priority = 2
    },
    @{
        Name = "User Service"
        Path = "user-service"
        Port = 8083
        Jar = "user-service-0.0.1-SNAPSHOT.jar"
        StartupTime = 20
        Priority = 3
    },
    @{
        Name = "Restaurant Service"
        Path = "restaurant-service"
        Port = 8086
        Jar = "restaurant-service-0.0.1-SNAPSHOT.jar"
        StartupTime = 20
        Priority = 3
    },
    @{
        Name = "Menu Service"
        Path = "menu-service"
        Port = 8087
        Jar = "menu-service-0.0.1-SNAPSHOT.jar"
        StartupTime = 20
        Priority = 3
    },
    @{
        Name = "Payment Service"
        Path = "payment-service"
        Port = 8088
        Jar = "payment-service-0.0.1-SNAPSHOT.jar"
        StartupTime = 20
        Priority = 3
    },
    @{
        Name = "Delivery Service"
        Path = "delivery-service"
        Port = 8085
        Jar = "delivery-service-0.0.1-SNAPSHOT.jar"
        StartupTime = 20
        Priority = 3
    },
    @{
        Name = "Order Service (with Microservice Integration)"
        Path = "order-service"
        Port = 8084
        Jar = "order-service-0.0.1-SNAPSHOT.jar"
        StartupTime = 25
        Priority = 4
    }
)

$baseDir = "c:\Users\sanji\OneDrive\Desktop\ApcProject - Copy"
$processes = @()

# Function to check if port is available
function Test-Port {
    param($Port)
    try {
        $connection = Get-NetTCPConnection -LocalPort $Port -ErrorAction SilentlyContinue
        return $connection -ne $null
    } catch {
        return $false
    }
}

# Function to build service if needed
function Build-Service {
    param($ServicePath, $ServiceName)
    
    $fullPath = Join-Path $baseDir $ServicePath
    Write-Host "🔨 Building $ServiceName..." -ForegroundColor Yellow
    
    Push-Location $fullPath
    try {
        if (Test-Path "pom.xml") {
            $buildResult = & mvn clean package -DskipTests -q 2>&1
            if ($LASTEXITCODE -eq 0) {
                Write-Host "✅ $ServiceName built successfully" -ForegroundColor Green
                return $true
            } else {
                Write-Host "❌ $ServiceName build failed" -ForegroundColor Red
                return $false
            }
        } else {
            Write-Host "⚠️  No pom.xml found for $ServiceName" -ForegroundColor Yellow
            return $false
        }
    } finally {
        Pop-Location
    }
}

# Function to start a service
function Start-Service {
    param($Service)
    
    $servicePath = Join-Path $baseDir $Service.Path
    $jarPath = Join-Path (Join-Path $servicePath "target") $Service.Jar
    
    # Check if port is already in use
    if (Test-Port $Service.Port) {
        Write-Host "⚠️  Port $($Service.Port) is already in use. $($Service.Name) may already be running." -ForegroundColor Yellow
        return $null
    }
    
    # Check if JAR exists, build if not
    if (-not (Test-Path $jarPath)) {
        Write-Host "📦 JAR not found for $($Service.Name). Building..." -ForegroundColor Yellow
        if (-not (Build-Service $Service.Path $Service.Name)) {
            Write-Host "❌ Failed to build $($Service.Name). Skipping..." -ForegroundColor Red
            return $null
        }
    }
    
    # Start the service
    Write-Host "🚀 Starting $($Service.Name) on port $($Service.Port)..." -ForegroundColor Green
    
    $processInfo = New-Object System.Diagnostics.ProcessStartInfo
    $processInfo.FileName = "java"
    $processInfo.Arguments = "-jar `"$jarPath`""
    $processInfo.WorkingDirectory = $servicePath
    $processInfo.WindowStyle = [System.Diagnostics.ProcessWindowStyle]::Hidden
    $processInfo.CreateNoWindow = $true
    
    $process = [System.Diagnostics.Process]::Start($processInfo)
    
    if ($process) {
        Write-Host "✅ $($Service.Name) started (PID: $($process.Id))" -ForegroundColor Green
        return @{
            Name = $Service.Name
            Process = $process
            Port = $Service.Port
            StartTime = Get-Date
        }
    } else {
        Write-Host "❌ Failed to start $($Service.Name)" -ForegroundColor Red
        return $null
    }
}

# Function to wait for service to be ready
function Wait-ForService {
    param($Service, $TimeoutSeconds = 60)
    
    Write-Host "⏳ Waiting for $($Service.Name) to be ready on port $($Service.Port)..." -ForegroundColor Yellow
    
    $timeout = (Get-Date).AddSeconds($TimeoutSeconds)
    while ((Get-Date) -lt $timeout) {
        try {
            $response = Invoke-WebRequest -Uri "http://localhost:$($Service.Port)" -Method GET -UseBasicParsing -TimeoutSec 2 -ErrorAction Stop
            Write-Host "✅ $($Service.Name) is ready!" -ForegroundColor Green
            return $true
        } catch {
            Start-Sleep -Seconds 2
        }
    }
    
    Write-Host "⚠️  $($Service.Name) did not respond within $TimeoutSeconds seconds" -ForegroundColor Yellow
    return $false
}

try {
    # Kill any existing Java processes to start fresh
    Write-Host "🧹 Cleaning up existing services..." -ForegroundColor Yellow
    Get-Process java -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
    Start-Sleep -Seconds 3
    
    # Start services by priority
    $currentPriority = 1
    $maxPriority = ($services | Measure-Object -Property Priority -Maximum).Maximum
    
    while ($currentPriority -le $maxPriority) {
        $currentServices = $services | Where-Object { $_.Priority -eq $currentPriority }
        
        Write-Host ""
        Write-Host "📋 Starting Priority $currentPriority Services..." -ForegroundColor Cyan
        Write-Host "----------------------------------------" -ForegroundColor Cyan
        
        # Start all services in current priority
        foreach ($service in $currentServices) {
            $serviceProcess = Start-Service $service
            if ($serviceProcess) {
                $processes += $serviceProcess
            }
        }
        
        # Wait for current priority services to be ready before starting next priority
        if ($currentPriority -eq 1) {
            # Wait longer for Service Registry
            Write-Host "⏳ Waiting for Service Registry to fully initialize..." -ForegroundColor Yellow
            Start-Sleep -Seconds 20
            
            # Verify Service Registry is ready
            $registryReady = $false
            for ($i = 0; $i -lt 10; $i++) {
                try {
                    $response = Invoke-WebRequest -Uri "http://localhost:8761" -UseBasicParsing -TimeoutSec 5
                    Write-Host "✅ Service Registry is ready!" -ForegroundColor Green
                    $registryReady = $true
                    break
                } catch {
                    Write-Host "⏳ Service Registry not ready yet, waiting..." -ForegroundColor Yellow
                    Start-Sleep -Seconds 5
                }
            }
            
            if (-not $registryReady) {
                Write-Host "❌ Service Registry failed to start. Continuing anyway..." -ForegroundColor Red
            }
        } else {
            # Wait for other services
            foreach ($service in $currentServices) {
                Start-Sleep -Seconds 5
            }
        }
        
        $currentPriority++
    }
    
    Write-Host ""
    Write-Host "🎉 All services startup initiated!" -ForegroundColor Green
    Write-Host "=================================" -ForegroundColor Green
    
    # Final service verification
    Write-Host ""
    Write-Host "🔍 Verifying Service Status..." -ForegroundColor Cyan
    Write-Host "------------------------------" -ForegroundColor Cyan
    
    Start-Sleep -Seconds 10  # Give services time to fully initialize
    
    foreach ($service in $services) {
        try {
            $response = Invoke-WebRequest -Uri "http://localhost:$($service.Port)" -UseBasicParsing -TimeoutSec 5
            Write-Host "✅ $($service.Name): RUNNING (Port $($service.Port))" -ForegroundColor Green
        } catch {
            Write-Host "⚠️  $($service.Name): NOT READY YET (Port $($service.Port))" -ForegroundColor Yellow
        }
    }
    
    Write-Host ""
    Write-Host "🌟 FOODIEEXPRESS PLATFORM STARTED!" -ForegroundColor Green
    Write-Host "===================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "📱 Access Points:" -ForegroundColor Cyan
    Write-Host "🏠 Main Dashboard: http://localhost:8081" -ForegroundColor White
    Write-Host "🍽️  Order Management: http://localhost:8084/orders" -ForegroundColor White
    Write-Host "🔧 Service Registry: http://localhost:8761" -ForegroundColor White
    Write-Host ""
    Write-Host "👤 USER WORKFLOW:" -ForegroundColor Yellow
    Write-Host "1. Visit: http://localhost:8081" -ForegroundColor White
    Write-Host "2. Login/Register" -ForegroundColor White
    Write-Host "3. Click 'Orders' tab → Opens Order Management" -ForegroundColor White
    Write-Host "4. Enjoy the integrated microservices platform!" -ForegroundColor White
    Write-Host ""
    
    # Keep script running to show process status
    Write-Host "💡 Press Ctrl+C to stop all services" -ForegroundColor Yellow
    Write-Host ""
    
} catch {
    Write-Host "❌ Error occurred: $($_.Exception.Message)" -ForegroundColor Red
}

# Keep processes running
Write-Host "🔄 Services are running in the background..." -ForegroundColor Green
Write-Host "   To stop all services, close this window or press Ctrl+C" -ForegroundColor Gray

# Optional: Keep the script running and monitor processes
try {
    while ($true) {
        Start-Sleep -Seconds 30
        $runningCount = 0
        foreach ($proc in $processes) {
            try {
                if ($proc.Process -and -not $proc.Process.HasExited) {
                    $runningCount++
                }
            } catch {
                # Process might have been cleaned up
            }
        }
        Write-Host "💚 $runningCount services running..." -ForegroundColor Green
    }
} catch {
    Write-Host "Shutting down services..." -ForegroundColor Yellow
}