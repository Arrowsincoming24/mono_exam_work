# Comprehensive Endpoint Testing Script
# Tests ALL endpoints and features

$baseUrl = "http://localhost:8080/fd-simulator/api"
$passed = 0
$failed = 0
$token = ""

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "  COMPREHENSIVE ENDPOINT TEST SUITE" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan

# Test 1: Admin Login
Write-Host "`n[1] Admin Login..." -ForegroundColor Yellow
try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post `
        -Body '{"username":"admin","password":"admin123"}' -ContentType 'application/json'
    $token = $loginResponse.token
    Write-Host "    ✅ SUCCESS - Token: $($token.Substring(0,20))..." -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    ❌ FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
    exit
}

# Test 2: Dashboard Stats
Write-Host "`n[2] Dashboard Stats..." -ForegroundColor Yellow
try {
    $stats = Invoke-RestMethod -Uri "$baseUrl/admin/dashboard/stats" -Method Get `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    ✅ SUCCESS - Users: $($stats.totalUsers), FDs: $($stats.totalFixedDeposits)" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    ❌ FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 3: List All Products
Write-Host "`n[3] List All Products..." -ForegroundColor Yellow
try {
    $products = Invoke-RestMethod -Uri "$baseUrl/admin/products" -Method Get `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    ✅ SUCCESS - Found $($products.Count) products" -ForegroundColor Green
    $productId = $products[0].id
    $passed++
} catch {
    Write-Host "    ❌ FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 4: Create Product
Write-Host "`n[4] Create Product..." -ForegroundColor Yellow
$productJson = @"
{
    "productCode": "TEST_$(Get-Random -Maximum 9999)",
    "productName": "Test Product",
    "description": "Automated test product",
    "currency": "INR",
    "minAmount": 10000,
    "maxAmount": 1000000,
    "minTenureMonths": 6,
    "maxTenureMonths": 60,
    "interestRate": 7.5,
    "isActive": true,
    "status": "ACTIVE"
}
"@
try {
    $newProduct = Invoke-RestMethod -Uri "$baseUrl/admin/product-create" -Method Post `
        -Body $productJson -ContentType 'application/json' `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    ✅ SUCCESS - Product ID: $($newProduct.id)" -ForegroundColor Green
    $testProductId = $newProduct.id
    $passed++
} catch {
    Write-Host "    ❌ FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 5: Update Product
Write-Host "`n[5] Update Product..." -ForegroundColor Yellow
$updateJson = @"
{
    "productName": "Updated Test Product",
    "description": "Updated description",
    "minAmount": 15000,
    "maxAmount": 2000000,
    "minTenureMonths": 12,
    "maxTenureMonths": 72,
    "interestRate": 8.0,
    "isActive": true
}
"@
try {
    $updated = Invoke-RestMethod -Uri "$baseUrl/admin/product-update/$testProductId" -Method Put `
        -Body $updateJson -ContentType 'application/json' `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    ✅ SUCCESS - Product updated" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    ❌ FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 6: List All Users
Write-Host "`n[6] List All Users..." -ForegroundColor Yellow
try {
    $users = Invoke-RestMethod -Uri "$baseUrl/admin/users" -Method Get `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    ✅ SUCCESS - Found $($users.Count) users" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    ❌ FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 7: User Registration
Write-Host "`n[7] User Registration..." -ForegroundColor Yellow
$regJson = @"
{
    "username": "testuser$(Get-Random -Maximum 9999)",
    "email": "test$(Get-Random -Maximum 9999)@example.com",
    "phoneNumber": "+91999$(Get-Random -Minimum 1000000 -Maximum 9999999)",
    "password": "Test@123",
    "preferredCurrency": "INR",
    "preferredLanguage": "EN"
}
"@
try {
    $regResponse = Invoke-RestMethod -Uri "$baseUrl/auth/register" -Method Post `
        -Body $regJson -ContentType 'application/json'
    Write-Host "    ✅ SUCCESS - User ID: $($regResponse.userId)" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    ❌ FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 8: FD Calculator
Write-Host "`n[8] FD Calculator..." -ForegroundColor Yellow
$calcJson = @"
{
    "principalAmount": 100000,
    "interestRate": 7.5,
    "tenureInMonths": 12,
    "compoundingFrequency": "QUARTERLY"
}
"@
try {
    $calcResult = Invoke-RestMethod -Uri "$baseUrl/customer/calculate" -Method Post `
        -Body $calcJson -ContentType 'application/json' `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    ✅ SUCCESS - Maturity: ₹$($calcResult.maturityAmount)" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    ❌ FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 9: Time Travel Status
Write-Host "`n[9] Time Travel Status..." -ForegroundColor Yellow
try {
    $ttStatus = Invoke-RestMethod -Uri "$baseUrl/admin/time-travel/status" -Method Get `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    ✅ SUCCESS - Enabled: $($ttStatus.enabled)" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    ❌ FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 10: Time Travel Enable
Write-Host "`n[10] Time Travel Enable..." -ForegroundColor Yellow
$futureDate = (Get-Date).AddDays(30).ToString("yyyy-MM-dd")
try {
    $ttEnable = Invoke-RestMethod -Uri "$baseUrl/admin/time-travel/enable?date=$futureDate" -Method Post `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    ✅ SUCCESS - Time travel enabled to $futureDate" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    ❌ FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 11: Time Travel Fast Forward
Write-Host "`n[11] Time Travel Fast Forward..." -ForegroundColor Yellow
try {
    $ttFF = Invoke-RestMethod -Uri "$baseUrl/admin/time-travel/fast-forward?days=10" -Method Post `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    ✅ SUCCESS - Fast forwarded 10 days" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    ❌ FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 12: Time Travel Disable
Write-Host "`n[12] Time Travel Disable..." -ForegroundColor Yellow
try {
    $ttDisable = Invoke-RestMethod -Uri "$baseUrl/admin/time-travel/disable" -Method Post `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    ✅ SUCCESS - Time travel disabled" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    ❌ FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 13: Batch Processing - Summary
Write-Host "`n[13] Batch Processing - Summary..." -ForegroundColor Yellow
try {
    $batchSummary = Invoke-RestMethod -Uri "$baseUrl/admin/batch/summary-report" -Method Get `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    ✅ SUCCESS - Total FDs: $($batchSummary.totalFixedDeposits)" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    ❌ FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 14: Batch Processing - Nearing Maturity
Write-Host "`n[14] Batch Processing - Nearing Maturity..." -ForegroundColor Yellow
try {
    $nearingMaturity = Invoke-RestMethod -Uri "$baseUrl/admin/batch/nearing-maturity?days=30" -Method Get `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    ✅ SUCCESS - Found $($nearingMaturity.Count) FDs nearing maturity" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    ❌ FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 15: Batch Processing - Process Matured
Write-Host "`n[15] Batch Processing - Process Matured..." -ForegroundColor Yellow
try {
    $processMatured = Invoke-RestMethod -Uri "$baseUrl/admin/batch/process-matured" -Method Post `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    ✅ SUCCESS - Processed matured FDs" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    ❌ FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 16: List Fixed Deposits
Write-Host "`n[16] List Fixed Deposits..." -ForegroundColor Yellow
try {
    $fds = Invoke-RestMethod -Uri "$baseUrl/admin/fixed-deposits" -Method Get `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    ✅ SUCCESS - Found $($fds.Count) fixed deposits" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    ❌ FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 17: Delete Test Product
Write-Host "`n[17] Delete Test Product..." -ForegroundColor Yellow
try {
    Invoke-RestMethod -Uri "$baseUrl/admin/product-delete/$testProductId" -Method Delete `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    ✅ SUCCESS - Product deleted" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    ❌ FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Summary
Write-Host "`n=====================================" -ForegroundColor Cyan
Write-Host "         TEST SUMMARY" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "Total Tests:    17" -ForegroundColor White
Write-Host "Passed:         $passed" -ForegroundColor Green
Write-Host "Failed:         $failed" -ForegroundColor Red
Write-Host "Success Rate:   $([math]::Round(($passed/17)*100, 2))%" -ForegroundColor $(if ($failed -eq 0) { "Green" } else { "Yellow" })

if ($failed -eq 0) {
    Write-Host "`n✅ ALL TESTS PASSED!" -ForegroundColor Green
} else {
    Write-Host "`n⚠️  SOME TESTS FAILED - CHECK ABOVE" -ForegroundColor Yellow
}
