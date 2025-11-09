package com.bank.fdsimulator.service;

import com.bank.fdsimulator.entity.*;
import com.bank.fdsimulator.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    @Autowired
    private FdProductRepository productRepository;

    @Autowired
    private FixedDepositRepository fdRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RateMatrixRepository rateMatrixRepository;

    /**
     * Generate product list report based on criteria
     * Cached for 30 minutes
     */
    @Cacheable(value = "reports", key = "'productList_' + #status + '_' + #currency")
    public List<Map<String, Object>> generateProductListReport(String status, String currency) {
        List<FdProduct> products = productRepository.findAll();
        
        if (status != null && !status.isEmpty()) {
            products = products.stream()
                    .filter(p -> p.getStatus() != null && p.getStatus().toString().equals(status))
                    .collect(Collectors.toList());
        }

        if (currency != null && !currency.isEmpty()) {
            products = products.stream()
                    .filter(p -> p.getCurrency() != null && p.getCurrency().equals(currency))
                    .collect(Collectors.toList());
        }

        return products.stream().map(product -> {
            Map<String, Object> report = new HashMap<>();
            report.put("productId", product.getId());
            report.put("productCode", product.getProductCode());
            report.put("productName", product.getProductName());
            report.put("description", product.getDescription());
            report.put("status", product.getStatus());
            report.put("currency", product.getCurrency());
            report.put("interestRate", product.getInterestRate());
            report.put("minAmount", product.getMinAmount());
            report.put("maxAmount", product.getMaxAmount());
            report.put("minTenure", product.getMinTenureMonths());
            report.put("maxTenure", product.getMaxTenureMonths());
            report.put("createdAt", product.getCreatedAt());
            report.put("updatedAt", product.getUpdatedAt());
            return report;
        }).collect(Collectors.toList());
    }

    /**
     * Generate active products report
     * Cached for 1 hour
     */
    @Cacheable(value = "activeProducts", key = "'all'")
    public List<Map<String, Object>> generateActiveProductsReport() {
        List<FdProduct> activeProducts = productRepository.findByIsActiveTrue();
        
        return activeProducts.stream().map(product -> {
            Map<String, Object> report = new HashMap<>();
            report.put("productId", product.getId());
            report.put("productCode", product.getProductCode());
            report.put("productName", product.getProductName());
            report.put("currency", product.getCurrency());
            report.put("interestRate", product.getInterestRate());
            report.put("minAmount", product.getMinAmount());
            report.put("maxAmount", product.getMaxAmount());
            report.put("tenureRange", product.getMinTenureMonths() + "-" + product.getMaxTenureMonths() + " months");
            
            // Count active FDs for this product
            long activeFDCount = fdRepository.findByProduct(product).stream()
                    .filter(fd -> fd.getStatus() == FdStatus.ACTIVE)
                    .count();
            report.put("activeFDCount", activeFDCount);
            
            return report;
        }).collect(Collectors.toList());
    }

    /**
     * Generate interest rate report for products
     * Cached for 2 hours
     */
    @Cacheable(value = "reports", key = "'interestRates_' + #productId")
    public Map<String, Object> generateInterestRateReport(Long productId) {
        FdProduct product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Map<String, Object> report = new HashMap<>();
        report.put("productId", product.getId());
        report.put("productName", product.getProductName());
        report.put("baseInterestRate", product.getInterestRate());
        
        // Get rate matrix for this product
        List<RateMatrix> rates = product.getRateMatrices();
        List<Map<String, Object>> rateDetails = rates.stream().map(rate -> {
            Map<String, Object> rateInfo = new HashMap<>();
            rateInfo.put("customerType", rate.getCustomerType());
            rateInfo.put("termFromDays", rate.getTermFromDays());
            rateInfo.put("termToDays", rate.getTermToDays());
            rateInfo.put("interestRate", rate.getInterestRate());
            rateInfo.put("effectiveFrom", rate.getEffectiveFrom());
            rateInfo.put("effectiveTo", rate.getEffectiveTo());
            return rateInfo;
        }).collect(Collectors.toList());
        
        report.put("rateMatrix", rateDetails);
        return report;
    }

    /**
     * Generate new accounts report
     * Cached for 15 minutes
     */
    @Cacheable(value = "reports", key = "'newAccounts_' + #fromDate + '_' + #toDate")
    public List<Map<String, Object>> generateNewAccountsReport(LocalDateTime fromDate, LocalDateTime toDate) {
        List<FixedDeposit> newAccounts = fdRepository.findAll().stream()
                .filter(fd -> fd.getStartDate().isAfter(fromDate) && fd.getStartDate().isBefore(toDate))
                .collect(Collectors.toList());

        return newAccounts.stream().map(fd -> {
            Map<String, Object> report = new HashMap<>();
            report.put("fdId", fd.getId());
            report.put("customerName", fd.getUser().getUsername());
            report.put("productName", fd.getProduct() != null ? fd.getProduct().getProductName() : "N/A");
            report.put("principalAmount", fd.getPrincipalAmount());
            report.put("interestRate", fd.getInterestRate());
            report.put("tenure", fd.getTenureInMonths());
            report.put("maturityAmount", fd.getMaturityAmount());
            report.put("maturityDate", fd.getMaturityDate());
            report.put("status", fd.getStatus());
            report.put("startDate", fd.getStartDate());
            return report;
        }).collect(Collectors.toList());
    }

    /**
     * Generate maturing accounts report
     * Accounts maturing in next N days
     */
    @Cacheable(value = "reports", key = "'maturingAccounts_' + #days")
    public List<Map<String, Object>> generateMaturingAccountsReport(int days) {
        LocalDateTime fromDate = LocalDateTime.now();
        LocalDateTime toDate = fromDate.plusDays(days);

        List<FixedDeposit> maturingAccounts = fdRepository.findAll().stream()
                .filter(fd -> fd.getStatus() == FdStatus.ACTIVE)
                .filter(fd -> fd.getMaturityDate().isAfter(fromDate) && fd.getMaturityDate().isBefore(toDate))
                .collect(Collectors.toList());

        return maturingAccounts.stream().map(fd -> {
            Map<String, Object> report = new HashMap<>();
            report.put("fdId", fd.getId());
            report.put("customerName", fd.getUser().getUsername());
            report.put("customerEmail", fd.getUser().getEmail());
            report.put("customerPhone", fd.getUser().getPhoneNumber());
            report.put("productName", fd.getProduct() != null ? fd.getProduct().getProductName() : "N/A");
            report.put("principalAmount", fd.getPrincipalAmount());
            report.put("maturityAmount", fd.getMaturityAmount());
            report.put("maturityDate", fd.getMaturityDate());
            report.put("daysToMaturity", java.time.temporal.ChronoUnit.DAYS.between(LocalDateTime.now(), fd.getMaturityDate()));
            return report;
        }).sorted((a, b) -> ((LocalDateTime)a.get("maturityDate")).compareTo((LocalDateTime)b.get("maturityDate")))
        .collect(Collectors.toList());
    }

    /**
     * Generate customer report
     */
    @Cacheable(value = "reports", key = "'customerReport_' + #customerId")
    public Map<String, Object> generateCustomerReport(Long customerId) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Map<String, Object> report = new HashMap<>();
        report.put("customerId", customer.getId());
        report.put("customerName", customer.getUsername());
        report.put("email", customer.getEmail());
        report.put("phoneNumber", customer.getPhoneNumber());
        report.put("role", customer.getRole());

        // Get all FDs for this customer
        List<FixedDeposit> fds = fdRepository.findByUser(customer);
        report.put("totalFDs", fds.size());
        report.put("activeFDs", fds.stream().filter(fd -> fd.getStatus() == FdStatus.ACTIVE).count());
        report.put("maturedFDs", fds.stream().filter(fd -> fd.getStatus() == FdStatus.MATURED).count());

        // Calculate total investment
        BigDecimal totalInvestment = fds.stream()
                .filter(fd -> fd.getStatus() == FdStatus.ACTIVE)
                .map(FixedDeposit::getPrincipalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        report.put("totalActiveInvestment", totalInvestment);

        // Calculate expected maturity amount
        BigDecimal expectedMaturityAmount = fds.stream()
                .filter(fd -> fd.getStatus() == FdStatus.ACTIVE)
                .map(FixedDeposit::getMaturityAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        report.put("expectedMaturityAmount", expectedMaturityAmount);

        // FD details
        List<Map<String, Object>> fdDetails = fds.stream().map(fd -> {
            Map<String, Object> fdInfo = new HashMap<>();
            fdInfo.put("fdId", fd.getId());
            fdInfo.put("principalAmount", fd.getPrincipalAmount());
            fdInfo.put("interestRate", fd.getInterestRate());
            fdInfo.put("maturityAmount", fd.getMaturityAmount());
            fdInfo.put("maturityDate", fd.getMaturityDate());
            fdInfo.put("status", fd.getStatus());
            return fdInfo;
        }).collect(Collectors.toList());
        report.put("fdDetails", fdDetails);

        return report;
    }

    /**
     * Generate dashboard statistics
     */
    @Cacheable(value = "reports", key = "'dashboardStats'")
    public Map<String, Object> generateDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        // Product statistics
        long totalProducts = productRepository.count();
        long activeProducts = productRepository.findByIsActiveTrue().size();
        stats.put("totalProducts", totalProducts);
        stats.put("activeProducts", activeProducts);

        // FD statistics
        long totalFDs = fdRepository.count();
        long activeFDs = fdRepository.findByStatus(FdStatus.ACTIVE).size();
        long maturedFDs = fdRepository.findByStatus(FdStatus.MATURED).size();
        stats.put("totalFDs", totalFDs);
        stats.put("activeFDs", activeFDs);
        stats.put("maturedFDs", maturedFDs);

        // Customer statistics
        long totalCustomers = userRepository.findByRole(Role.CUSTOMER).size();
        stats.put("totalCustomers", totalCustomers);

        // Calculate total investment
        List<FixedDeposit> activeFDList = fdRepository.findByStatus(FdStatus.ACTIVE);
        BigDecimal totalInvestment = activeFDList.stream()
                .map(FixedDeposit::getPrincipalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalActiveInvestment", totalInvestment);

        return stats;
    }
}
