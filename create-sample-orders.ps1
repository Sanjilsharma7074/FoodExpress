# Simple script to create sample orders for testing
Write-Host "🍽️  Creating Sample Orders for Testing..." -ForegroundColor Green

# Wait for service to start
Start-Sleep -Seconds 30

# Create sample orders
$orders = @(
    @{ userId = 1; restaurantId = 101; deliveryAddress = "123 Main St, Downtown"; notes = "Extra spicy!"; totalAmount = 24.99 },
    @{ userId = 2; restaurantId = 102; deliveryAddress = "456 Oak Ave, Uptown"; notes = "No onions"; totalAmount = 18.50 },
    @{ userId = 1; restaurantId = 103; deliveryAddress = "789 Pine Rd, Suburbs"; notes = "Leave at door"; totalAmount = 32.75 }
)

foreach ($order in $orders) {
    try {
        $json = $order | ConvertTo-Json
        $response = Invoke-RestMethod -Uri 'http://localhost:8084/api/orders' -Method POST -Body $json -ContentType 'application/json'
        Write-Host "✅ Order created: User $($order.userId) - $$$($order.totalAmount)" -ForegroundColor Green
    } catch {
        Write-Host "⚠️  Could not create order: $($_.Exception.Message)" -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "🎯 TESTING INSTRUCTIONS:" -ForegroundColor Cyan
Write-Host "1. Dashboard: http://localhost:8081" -ForegroundColor White
Write-Host "2. Click 'Orders' tab to see order management" -ForegroundColor White
Write-Host "3. Orders page: http://localhost:8084/orders" -ForegroundColor White
Write-Host ""