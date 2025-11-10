package com.bank.fdsimulator.service;

import com.bank.fdsimulator.entity.*;
import com.bank.fdsimulator.repository.FixedDepositRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * JUnit 5 tests for BatchProcessingService
 * Tests batch operations for FD maturity processing and reporting
 */
@ExtendWith(MockitoExtension.class)
class BatchProcessingServiceTest {

    @Mock
    private FixedDepositRepository fdRepository;

    @Mock
    private TimeTravelService timeTravelService;

    @Mock
    private FixedDepositService fdService;

    @InjectMocks
    private BatchProcessingService batchService;

    private User testUser;
    private FixedDeposit activeFd;
    private FixedDeposit maturedFd;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");

        activeFd = new FixedDeposit();
        activeFd.setId(1L);
        activeFd.setUser(testUser);
        activeFd.setPrincipalAmount(new BigDecimal("100000"));
        activeFd.setInterestRate(new BigDecimal("7.5"));
        activeFd.setTenureInMonths(12);
        activeFd.setStatus(FdStatus.ACTIVE);
        activeFd.setStartDate(LocalDateTime.now().minusMonths(13));
        activeFd.setMaturityDate(LocalDateTime.now().minusDays(1)); // Matured yesterday

        maturedFd = new FixedDeposit();
        maturedFd.setId(2L);
        maturedFd.setUser(testUser);
        maturedFd.setPrincipalAmount(new BigDecimal("50000"));
        maturedFd.setInterestRate(new BigDecimal("6.0"));
        maturedFd.setTenureInMonths(6);
        maturedFd.setStatus(FdStatus.MATURED);
        maturedFd.setMaturityAmount(new BigDecimal("51500"));
    }

    @Test
    void testProcessMaturedDeposits_Success() {
        // Arrange
        when(timeTravelService.getCurrentDate()).thenReturn(LocalDate.now());
        when(fdRepository.findByStatus(FdStatus.ACTIVE)).thenReturn(Arrays.asList(activeFd));
        when(fdService.calculateMaturityAmount(any(), any(), any())).thenReturn(new BigDecimal("107500"));
        when(fdRepository.save(any(FixedDeposit.class))).thenReturn(activeFd);

        // Act
        BatchProcessingService.BatchProcessingResult result = batchService.processMaturedDeposits();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getProcessedCount());
        assertEquals(0, result.getErrorCount());
        assertTrue(result.isSuccessful());
        verify(fdRepository, times(1)).save(any(FixedDeposit.class));
    }

    @Test
    void testProcessMaturedDeposits_NoMaturedFds() {
        // Arrange
        FixedDeposit futureFd = new FixedDeposit();
        futureFd.setId(3L);
        futureFd.setStatus(FdStatus.ACTIVE);
        futureFd.setMaturityDate(LocalDateTime.now().plusMonths(6));

        when(timeTravelService.getCurrentDate()).thenReturn(LocalDate.now());
        when(fdRepository.findByStatus(FdStatus.ACTIVE)).thenReturn(Arrays.asList(futureFd));

        // Act
        BatchProcessingService.BatchProcessingResult result = batchService.processMaturedDeposits();

        // Assert
        assertNotNull(result);
        assertEquals(0, result.getProcessedCount());
        assertEquals(0, result.getErrorCount());
        verify(fdRepository, never()).save(any(FixedDeposit.class));
    }

    @Test
    void testProcessInterestAccrual_Success() {
        // Arrange
        when(timeTravelService.getCurrentDate()).thenReturn(LocalDate.now());
        when(fdRepository.findByStatus(FdStatus.ACTIVE)).thenReturn(Arrays.asList(activeFd));
        when(fdService.calculateInterest(any(), any(), any())).thenReturn(new BigDecimal("7500"));

        // Act
        BatchProcessingService.BatchProcessingResult result = batchService.processInterestAccrual();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getProcessedCount());
        assertEquals(0, result.getErrorCount());
        assertTrue(result.getTotalAmount().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void testFindFdsNearingMaturity() {
        // Arrange
        FixedDeposit nearMaturityFd = new FixedDeposit();
        nearMaturityFd.setId(4L);
        nearMaturityFd.setStatus(FdStatus.ACTIVE);
        nearMaturityFd.setMaturityDate(LocalDateTime.now().plusDays(5));

        when(timeTravelService.getCurrentDate()).thenReturn(LocalDate.now());
        when(fdRepository.findByStatus(FdStatus.ACTIVE)).thenReturn(Arrays.asList(nearMaturityFd));

        // Act
        List<FixedDeposit> nearingMaturity = batchService.findFdsNearingMaturity(7);

        // Assert
        assertNotNull(nearingMaturity);
        assertEquals(1, nearingMaturity.size());
    }

    @Test
    void testProcessAutoRenewals() {
        // Arrange
        when(fdRepository.findByStatus(FdStatus.MATURED)).thenReturn(Arrays.asList(maturedFd));

        // Act
        BatchProcessingService.BatchProcessingResult result = batchService.processAutoRenewals();

        // Assert
        assertNotNull(result);
        assertEquals(0, result.getErrorCount());
    }

    @Test
    void testGenerateSummaryReport() {
        // Arrange
        when(timeTravelService.getCurrentDate()).thenReturn(LocalDate.now());
        when(fdRepository.findAll()).thenReturn(Arrays.asList(activeFd, maturedFd));
        when(fdService.calculateMaturityAmount(any(), any(), any())).thenReturn(new BigDecimal("107500"));

        // Act
        BatchProcessingService.FdSummaryReport report = batchService.generateSummaryReport();

        // Assert
        assertNotNull(report);
        assertEquals(2, report.getTotalFds());
        assertEquals(1, report.getActiveFds());
        assertEquals(1, report.getMaturedFds());
        assertNotNull(report.getTotalPrincipal());
        assertNotNull(report.getTotalMaturityValue());
    }

    @Test
    void testBatchProcessingResult_Constructor() {
        // Act
        BatchProcessingService.BatchProcessingResult result = 
            new BatchProcessingService.BatchProcessingResult(10, 0, new BigDecimal("1000000"));

        // Assert
        assertEquals(10, result.getProcessedCount());
        assertEquals(0, result.getErrorCount());
        assertEquals(new BigDecimal("1000000"), result.getTotalAmount());
        assertTrue(result.isSuccessful());
    }

    @Test
    void testBatchProcessingResult_WithErrors() {
        // Act
        BatchProcessingService.BatchProcessingResult result = 
            new BatchProcessingService.BatchProcessingResult(8, 2, new BigDecimal("800000"));

        // Assert
        assertEquals(8, result.getProcessedCount());
        assertEquals(2, result.getErrorCount());
        assertFalse(result.isSuccessful());
    }

    @Test
    void testFdSummaryReport_Constructor() {
        // Act
        BatchProcessingService.FdSummaryReport report = new BatchProcessingService.FdSummaryReport(
            LocalDate.now(),
            100L,
            75L,
            20L,
            5L,
            new BigDecimal("10000000"),
            new BigDecimal("10750000")
        );

        // Assert
        assertEquals(100L, report.getTotalFds());
        assertEquals(75L, report.getActiveFds());
        assertEquals(20L, report.getMaturedFds());
        assertEquals(5L, report.getClosedFds());
        assertEquals(new BigDecimal("10000000"), report.getTotalPrincipal());
        assertEquals(new BigDecimal("10750000"), report.getTotalMaturityValue());
    }
}
