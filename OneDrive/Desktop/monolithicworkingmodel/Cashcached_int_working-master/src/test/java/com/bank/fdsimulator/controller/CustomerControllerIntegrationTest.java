package com.bank.fdsimulator.controller;

import com.bank.fdsimulator.dto.FdCreateRequest;
import com.bank.fdsimulator.dto.LoginRequest;
import com.bank.fdsimulator.dto.RegisterRequest;
import com.bank.fdsimulator.entity.Currency;
import com.bank.fdsimulator.entity.Role;
import com.bank.fdsimulator.entity.User;
import com.bank.fdsimulator.repository.FixedDepositRepository;
import com.bank.fdsimulator.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for Customer Module
 * Tests complete request-response cycle including authentication
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CustomerControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FixedDepositRepository fdRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String jwtToken;
    private Long testUserId;

    @BeforeAll
    void setup() {
        // Clean up
        fdRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @Order(1)
    void testRegisterUser_Success() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("integrationtest");
        request.setEmail("integration@test.com");
        request.setPassword("Test123!");
        request.setPhoneNumber("+1234567890");
        request.setPreferredCurrency("INR");
        request.setPreferredLanguage("EN");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").exists());
    }

    @Test
    @Order(2)
    void testRegisterUser_DuplicateUsername() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("integrationtest");
        request.setEmail("another@test.com");
        request.setPassword("Test123!");
        request.setPhoneNumber("+9876543210");
        request.setPreferredCurrency("USD");
        request.setPreferredLanguage("EN");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(3)
    void testLogin_Success() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsername("integrationtest");
        request.setPassword("Test123!");

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.username").value("integrationtest"))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        jwtToken = objectMapper.readTree(response).get("token").asText();
    }

    @Test
    @Order(4)
    void testLogin_InvalidCredentials() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsername("integrationtest");
        request.setPassword("WrongPassword");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(5)
    @Disabled("Requires database setup - enable after DB configuration")
    void testCreateFD_Success() throws Exception {
        FdCreateRequest request = new FdCreateRequest();
        request.setPrincipalAmount(new BigDecimal("100000"));
        request.setInterestRate(new BigDecimal("7.5"));
        request.setTenureInMonths(12);
        request.setCurrency("INR");

        mockMvc.perform(post("/api/customer/fixed-deposits")
                .header("Authorization", "Bearer " + jwtToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.principalAmount").value(100000))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @Order(6)
    void testCreateFD_WithoutAuth() throws Exception {
        FdCreateRequest request = new FdCreateRequest();
        request.setPrincipalAmount(new BigDecimal("50000"));
        request.setInterestRate(new BigDecimal("6.0"));
        request.setTenureInMonths(6);
        request.setCurrency("USD");

        mockMvc.perform(post("/api/customer/fixed-deposits")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(7)
    void testGetMyFDs_Success() throws Exception {
        mockMvc.perform(get("/api/customer/fixed-deposits")
                .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].principalAmount").exists());
    }

    @Test
    @Order(8)
    void testCalculateFD_INR() throws Exception {
        FdCreateRequest request = new FdCreateRequest();
        request.setPrincipalAmount(new BigDecimal("100000"));
        request.setInterestRate(new BigDecimal("7.5"));
        request.setTenureInMonths(12);
        request.setCurrency("INR");

        mockMvc.perform(post("/api/customer/calculate")
                .header("Authorization", "Bearer " + jwtToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.principalAmount").value(100000.00))
                .andExpect(jsonPath("$.interestAmount").value(7500.00))
                .andExpect(jsonPath("$.maturityAmount").value(107500.00))
                .andExpect(jsonPath("$.currency").value("INR"))
                .andExpect(jsonPath("$.currencySymbol").value("₹"));
    }

    @Test
    @Order(9)
    void testCalculateFD_KWD() throws Exception {
        FdCreateRequest request = new FdCreateRequest();
        request.setPrincipalAmount(new BigDecimal("100000"));
        request.setInterestRate(new BigDecimal("7.5"));
        request.setTenureInMonths(12);
        request.setCurrency("KWD");

        mockMvc.perform(post("/api/customer/calculate")
                .header("Authorization", "Bearer " + jwtToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.principalAmount").value(100000.000))
                .andExpect(jsonPath("$.currency").value("KWD"));
    }

    @Test
    @Order(10)
    void testCalculateFD_JPY() throws Exception {
        FdCreateRequest request = new FdCreateRequest();
        request.setPrincipalAmount(new BigDecimal("100000"));
        request.setInterestRate(new BigDecimal("7.5"));
        request.setTenureInMonths(12);
        request.setCurrency("JPY");

        mockMvc.perform(post("/api/customer/calculate")
                .header("Authorization", "Bearer " + jwtToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.principalAmount").value(100000))
                .andExpect(jsonPath("$.currency").value("JPY"))
                .andExpect(jsonPath("$.currencySymbol").value("¥"));
    }

    @Test
    @Order(11)
    void testGetDashboardStats_Success() throws Exception {
        mockMvc.perform(get("/api/customer/dashboard/stats")
                .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalFixedDeposits").exists())
                .andExpect(jsonPath("$.activeFixedDeposits").exists())
                .andExpect(jsonPath("$.totalActiveAmount").exists());
    }

    @Test
    @Order(12)
    void testPublicCalculator_NoAuth() throws Exception {
        FdCreateRequest request = new FdCreateRequest();
        request.setPrincipalAmount(new BigDecimal("50000"));
        request.setInterestRate(new BigDecimal("6.5"));
        request.setTenureInMonths(6);
        request.setCurrency("USD");

        mockMvc.perform(post("/api/public/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maturityAmount").exists());
    }
}
