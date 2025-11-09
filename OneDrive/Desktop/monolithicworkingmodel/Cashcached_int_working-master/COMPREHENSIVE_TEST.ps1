# COMPREHENSIVE TEST - All Features

$baseUrl = "http://localhost:8080/fd-simulator/api"

Write-Host "=== COMPREHENSIVE FEATURE TEST ===" -ForegroundColor Cyan
Write-Host ""

$passed = 0
$failed = 0

# Test 1: Admin Login
Write-Host "[1] Admin Login..." -ForegroundColor Yellow
try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post `
        -Body '{"username":"admin","password":"admin123"}' -ContentType 'application/json'
    $token = $loginResponse.token
    Write-Host "    SUCCESS - Token received" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
    exit 1
}

# Test 2: User Registration
Write-Host "`n[2] User Registration..." -ForegroundColor Yellow
$randomNum = Get-Random -Maximum 999999
$uniquePhone = "+1$(Get-Random -Minimum 2000000000 -Maximum 2999999999)"
$registerJson = @"
{
    "username": "testuser$randomNum",
    "email": "testuser$randomNum@test.com",
    "password": "Test@123",
    "phoneNumber": "$uniquePhone",
    "preferredCurrency": "USD",
    "preferredLanguage": "en"
}
"@

try {
    $regResponse = Invoke-RestMethod -Uri "$baseUrl/auth/register" -Method Post `
        -Body $registerJson -ContentType 'application/json'
    Write-Host "    SUCCESS - User ID: $($regResponse.userId)" -ForegroundColor Green
    $newUsername = "testuser$randomNum"
    $passed++
} catch {
    Write-Host "    FAILED: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.ErrorDetails.Message) {
        Write-Host "    Details: $($_.ErrorDetails.Message)" -ForegroundColor Gray
    }
    $failed++
}

# Test 3: Product Creation
Write-Host "`n[3] Product Creation..." -ForegroundColor Yellow
$productJson = @"
{
    "productCode": "TEST$(Get-Random -Maximum 9999)",
    "productName": "Test Product $(Get-Date -Format 'HHmmss')",
    "description": "Automated test product",
    "currency": "INR",
    "status": "ACTIVE",
    "minAmount": 10000,
    "maxAmount": 1000000,
    "minTenureMonths": 6,
    "maxTenureMonths": 60,
    "interestRate": 7.5,
    "isActive": true
}
"@

try {
    $prodResponse = Invoke-RestMethod -Uri "$baseUrl/admin/product-create" -Method Post `
        -Body $productJson -ContentType 'application/json' `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    SUCCESS - Product ID: $($prodResponse.id)" -ForegroundColor Green
    $productId = $prodResponse.id
    $passed++
} catch {
    Write-Host "    FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 4: List Products
Write-Host "`n[4] List Products..." -ForegroundColor Yellow
try {
    $products = Invoke-RestMethod -Uri "$baseUrl/admin/products" -Method Get `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    SUCCESS - Found $($products.Count) products" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 5: Update Product
Write-Host "`n[5] Update Product..." -ForegroundColor Yellow
if ($productId) {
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
        $updateResponse = Invoke-RestMethod -Uri "$baseUrl/admin/product-update/$productId" -Method Put `
            -Body $updateJson -ContentType 'application/json' `
            -Headers @{ "Authorization" = "Bearer $token" }
        Write-Host "    SUCCESS - Product updated" -ForegroundColor Green
        $passed++
    } catch {
        Write-Host "    FAILED: $($_.Exception.Message)" -ForegroundColor Red
        $failed++
    }
} else {
    Write-Host "    SKIPPED - No product ID available" -ForegroundColor Yellow
}

# Test 6: Time Travel - Status
Write-Host "`n[6] Time Travel Status..." -ForegroundColor Yellow
try {
    $ttStatus = Invoke-RestMethod -Uri "$baseUrl/admin/time-travel/status" -Method Get `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    SUCCESS - Enabled: $($ttStatus.enabled)" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 7: Time Travel - Enable
Write-Host "`n[7] Time Travel Enable..." -ForegroundColor Yellow
try {
    $ttEnable = Invoke-RestMethod -Uri "$baseUrl/admin/time-travel/enable?date=2026-01-01" -Method Post `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    SUCCESS - Time travel enabled" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 8: Time Travel - Fast Forward
Write-Host "`n[8] Time Travel Fast Forward..." -ForegroundColor Yellow
try {
    $ttFF = Invoke-RestMethod -Uri "$baseUrl/admin/time-travel/fast-forward?days=30" -Method Post `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    SUCCESS - Fast forwarded 30 days" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 9: Time Travel - Disable
Write-Host "`n[9] Time Travel Disable..." -ForegroundColor Yellow
try {
    $ttDisable = Invoke-RestMethod -Uri "$baseUrl/admin/time-travel/disable" -Method Post `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    SUCCESS - Time travel disabled" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 10: Batch Processing - Summary Report
Write-Host "`n[10] Batch Processing - Summary Report..." -ForegroundColor Yellow
try {
    $batchSummary = Invoke-RestMethod -Uri "$baseUrl/admin/batch/summary-report" -Method Get `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    SUCCESS - Total FDs: $($batchSummary.totalFds)" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 11: Batch Processing - Nearing Maturity
Write-Host "`n[11] Batch Processing - Nearing Maturity..." -ForegroundColor Yellow
try {
    $batchMaturity = Invoke-RestMethod -Uri "$baseUrl/admin/batch/nearing-maturity?days=30" -Method Get `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    SUCCESS - Found $($batchMaturity.Count) FDs nearing maturity" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 12: Batch Processing - Process Matured
Write-Host "`n[12] Batch Processing - Process Matured..." -ForegroundColor Yellow
try {
    $batchProcess = Invoke-RestMethod -Uri "$baseUrl/admin/batch/process-matured" -Method Post `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    SUCCESS - Processed matured FDs" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 13: View All Users
Write-Host "`n[13] View All Users..." -ForegroundColor Yellow
try {
    $users = Invoke-RestMethod -Uri "$baseUrl/admin/users" -Method Get `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    SUCCESS - Found $($users.Count) users" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 14: Dashboard Stats
Write-Host "`n[14] Dashboard Stats..." -ForegroundColor Yellow
try {
    $stats = Invoke-RestMethod -Uri "$baseUrl/admin/dashboard/stats" -Method Get `
        -Headers @{ "Authorization" = "Bearer $token" }
    Write-Host "    SUCCESS - Total Users: $($stats.totalUsers), Total FDs: $($stats.totalFixedDeposits)" -ForegroundColor Green
    $passed++
} catch {
    Write-Host "    FAILED: $($_.Exception.Message)" -ForegroundColor Red
    $failed++
}

# Test 15: Delete Test Product
Write-Host "`n[15] Delete Test Product..." -ForegroundColor Yellow
if ($productId) {
    try {
        Invoke-RestMethod -Uri "$baseUrl/admin/product-delete/$productId" -Method Delete `
            -Headers @{ "Authorization" = "Bearer $token" }
        Write-Host "    SUCCESS - Product deleted" -ForegroundColor Green
        $passed++
    } catch {
        Write-Host "    FAILED: $($_.Exception.Message)" -ForegroundColor Red
        $failed++
    }
} else {
    Write-Host "    SKIPPED - No product ID available" -ForegroundColor Yellow
}

# Summary
Write-Host ""
Write-Host "=== TEST SUMMARY ===" -ForegroundColor Cyan
Write-Host ""
$total = $passed + $failed
$successRate = if ($total -gt 0) { [math]::Round(($passed / $total) * 100, 2) } else { 0 }

Write-Host "Total Tests:    $total" -ForegroundColor White
Write-Host "Passed:         $passed" -ForegroundColor Green
Write-Host "Failed:         $failed" -ForegroundColor Red
Write-Host "Success Rate:   $successRate%" -ForegroundColor Cyan
Write-Host ""

if ($failed -eq 0) {
    Write-Host "ALL TESTS PASSED!" -ForegroundColor Green
} else {
    Write-Host "SOME TESTS FAILED - CHECK ABOVE" -ForegroundColor Red
}

Write-Host ""
