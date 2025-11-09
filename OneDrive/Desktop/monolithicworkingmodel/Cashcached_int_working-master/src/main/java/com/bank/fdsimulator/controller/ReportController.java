package com.bank.fdsimulator.controller;

import com.bank.fdsimulator.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
@Tag(name = "Reports", description = "Report generation APIs with Redis caching")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/products")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    @Operation(summary = "Generate product list report", description = "Get list of products based on status and currency filters. Cached for 30 minutes.")
    public ResponseEntity<List<Map<String, Object>>> getProductListReport(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String currency) {
        return ResponseEntity.ok(reportService.generateProductListReport(status, currency));
    }

    @GetMapping("/products/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    @Operation(summary = "Generate active products report", description = "Get all active products with FD counts. Cached for 1 hour.")
    public ResponseEntity<List<Map<String, Object>>> getActiveProductsReport() {
        return ResponseEntity.ok(reportService.generateActiveProductsReport());
    }

    @GetMapping("/products/{productId}/interest-rates")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    @Operation(summary = "Generate interest rate report for a product", description = "Get detailed interest rate matrix for a product. Cached for 2 hours.")
    public ResponseEntity<Map<String, Object>> getInterestRateReport(@PathVariable Long productId) {
        return ResponseEntity.ok(reportService.generateInterestRateReport(productId));
    }

    @GetMapping("/accounts/new")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Generate new accounts report", description = "Get list of new FD accounts created within date range. Cached for 15 minutes.")
    public ResponseEntity<List<Map<String, Object>>> getNewAccountsReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate) {
        return ResponseEntity.ok(reportService.generateNewAccountsReport(fromDate, toDate));
    }

    @GetMapping("/accounts/maturing")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Generate maturing accounts report", description = "Get list of FD accounts maturing in next N days. Cached for 15 minutes.")
    public ResponseEntity<List<Map<String, Object>>> getMaturingAccountsReport(
            @RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(reportService.generateMaturingAccountsReport(days));
    }

    @GetMapping("/customers/{customerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Generate customer report", description = "Get comprehensive customer report with all FD details. Cached for 30 minutes.")
    public ResponseEntity<Map<String, Object>> getCustomerReport(@PathVariable Long customerId) {
        return ResponseEntity.ok(reportService.generateCustomerReport(customerId));
    }

    @GetMapping("/dashboard/stats")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Generate dashboard statistics", description = "Get overall system statistics. Cached for 30 minutes.")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        return ResponseEntity.ok(reportService.generateDashboardStats());
    }
}
