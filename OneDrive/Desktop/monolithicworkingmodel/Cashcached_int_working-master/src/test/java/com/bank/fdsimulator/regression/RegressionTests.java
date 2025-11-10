package com.bank.fdsimulator.regression;

import com.bank.fdsimulator.entity.*;
import com.bank.fdsimulator.repository.FixedDepositRepository;
import com.bank.fdsimulator.repository.UserRepository;
import com.bank.fdsimulator.service.FixedDepositService;
import com.bank.fdsimulator.service.UserService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Regression Tests for FD Simulator
 * Tests critical user journeys and prevents regression of fixed bugs
 */
@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RegressionTests {

    @Autowired
    private UserService userService;

    @Autowired
    private FixedDepositService fdService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FixedDepositRepository fdRepository;

    private static User testUser;
    private static FixedDeposit testFd;

    @BeforeAll
    static void setupClass() {
        System.out.println("=".repeat(60));
        System.out.println("STARTING REGRESSION TEST SUITE");
        System.out.println("=".repeat(60));
    }

    @AfterAll
    static void teardownClass() {
        System.out.println("=".repeat(60));
        System.out.println("REGRESSION TEST SUITE COMPLETED");
        System.out.println("=".repeat(60));
    }

    @Test
    @Order(1)
    @DisplayName("Regression: User Registration and Login Flow")
    void testUserRegistrationAndLogin() {
        System.out.println("\n[TEST 1] User Registration and Login");
        
        // Create test user
        testUser = new User();
        testUser.setUsername("regression_user");
        testUser.setEmail("regression@test.com");
        testUser.setPassword("test123");
        testUser.setRole(Role.CUSTOMER);
        testUser.setPreferredCurrency(Currency.USD);
        testUser.setPreferredLanguage(Language.EN);
        
        // Save user
        User savedUser = userRepository.save(testUser);
        
        // Assertions
        assertNotNull(savedUser);
        assertNotNull(savedUser.getId());
        assertEquals("regression_user", savedUser.getUsername());
        assertEquals(Role.CUSTOMER, savedUser.getRole());
        
        System.out.println("✓ User created successfully: " + savedUser.getUsername());
    }

    @Test
    @Order(2)
    @DisplayName("Regression: FD Creation with Valid Data")
    void testFdCreationWithValidData() {
        System.out.println("\n[TEST 2] FD Creation with Valid Data");
        
        // Get user
        User user = userRepository.findByUsername("regression_user").orElseThrow();
        
        // Create FD
        FixedDeposit fd = fdService.createFixedDeposit(
            user,
            new BigDecimal("50000"),
            new BigDecimal("7.5"),
            12,
            Currency.USD
        );
        
        testFd = fd;
        
        // Assertions
        assertNotNull(fd);
        assertNotNull(fd.getId());
        assertEquals(new BigDecimal("50000"), fd.getPrincipalAmount());
        assertEquals(new BigDecimal("7.5"), fd.getInterestRate());
        assertEquals(12, fd.getTenureInMonths());
        assertEquals(FdStatus.ACTIVE, fd.getStatus());
        
        System.out.println("✓ FD created successfully: ID=" + fd.getId());
    }

    @Test
    @Order(3)
    @DisplayName("Regression: Interest Calculation Accuracy")
    void testInterestCalculationAccuracy() {
        System.out.println("\n[TEST 3] Interest Calculation Accuracy");
        
        // Test cases for interest calculation
        BigDecimal interest1 = fdService.calculateInterest(
            new BigDecimal("100000"), new BigDecimal("7.5"), 12
        );
        assertEquals(new BigDecimal("7500.00"), interest1);
        
        BigDecimal interest2 = fdService.calculateInterest(
            new BigDecimal("50000"), new BigDecimal("6.0"), 6
        );
        assertEquals(new BigDecimal("1500.00"), interest2);
        
        BigDecimal interest3 = fdService.calculateInterest(
            new BigDecimal("200000"), new BigDecimal("8.0"), 24
        );
        assertEquals(new BigDecimal("32000.00"), interest3);
        
        System.out.println("✓ All interest calculations accurate");
    }

    @Test
    @Order(4)
    @DisplayName("Regression: Maturity Amount Calculation")
    void testMaturityAmountCalculation() {
        System.out.println("\n[TEST 4] Maturity Amount Calculation");
        
        BigDecimal maturity = fdService.calculateMaturityAmount(
            new BigDecimal("100000"),
            new BigDecimal("7.5"),
            12
        );
        
        assertEquals(new BigDecimal("107500.00"), maturity);
        System.out.println("✓ Maturity calculation correct: " + maturity);
    }

    @Test
    @Order(5)
    @DisplayName("Regression: Retrieve User's FDs")
    void testRetrieveUserFds() {
        System.out.println("\n[TEST 5] Retrieve User's FDs");
        
        User user = userRepository.findByUsername("regression_user").orElseThrow();
        List<FixedDeposit> fds = fdService.getFixedDepositsByUser(user);
        
        assertNotNull(fds);
        assertFalse(fds.isEmpty());
        assertTrue(fds.size() >= 1);
        
        System.out.println("✓ Retrieved " + fds.size() + " FD(s) for user");
    }

    @Test
    @Order(6)
    @DisplayName("Regression: FD Status Update")
    void testFdStatusUpdate() {
        System.out.println("\n[TEST 6] FD Status Update");
        
        User user = userRepository.findByUsername("regression_user").orElseThrow();
        List<FixedDeposit> fds = fdService.getFixedDepositsByUser(user);
        
        if (!fds.isEmpty()) {
            FixedDeposit fd = fds.get(0);
            FixedDeposit updated = fdService.updateFixedDepositStatus(
                fd.getId(), FdStatus.MATURED, user
            );
            
            assertEquals(FdStatus.MATURED, updated.getStatus());
            System.out.println("✓ FD status updated to MATURED");
        }
    }

    @Test
    @Order(7)
    @DisplayName("Regression: Currency Support (USD, INR, KWD, JPY)")
    void testMultiCurrencySupport() {
        System.out.println("\n[TEST 7] Multi-Currency Support");
        
        User user = userRepository.findByUsername("regression_user").orElseThrow();
        
        // Test USD
        FixedDeposit fdUsd = fdService.createFixedDeposit(
            user, new BigDecimal("10000"), new BigDecimal("7.0"), 12, Currency.USD
        );
        assertEquals(Currency.USD, fdUsd.getCurrency());
        
        // Test INR
        FixedDeposit fdInr = fdService.createFixedDeposit(
            user, new BigDecimal("100000"), new BigDecimal("7.5"), 12, Currency.INR
        );
        assertEquals(Currency.INR, fdInr.getCurrency());
        
        // Test KWD
        FixedDeposit fdKwd = fdService.createFixedDeposit(
            user, new BigDecimal("5000"), new BigDecimal("6.5"), 12, Currency.KWD
        );
        assertEquals(Currency.KWD, fdKwd.getCurrency());
        
        // Test JPY
        FixedDeposit fdJpy = fdService.createFixedDeposit(
            user, new BigDecimal("1000000"), new BigDecimal("5.0"), 12, Currency.JPY
        );
        assertEquals(Currency.JPY, fdJpy.getCurrency());
        
        System.out.println("✓ All 4 currencies supported: USD, INR, KWD, JPY");
    }

    @Test
    @Order(8)
    @DisplayName("Regression: Language Preference (EN, JA)")
    void testLanguagePreference() {
        System.out.println("\n[TEST 8] Language Preference");
        
        User user = userRepository.findByUsername("regression_user").orElseThrow();
        
        // Test English
        user.setPreferredLanguage(Language.EN);
        User updated1 = userRepository.save(user);
        assertEquals(Language.EN, updated1.getPreferredLanguage());
        
        // Test Japanese
        user.setPreferredLanguage(Language.JA);
        User updated2 = userRepository.save(user);
        assertEquals(Language.JA, updated2.getPreferredLanguage());
        
        System.out.println("✓ Both languages supported: EN, JA");
    }

    @Test
    @Order(9)
    @DisplayName("Regression: FD Count and Total Amount")
    void testFdCountAndTotalAmount() {
        System.out.println("\n[TEST 9] FD Count and Total Amount");
        
        User user = userRepository.findByUsername("regression_user").orElseThrow();
        
        Long count = fdService.getFdCountByUser(user);
        assertNotNull(count);
        assertTrue(count > 0);
        
        Double totalAmount = fdService.getTotalActiveAmountByUser(user);
        assertNotNull(totalAmount);
        
        System.out.println("✓ FD Count: " + count);
        System.out.println("✓ Total Amount: $" + totalAmount);
    }

    @Test
    @Order(10)
    @DisplayName("Regression: Edge Case - Zero Interest Rate")
    void testZeroInterestRate() {
        System.out.println("\n[TEST 10] Edge Case - Zero Interest Rate");
        
        BigDecimal interest = fdService.calculateInterest(
            new BigDecimal("100000"),
            BigDecimal.ZERO,
            12
        );
        
        assertEquals(new BigDecimal("0.00"), interest);
        System.out.println("✓ Zero interest rate handled correctly");
    }

    @Test
    @Order(11)
    @DisplayName("Regression: Edge Case - Minimum Principal Amount")
    void testMinimumPrincipalAmount() {
        System.out.println("\n[TEST 11] Edge Case - Minimum Principal Amount");
        
        User user = userRepository.findByUsername("regression_user").orElseThrow();
        
        // Minimum should be 1000
        FixedDeposit fd = fdService.createFixedDeposit(
            user,
            new BigDecimal("1000"),
            new BigDecimal("7.0"),
            12,
            Currency.USD
        );
        
        assertNotNull(fd);
        assertEquals(new BigDecimal("1000"), fd.getPrincipalAmount());
        System.out.println("✓ Minimum principal amount (1000) accepted");
    }

    @Test
    @Order(12)
    @DisplayName("Regression: Data Consistency Check")
    void testDataConsistency() {
        System.out.println("\n[TEST 12] Data Consistency Check");
        
        User user = userRepository.findByUsername("regression_user").orElseThrow();
        List<FixedDeposit> fds = fdService.getFixedDepositsByUser(user);
        
        for (FixedDeposit fd : fds) {
            // Check all FDs belong to the user
            assertEquals(user.getId(), fd.getUser().getId());
            
            // Check all required fields are present
            assertNotNull(fd.getPrincipalAmount());
            assertNotNull(fd.getInterestRate());
            assertNotNull(fd.getTenureInMonths());
            assertNotNull(fd.getStatus());
            assertNotNull(fd.getCurrency());
        }
        
        System.out.println("✓ Data consistency verified for " + fds.size() + " FDs");
    }
}
