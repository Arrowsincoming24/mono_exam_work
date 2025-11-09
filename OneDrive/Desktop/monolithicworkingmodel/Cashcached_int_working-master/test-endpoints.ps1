# Comprehensive Endpoint Testing Script
# Tests all major endpoints in the FD Simulator application

$baseUrl = "http://localhost:8080/fd-simulator"
$results = @()

Write-Host "=== FD Simulator Endpoint Testing ===" -ForegroundColor Cyan
Write-Host ""

# Function to test endpoint
function Test-Endpoint {
    param(
        [string]$Method,
        [string]$Url,
        [string]$Description,
        [string]$Body = $null,
        [hashtable]$Headers = @{"Content-Type" = "application/json"}
    )
    
    Write-Host "Testing: $Description" -ForegroundColor Yellow
    Write-Host "  $Method $Url"
    
    try {
        $params = @{
            Uri = $Url
            Method = $Method
            Headers = $Headers
            TimeoutSec = 10
        }
        
        if ($Body) {
            $params.Body = $Body
        }
        
        $response = Invoke-WebRequest @params -UseBasicParsing -ErrorAction Stop
        
        $result = [PSCustomObject]@{
            Endpoint = $Url
            Description = $Description
            Method = $Method
            Status = $response.StatusCode
            Result = "✅ PASS"
        }
        
        Write-Host "  Status: $($response.StatusCode) - SUCCESS" -ForegroundColor Green
        
    } catch {
        $statusCode = if ($_.Exception.Response) { $_.Exception.Response.StatusCode.value__ } else { "N/A" }
        $result = [PSCustomObject]@{
            Endpoint = $Url
            Description = $Description
            Method = $Method
            Status = $statusCode
            Result = "❌ FAIL"
            Error = $_.Exception.Message
        }
        
        Write-Host "  Status: $statusCode - FAILED" -ForegroundColor Red
        Write-Host "  Error: $($_.Exception.Message)" -ForegroundColor Red
    }
    
    Write-Host ""
    return $result
}

# Test Public Endpoints (No Auth Required)
Write-Host "`n=== PUBLIC ENDPOINTS ===" -ForegroundColor Magenta

$results += Test-Endpoint -Method "GET" -Url "$baseUrl/api/public/products/active" -Description "Get Active Products (Public)"
$results += Test-Endpoint -Method "GET" -Url "$baseUrl/api/public/health" -Description "Health Check"

# Test Web Pages (No Auth Required)
Write-Host "`n=== WEB PAGES ===" -ForegroundColor Magenta

$results += Test-Endpoint -Method "GET" -Url "$baseUrl/login" -Description "Login Page"
$results += Test-Endpoint -Method "GET" -Url "$baseUrl/register" -Description "Register Page"
$results += Test-Endpoint -Method "GET" -Url "$baseUrl/cashcached" -Description "Home Page"
$results += Test-Endpoint -Method "GET" -Url "$baseUrl/fd-calculator" -Description "FD Calculator Page"

# Test Admin Web Pages (Will redirect if not authenticated)
Write-Host "`n=== ADMIN WEB PAGES ===" -ForegroundColor Magenta

$results += Test-Endpoint -Method "GET" -Url "$baseUrl/admin/dashboard" -Description "Admin Dashboard Page"
$results += Test-Endpoint -Method "GET" -Url "$baseUrl/admin/products" -Description "Admin Products Page"
$results += Test-Endpoint -Method "GET" -Url "$baseUrl/admin/users" -Description "Admin Users Page"
$results += Test-Endpoint -Method "GET" -Url "$baseUrl/admin/analytics" -Description "Admin Analytics Page"
$results += Test-Endpoint -Method "GET" -Url "$baseUrl/admin/reports" -Description "Admin Reports Page"
$results += Test-Endpoint -Method "GET" -Url "$baseUrl/admin/time-travel" -Description "Admin Time Travel Page"
$results += Test-Endpoint -Method "GET" -Url "$baseUrl/admin/batch-processing" -Description "Admin Batch Processing Page"
$results += Test-Endpoint -Method "GET" -Url "$baseUrl/admin/fixed-deposits" -Description "Admin Fixed Deposits Page"

