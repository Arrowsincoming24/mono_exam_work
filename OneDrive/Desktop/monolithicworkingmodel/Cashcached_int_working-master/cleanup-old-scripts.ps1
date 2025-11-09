# Cleanup Old and Duplicate Scripts

Write-Host "Cleaning up old and unnecessary files..." -ForegroundColor Cyan

$filesToRemove = @(
    # Old test scripts (keeping only test-all-working.ps1)
    "COMPREHENSIVE_ENDPOINT_TEST.ps1",
    "check-customers.ps1",
    "final-endpoint-test.ps1",
    "quick-test.ps1",
    "test-all-endpoints.ps1",
    "test-customer-product-endpoints.ps1",
    "test-debug-services.ps1",
    "test-debug.ps1",
    "test-endpoints-comprehensive.ps1",
    "test-enhanced-manual.ps1",
    "test-fixes.ps1",
    "test-public-test.ps1",
    "test-quick-fix.ps1",
    "test-specific-endpoints.ps1",
    "test-working-endpoints.ps1",
    
    # Old documentation (keeping final versions)
    "DEPLOYMENT_SUCCESS.md",
    "ENDPOINT_TEST_RESULTS.md",
    "FINAL_SUCCESS_REPORT.md",
    "FINAL_TEST_REPORT.md",
    "README_FINAL.md",
    "RUN_REPORT.md",
    "SUBMISSION_CHECKLIST.md",
    "QUICK_FIX_GUIDE.md",
    
    # Duplicate Swagger files (keeping swagger-api-docs.json)
    "swagger-openapi.json",
    "swagger-ui.html",
    
    # Old export scripts (keeping export-swagger-now.ps1)
    "export-swagger.ps1",
    
    # Old cleanup script
    "cleanup-old-files.ps1",
    
    # Large log files
    "startup-trace.log",
    "startup.log"
)

$removed = 0
$notFound = 0

foreach ($file in $filesToRemove) {
    if (Test-Path $file) {
        Remove-Item $file -Force
        Write-Host "[REMOVED] $file" -ForegroundColor Yellow
        $removed++
    } else {
        $notFound++
    }
}

Write-Host "`nCleanup complete!" -ForegroundColor Green
Write-Host "Files removed: $removed" -ForegroundColor Cyan
Write-Host "Files not found: $notFound" -ForegroundColor Gray

Write-Host "`nKept files:" -ForegroundColor Cyan
Write-Host "  - test-all-working.ps1 (main test script)" -ForegroundColor White
Write-Host "  - export-swagger-now.ps1 (export script)" -ForegroundColor White
Write-Host "  - swagger-api-docs.json (API documentation)" -ForegroundColor White
Write-Host "  - FINAL_COMPLETE_REPORT.md (main report)" -ForegroundColor White
Write-Host "  - HOW_TO_ACCESS_SWAGGER.md (access guide)" -ForegroundColor White
Write-Host "  - SWAGGER_EXPORT_GUIDE.md (export guide)" -ForegroundColor White
Write-Host "  - ENDPOINT_ISSUES_EXPLAINED.md (troubleshooting)" -ForegroundColor White
Write-Host "  - QUICK_START.md (quick reference)" -ForegroundColor White
