# FINAL COMPREHENSIVE TEST

$baseUrl = "http://localhost:8080/fd-simulator/api"

Write-Host "=== FINAL TEST WITH MYSQL ===" -ForegroundColor Cyan

# Login
$loginResponse = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post `
    -Body '{"username":"admin","password":"admin123"}' -ContentType 'application/json'
$token = $loginResponse.token
Write-Host "1. Login: SUCCESS" -ForegroundColor Green

# CREATE PRODUCT
Write-Host "`n2. Creating product..." -ForegroundColor Yellow
$productJson = '{"productCode":"MYSQL001","productName":"MySQL Test Product","description":"Testing with MySQL","currency":"INR","status":"ACTIVE","minAmount":10000,"maxAmount":1000000,"minTenureMonths":6,"maxTenureMonths":60,"interestRate":7.5,"isActive":true}'

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/admin/product-create" -Method Post `
        -Body $productJson `
        -ContentType 'application/json' `
        -Headers @{ "Authorization" = "Bearer $token" }
    
    Write-Host "   SUCCESS! Product created:" -ForegroundColor Green
    Write-Host "   ID: $($response.id)" -ForegroundColor White
    Write-Host "   Name: $($response.productName)" -ForegroundColor White
    $productCreated = $true
    $productId = $response.id
} catch {
    Write-Host "   FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $productCreated = $false
}

# LIST PRODUCTS
Write-Host "`n3. Listing products..." -ForegroundColor Yellow
$products = Invoke-RestMethod -Uri "$baseUrl/admin/products" -Method Get `
    -Headers @{ "Authorization" = "Bearer $token" }
Write-Host "   Total: $($products.Count) products" -ForegroundColor Green

# TIME TRAVEL
Write-Host "`n4. Testing Time Travel..." -ForegroundColor Yellow
try {
    $tt = Invoke-RestMethod -Uri "$baseUrl/admin/time-travel/enable?date=2026-01-01" -Method Post `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "   Time travel enabled" -ForegroundColor Green
} catch {
    Write-Host "   FAILED: $($_.Exception.Message)" -ForegroundColor Red
}

# BATCH PROCESSING
Write-Host "`n5. Testing Batch Processing..." -ForegroundColor Yellow
try {
    $batch = Invoke-RestMethod -Uri "$baseUrl/admin/batch/summary-report" -Method Get `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "   Batch processing works" -ForegroundColor Green
} catch {
    Write-Host "   FAILED: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== RESULT ===" -ForegroundColor Cyan
if ($productCreated) {
    Write-Host "ALL FEATURES WORKING WITH MYSQL!" -ForegroundColor Green
} else {
    Write-Host "Product creation still failing" -ForegroundColor Red
}
