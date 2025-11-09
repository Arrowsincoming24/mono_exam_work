# Check MySQL Database Connection

Write-Host "=== CHECKING MYSQL DATABASE ===" -ForegroundColor Cyan

# Check if MySQL is running
Write-Host "`n1. Checking MySQL service..." -ForegroundColor Yellow
$mysqlService = Get-Service -Name "MySQL*" -ErrorAction SilentlyContinue
if ($mysqlService) {
    Write-Host "   MySQL Service: $($mysqlService.Status)" -ForegroundColor Green
} else {
    Write-Host "   MySQL service not found" -ForegroundColor Red
}

# Check database connection via application
Write-Host "`n2. Checking database via application..." -ForegroundColor Yellow
$baseUrl = "http://localhost:8080/fd-simulator/api"

try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post `
        -Body '{"username":"admin","password":"admin123"}' -ContentType 'application/json'
    $token = $loginResponse.token
    Write-Host "   Application connected successfully" -ForegroundColor Green
    
    # Get products to verify DB
    $products = Invoke-RestMethod -Uri "$baseUrl/admin/products" -Method Get `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "   Products in database: $($products.Count)" -ForegroundColor Green
    
    # Get users
    $users = Invoke-RestMethod -Uri "$baseUrl/admin/users" -Method Get `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "   Users in database: $($users.Count)" -ForegroundColor Green
    
    # Get FDs
    $fds = Invoke-RestMethod -Uri "$baseUrl/admin/fixed-deposits" -Method Get `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "   Fixed Deposits in database: $($fds.Count)" -ForegroundColor Green
    
    Write-Host "`n   DATABASE IS WORKING!" -ForegroundColor Green
    
} catch {
    Write-Host "   Application not running or connection failed" -ForegroundColor Red
    Write-Host "   Error: $($_.Exception.Message)" -ForegroundColor Gray
}

Write-Host "`n=== CHECKING UPDATE/DELETE ENDPOINTS ===" -ForegroundColor Cyan

# Test update endpoint
Write-Host "`n3. Testing product update endpoint..." -ForegroundColor Yellow
if ($products -and $products.Count -gt 0) {
    $testProductId = $products[0].id
    Write-Host "   Using product ID: $testProductId" -ForegroundColor Gray
    
    $updateJson = '{"productName":"Test Update","description":"Testing update","minAmount":10000,"maxAmount":1000000,"minTenureMonths":6,"maxTenureMonths":60,"interestRate":7.5,"isActive":true}'
    
    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/admin/product-update/$testProductId" -Method Put `
            -Body $updateJson -ContentType 'application/json' `
            -Headers @{ "Authorization" = "Bearer $token" }
        Write-Host "   UPDATE WORKS!" -ForegroundColor Green
    } catch {
        Write-Host "   UPDATE FAILED: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host ""
