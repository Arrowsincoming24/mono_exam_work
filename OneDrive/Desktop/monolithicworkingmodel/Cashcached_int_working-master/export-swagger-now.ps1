# Export Swagger Documentation

Write-Host "Exporting Swagger/OpenAPI documentation..." -ForegroundColor Cyan

try {
    Invoke-WebRequest -Uri 'http://localhost:8080/fd-simulator/v3/api-docs' -OutFile 'swagger-api-docs.json'
    Write-Host "[SUCCESS] Swagger exported to: swagger-api-docs.json" -ForegroundColor Green
    
    $file = Get-Item 'swagger-api-docs.json'
    $sizeKB = [math]::Round($file.Length / 1KB, 2)
    Write-Host "File size: $sizeKB KB" -ForegroundColor Gray
    
    Write-Host "`nYou can now share this file with others!" -ForegroundColor Cyan
    Write-Host "They can import it into:" -ForegroundColor White
    Write-Host "  - Postman (File -> Import)" -ForegroundColor White
    Write-Host "  - Swagger Editor (https://editor.swagger.io)" -ForegroundColor White
    Write-Host "  - Insomnia" -ForegroundColor White
    
} catch {
    Write-Host "[FAILED] Could not export Swagger" -ForegroundColor Red
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Gray
}
