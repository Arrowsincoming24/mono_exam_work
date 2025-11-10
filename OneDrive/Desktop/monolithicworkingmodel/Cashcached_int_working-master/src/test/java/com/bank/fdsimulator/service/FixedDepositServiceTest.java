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
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * JUnit 5 tests for FixedDepositService
 * Tests FD creation, calculation, status updates, and batch processing
 */
@ExtendWith(MockitoExtension.class)
class FixedDepositServiceTest {

    @Mock
    private FixedDepositRepository fdRepository;

    @Mock
    private AuditService auditService;

    @Mock
    private SmsService smsService;

    @InjectMocks
    private FixedDepositService fdService;

    private User testUser;
    private FixedDeposit testFd;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPhoneNumber("+1234567890");

        testFd = new FixedDeposit();
        testFd.setId(1L);
        testFd.setUser(testUser);
        testFd.setPrincipalAmount(new BigDecimal("100000"));
        testFd.setInterestRate(new BigDecimal("7.5"));
        testFd.setTenureInMonths(12);
        testFd.setStatus(FdStatus.ACTIVE);
        testFd.setCurrency(Currency.INR);
        testFd.setStartDate(LocalDateTime.now());
        testFd.setMaturityDate(LocalDateTime.now().plusMonths(12));
    }

    @Test
    void testCreateFixedDeposit_Success() {
        // Arrange
        when(fdRepository.save(any(FixedDeposit.class))).thenReturn(testFd);
        doNothing().when(auditService).logUserAction(any(), anyString(), anyString());
        doNothing().when(smsService).sendNotification(anyString(), anyString());

        // Act
        FixedDeposit createdFd = fdService.createFixedDeposit(
                testUser,
                new BigDecimal("100000"),
                new BigDecimal("7.5"),
                12,
                Currency.INR
        );

        // Assert
        assertNotNull(createdFd);
        assertEquals(new BigDecimal("100000"), createdFd.getPrincipalAmount());
        assertEquals(new BigDecimal("7.5"), createdFd.getInterestRate());
        assertEquals(12, createdFd.getTenureInMonths());
        verify(fdRepository, times(1)).save(any(FixedDeposit.class));
        verify(auditService, times(1)).logUserAction(any(), eq("FD_CREATED"), anyString());
    }

    @Test
    void testCalculateInterest_SimpleInterest() {
        // Act
        BigDecimal interest = fdService.calculateInterest(
                new BigDecimal("100000"),
                new BigDecimal("7.5"),
                12
        );

        // Assert
        assertNotNull(interest);
        assertEquals(new BigDecimal("7500.00"), interest);
    }

    @Test
    void testCalculateInterest_SixMonths() {
        // Act
        BigDecimal interest = fdService.calculateInterest(
                new BigDecimal("50000"),
                new BigDecimal("6.0"),
                6
        );

        // Assert
        assertNotNull(interest);
        assertEquals(new BigDecimal("1500.00"), interest);
    }

    @Test
    void testCalculateMaturityAmount() {
        // Act
        BigDecimal maturityAmount = fdService.calculateMaturityAmount(
                new BigDecimal("100000"),
                new BigDecimal("7.5"),
                12
        );

        // Assert
        assertNotNull(maturityAmount);
        assertEquals(new BigDecimal("107500.00"), maturityAmount);
    }

    @Test
    void testGetFixedDepositsByUser() {
        // Arrange
        List<FixedDeposit> expectedFds = Arrays.asList(testFd);
        when(fdRepository.findByUser(testUser)).thenReturn(expectedFds);

        // Act
        List<FixedDeposit> fds = fdService.getFixedDepositsByUser(testUser);

        // Assert
        assertNotNull(fds);
        assertEquals(1, fds.size());
        assertEquals(testFd.getId(), fds.get(0).getId());
        verify(fdRepository, times(1)).findByUser(testUser);
    }

    @Test
    void testGetFixedDepositsByUserAndStatus() {
        // Arrange
        List<FixedDeposit> expectedFds = Arrays.asList(testFd);
        when(fdRepository.findByUserAndStatus(testUser, FdStatus.ACTIVE)).thenReturn(expectedFds);

        // Act
        List<FixedDeposit> fds = fdService.getFixedDepositsByUserAndStatus(testUser, FdStatus.ACTIVE);

        // Assert
        assertNotNull(fds);
        assertEquals(1, fds.size());
        assertEquals(FdStatus.ACTIVE, fds.get(0).getStatus());
    }

    @Test
    void testGetFixedDepositById_Success() {
        // Arrange
        when(fdRepository.findById(1L)).thenReturn(Optional.of(testFd));

        // Act
        FixedDeposit fd = fdService.getFixedDepositById(1L);

        // Assert
        assertNotNull(fd);
        assertEquals(1L, fd.getId());
    }

    @Test
    void testGetFixedDepositById_NotFound() {
        // Arrange
        when(fdRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            fdService.getFixedDepositById(999L);
        });
    }

    @Test
    void testUpdateFixedDepositStatus() {
        // Arrange
        when(fdRepository.findById(1L)).thenReturn(Optional.of(testFd));
        when(fdRepository.save(any(FixedDeposit.class))).thenReturn(testFd);
        doNothing().when(auditService).logUserAction(any(), anyString(), anyString(), anyString(), anyString());

        // Act
        FixedDeposit updatedFd = fdService.updateFixedDepositStatus(1L, FdStatus.MATURED, testUser);

        // Assert
        assertNotNull(updatedFd);
        verify(fdRepository, times(1)).save(any(FixedDeposit.class));
        verify(auditService, times(1)).logUserAction(any(), eq("FD_STATUS_UPDATED"), anyString(), anyString(), anyString());
    }

    @Test
    void testCloseFixedDeposit_ActiveFd() {
        // Arrange
        when(fdRepository.findById(1L)).thenReturn(Optional.of(testFd));
        when(fdRepository.save(any(FixedDeposit.class))).thenReturn(testFd);
        doNothing().when(auditService).logUserAction(any(), anyString(), anyString());
        doNothing().when(smsService).sendNotification(anyString(), anyString());

        // Act
        fdService.closeFixedDeposit(1L, testUser);

        // Assert
        verify(fdRepository, times(1)).save(any(FixedDeposit.class));
        verify(auditService, times(1)).logUserAction(any(), eq("FD_CLOSED"), anyString());
    }

    @Test
    void testGetFdCountByUser() {
        // Arrange
        when(fdRepository.countByUser(testUser)).thenReturn(5L);

        // Act
        Long count = fdService.getFdCountByUser(testUser);

        // Assert
        assertEquals(5L, count);
    }

    @Test
    void testGetTotalActiveAmountByUser() {
        // Arrange
        when(fdRepository.getTotalActiveAmountByUser(testUser)).thenReturn(500000.0);

        // Act
        Double totalAmount = fdService.getTotalActiveAmountByUser(testUser);

        // Assert
        assertEquals(500000.0, totalAmount);
    }

    @Test
    void testGetTotalActiveAmountByUser_Null() {
        // Arrange
        when(fdRepository.getTotalActiveAmountByUser(testUser)).thenReturn(null);

        // Act
        Double totalAmount = fdService.getTotalActiveAmountByUser(testUser);

        // Assert
        assertEquals(0.0, totalAmount);
    }

    @Test
    void testCalculateInterest_ZeroRate() {
        // Act
        BigDecimal interest = fdService.calculateInterest(
                new BigDecimal("100000"),
                BigDecimal.ZERO,
                12
        );

        // Assert
        assertEquals(new BigDecimal("0.00"), interest);
    }

    @Test
    void testCalculateInterest_ThreeMonths() {
        // Act
        BigDecimal interest = fdService.calculateInterest(
                new BigDecimal("200000"),
                new BigDecimal("8.0"),
                3
        );

        // Assert
        assertNotNull(interest);
        // 200000 * 8 * (3/12) / 100 = 4000
        assertEquals(new BigDecimal("4000.00"), interest);
    }
}