# Test Customer Web Pages
Write-Host "`n=== CUSTOMER WEB PAGES ===" -ForegroundColor Magenta

$results += Test-Endpoint -Method "GET" -Url "$baseUrl/customer/dashboard" -Description "Customer Dashboard Page"

# Test API Endpoints (Will return 401/403 without auth)
Write-Host "`n=== API ENDPOINTS (Expected to fail without auth) ===" -ForegroundColor Magenta

$results += Test-Endpoint -Method "GET" -Url "$baseUrl/api/admin/dashboard/stats" -Description "Admin Dashboard Stats API"
$results += Test-Endpoint -Method "GET" -Url "$baseUrl/api/admin/products" -Description "Admin Products API"
$results += Test-Endpoint -Method "GET" -Url "$baseUrl/api/admin/users" -Description "Admin Users API"
$results += Test-Endpoint -Method "GET" -Url "$baseUrl/api/admin/fixed-deposits" -Description "Admin Fixed Deposits API"
$results += Test-Endpoint -Method "GET" -Url "$baseUrl/api/customer/dashboard/stats" -Description "Customer Dashboard Stats API"
$results += Test-Endpoint -Method "GET" -Url "$baseUrl/api/customer/fixed-deposits" -Description "Customer Fixed Deposits API"

# Test Authentication Endpoints
Write-Host "`n=== AUTHENTICATION ENDPOINTS ===" -ForegroundColor Magenta

$loginBody = @{
    username = "admin"
    password = "admin123"
} | ConvertTo-Json

$results += Test-Endpoint -Method "POST" -Url "$baseUrl/api/auth/login" -Description "Login API" -Body $loginBody

$registerBody = @{
    username = "testuser_$(Get-Random)"
    email = "test_$(Get-Random)@example.com"
    password = "Test123!@#"
    fullName = "Test User"
    phoneNumber = "1234567890"
} | ConvertTo-Json

$results += Test-Endpoint -Method "POST" -Url "$baseUrl/api/auth/register" -Description "Register API" -Body $registerBody

# Summary
Write-Host "`n=== TEST SUMMARY ===" -ForegroundColor Cyan
Write-Host "Total Tests: $($results.Count)"
Write-Host "Passed: $(($results | Where-Object { $_.Result -eq '✅ PASS' }).Count)" -ForegroundColor Green
Write-Host "Failed: $(($results | Where-Object { $_.Result -eq '❌ FAIL' }).Count)" -ForegroundColor Red

Write-Host "`n=== DETAILED RESULTS ===" -ForegroundColor Cyan
$results | Format-Table -AutoSize

# Export results to CSV
$csvPath = "test-results-$(Get-Date -Format 'yyyyMMdd-HHmmss').csv"
$results | Export-Csv -Path $csvPath -NoTypeInformation
Write-Host "`nResults exported to: $csvPath" -ForegroundColor Green

# Check for critical failures
$criticalEndpoints = @(
    "$baseUrl/api/public/products/active",
    "$baseUrl/login",
    "$baseUrl/admin/dashboard",
    "$baseUrl/customer/dashboard"
)

$criticalFailures = $results | Where-Object { 
    $criticalEndpoints -contains $_.Endpoint -and $_.Result -eq '❌ FAIL' 
}

if ($criticalFailures.Count -gt 0) {
    Write-Host "`n⚠️  CRITICAL FAILURES DETECTED:" -ForegroundColor Red
    $criticalFailures | Format-Table -AutoSize
} else {
    Write-Host "`n✅ All critical endpoints are working!" -ForegroundColor Green
}
