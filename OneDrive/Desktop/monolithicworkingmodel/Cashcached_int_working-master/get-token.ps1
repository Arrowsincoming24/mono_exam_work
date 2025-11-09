# Fetch Admin JWT Token for Swagger

Write-Host "`n=== FETCHING JWT TOKEN ===" -ForegroundColor Cyan

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/fd-simulator/api/auth/login" `
        -Method Post `
        -Body '{"username":"admin","password":"admin123"}' `
        -ContentType 'application/json'
    
    Write-Host "`n=== YOUR JWT TOKEN FOR SWAGGER ===" -ForegroundColor Green
    Write-Host $response.token -ForegroundColor White
    
    Write-Host "`n=== COPY THIS FOR SWAGGER AUTHORIZE ===" -ForegroundColor Cyan
    Write-Host "Bearer $($response.token)" -ForegroundColor Yellow
    
    Write-Host "`n=== HOW TO USE ===" -ForegroundColor Cyan
    Write-Host "1. Go to: http://localhost:8080/fd-simulator/swagger-ui/index.html" -ForegroundColor White
    Write-Host "2. Click the 'Authorize' button (top right)" -ForegroundColor White
    Write-Host "3. Paste the token above (with 'Bearer ' prefix)" -ForegroundColor White
    Write-Host "4. Click 'Authorize' then 'Close'" -ForegroundColor White
    Write-Host "5. Now you can test any endpoint!" -ForegroundColor White
    
} catch {
    Write-Host "`nERROR: Failed to fetch token" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
}
