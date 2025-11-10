# 🏦 Complete ER Diagram with Module Functions

## 📊 Database Schema

```
┌─────────────────────────────────────────────────────────────────────┐
│                            USERS TABLE                              │
├─────────────────────────────────────────────────────────────────────┤
│ id                    BIGINT PRIMARY KEY AUTO_INCREMENT             │
│ username              VARCHAR(255) UNIQUE NOT NULL                  │
│ email                 VARCHAR(255) UNIQUE NOT NULL                  │
│ phone_number          VARCHAR(255)                                  │
│ password              VARCHAR(255) NOT NULL  (BCrypt encoded)       │
│ role                  VARCHAR(255) NOT NULL  (CUSTOMER, ADMIN)      │
│ enabled               BOOLEAN DEFAULT TRUE                          │
│ account_non_expired   BOOLEAN DEFAULT TRUE                          │
│ account_non_locked    BOOLEAN DEFAULT TRUE                          │
│ credentials_non_expired BOOLEAN DEFAULT TRUE                        │
│ google_id             VARCHAR(255)                                  │
│ profile_picture       VARCHAR(255)                                  │
│ preferred_currency    VARCHAR(255) NOT NULL  (USD, INR, KWD, JPY)   │
│ preferred_language    VARCHAR(255) NOT NULL  (EN, JA, etc)          │
│ created_at            DATETIME                                      │
│ updated_at            DATETIME                                      │
└─────────────────────────────────────────────────────────────────────┘
                                  │
                                  │ 1:N
                                  ▼
┌─────────────────────────────────────────────────────────────────────┐
│                       FIXED_DEPOSITS TABLE                          │
├─────────────────────────────────────────────────────────────────────┤
│ id                    BIGINT PRIMARY KEY AUTO_INCREMENT             │
│ user_id               BIGINT FOREIGN KEY → users(id)                │
│ principal_amount      DECIMAL(19,2) NOT NULL                        │
│ interest_rate         DECIMAL(5,2) NOT NULL                         │
│ tenure_in_months      INT NOT NULL                                  │
│ status                VARCHAR(255)  (ACTIVE, MATURED, CANCELLED)    │
│ currency              VARCHAR(255)  (USD, INR, KWD, JPY)            │
│ interest_amount       DECIMAL(19,2)                                 │
│ maturity_amount       DECIMAL(19,2)                                 │
│ start_date            DATETIME                                      │
│ maturity_date         DATETIME                                      │
│ product_id            BIGINT FOREIGN KEY → fd_products(id)          │
│ created_at            DATETIME                                      │
│ updated_at            DATETIME                                      │
└─────────────────────────────────────────────────────────────────────┘
                                  │
                                  │ N:1
                                  ▼
┌─────────────────────────────────────────────────────────────────────┐
│                        FD_PRODUCTS TABLE                            │
├─────────────────────────────────────────────────────────────────────┤
│ id                    BIGINT PRIMARY KEY AUTO_INCREMENT             │
│ product_code          VARCHAR(255) UNIQUE NOT NULL                  │
│ product_name          VARCHAR(255) NOT NULL                         │
│ description           TEXT                                          │
│ status                VARCHAR(255)  (ACTIVE, INACTIVE)              │
│ currency              VARCHAR(255)  (USD, INR, KWD, JPY)            │
│ interest_rate         DECIMAL(5,2) NOT NULL                         │
│ min_amount            DECIMAL(19,2) NOT NULL                        │
│ max_amount            DECIMAL(19,2) NOT NULL                        │
│ min_tenure_months     INT NOT NULL                                  │
│ max_tenure_months     INT NOT NULL                                  │
│ is_active             BOOLEAN DEFAULT TRUE                          │
│ created_at            DATETIME                                      │
│ updated_at            DATETIME                                      │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│                         AUDIT_LOGS TABLE                            │
├─────────────────────────────────────────────────────────────────────┤
│ id                    BIGINT PRIMARY KEY AUTO_INCREMENT             │
│ user_id               BIGINT FOREIGN KEY → users(id)                │
│ action                VARCHAR(255) NOT NULL                         │
│ entity_type           VARCHAR(255)                                  │
│ entity_id             BIGINT                                        │
│ old_value             TEXT                                          │
│ new_value             TEXT                                          │
│ description           TEXT                                          │
│ ip_address            VARCHAR(255)                                  │
│ timestamp             DATETIME                                      │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│                        RATE_MATRIX TABLE                            │
├─────────────────────────────────────────────────────────────────────┤
│ id                    BIGINT PRIMARY KEY AUTO_INCREMENT             │
│ product_id            BIGINT FOREIGN KEY → fd_products(id)          │
│ customer_type         VARCHAR(255)  (REGULAR, SENIOR, STAFF)        │
│ term_from_days        INT NOT NULL                                  │
│ term_to_days          INT NOT NULL                                  │
│ interest_rate         DECIMAL(5,2) NOT NULL                         │
│ effective_from        DATE NOT NULL                                 │
│ effective_to          DATE                                          │
│ created_at            DATETIME                                      │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 🔧 CUSTOMER MODULE FUNCTIONS

### 📝 Authentication Functions

#### 1. **POST /api/auth/register**
- **Function:** Create new customer account
- **Input:** username, email, password, phoneNumber, preferredCurrency, preferredLanguage
- **Process:**
  1. Validate uniqueness (username, email, phone)
  2. Create User entity with CUSTOMER role
  3. Encode password with BCrypt
  4. Save to database
  5. Log audit event
- **Output:** `{ "message": "User registered successfully", "userId": 1 }`
- **Service:** `UserService.createUser()`
- **Repository:** `UserRepository.save()`

#### 2. **POST /api/auth/login**
- **Function:** Authenticate customer and generate JWT token
- **Input:** username, password
- **Process:**
  1. Validate credentials with AuthenticationManager
  2. Load UserDetails from database
  3. Generate JWT token (2-hour expiration)
  4. Return token with user info
- **Output:** `{ "token": "eyJhbGc...", "username": "john", "role": "CUSTOMER" }`
- **Service:** `UserService.loadUserByUsername()`, `JwtUtil.generateToken()`

#### 3. **POST /api/auth/logout**
- **Function:** Clear authentication context
- **Process:** Clear SecurityContext
- **Output:** `"Logged out successfully"`

---

### 💰 Fixed Deposit Functions

#### 4. **POST /api/customer/fixed-deposits**
- **Function:** Create new fixed deposit
- **Input:** principalAmount, interestRate, tenureInMonths, currency
- **Authentication:** Required (JWT token)
- **Process:**
  1. Extract User from authentication
  2. Validate FD parameters
  3. Calculate interest and maturity amount
  4. Create FixedDeposit entity
  5. Save to database
  6. Send SMS notification
  7. Log audit event
  8. Clear cache
- **Output:** FD object with id, status, maturityDate
- **Service:** `FixedDepositService.createFixedDeposit()`
- **Repository:** `FixedDepositRepository.save()`
- **Cache:** `@CacheEvict("fixedDeposits")`

#### 5. **GET /api/customer/fixed-deposits**
- **Function:** Get all FDs for authenticated customer
- **Authentication:** Required
- **Process:**
  1. Extract User from authentication
  2. Query FDs by user
  3. Return cached results if available
- **Output:** Array of FD objects
- **Service:** `FixedDepositService.getFixedDepositsByUser()`
- **Repository:** `FixedDepositRepository.findByUser()`
- **Cache:** `@Cacheable("fixedDeposits")`

#### 6. **GET /api/customer/fixed-deposits/status/{status}**
- **Function:** Get FDs filtered by status (ACTIVE, MATURED, CANCELLED)
- **Authentication:** Required
- **Process:**
  1. Extract User from authentication
  2. Query FDs by user and status
- **Output:** Array of FD objects matching status
- **Service:** `FixedDepositService.getFixedDepositsByUserAndStatus()`

#### 7. **GET /api/customer/fixed-deposits/{id}**
- **Function:** Get specific FD by ID
- **Authentication:** Required
- **Process:**
  1. Extract User from authentication
  2. Query FD by ID
  3. Verify ownership (FD belongs to user)
  4. Return FD or 403 Forbidden
- **Output:** FD object
- **Service:** `FixedDepositService.getFixedDepositById()`
- **Cache:** `@Cacheable("fixedDeposits")`

#### 8. **POST /api/customer/fixed-deposits/{id}/close**
- **Function:** Close/Cancel an active FD prematurely
- **Authentication:** Required
- **Process:**
  1. Extract User from authentication
  2. Verify ownership
  3. Update status to PREMATURE_CLOSED
  4. Send SMS notification
  5. Log audit event
  6. Clear cache
- **Output:** `"Fixed Deposit closed successfully"`
- **Service:** `FixedDepositService.closeFixedDeposit()`
- **Cache:** `@CacheEvict("fixedDeposits")`

---

### 🧮 Calculator Functions

#### 9. **POST /api/customer/calculate**
- **Function:** Calculate FD maturity amount (authenticated)
- **Authentication:** Required
- **Input:** principalAmount, interestRate, tenureInMonths, currency
- **Process:**
  1. Get currency for decimal formatting
  2. Calculate interest: P × R × T/12 / 100
  3. Calculate maturity: Principal + Interest
  4. Format based on currency decimals:
     - KWD: 3 decimals
     - USD/INR: 2 decimals
     - JPY: 0 decimals
- **Output:** 
  ```json
  {
    "principalAmount": 100000.00,
    "interestRate": 7.50,
    "tenureInMonths": 12,
    "interestAmount": 7500.00,
    "maturityAmount": 107500.00,
    "currency": "INR",
    "currencySymbol": "₹"
  }
  ```
- **Service:** `FixedDepositService.calculateInterest()`, `Currency.formatAmount()`

#### 10. **POST /api/public/calculate**
- **Function:** Public calculator (no authentication)
- **Same as #9 but accessible without login**

---

### 📊 Dashboard Functions

#### 11. **GET /api/customer/dashboard/stats**
- **Function:** Get customer dashboard statistics
- **Authentication:** Required
- **Process:**
  1. Extract User from authentication
  2. Count total FDs
  3. Count active FDs
  4. Count matured FDs
  5. Calculate total active amount
- **Output:**
  ```json
  {
    "totalFixedDeposits": 5,
    "activeFixedDeposits": 3,
    "maturedFixedDeposits": 2,
    "totalActiveAmount": 500000.0
  }
  ```
- **Service:** `FixedDepositService.getFdCountByUser()`, `getTotalActiveAmountByUser()`

---

### 📜 Audit Functions

#### 12. **GET /api/customer/audit-logs**
- **Function:** Get audit logs for authenticated customer
- **Authentication:** Required
- **Process:**
  1. Extract User from authentication
  2. Query audit logs by user
  3. Return log entries
- **Output:** Array of audit log objects
- **Service:** `AuditService.getAuditLogsByUser()`

---

### 🏪 Product Browsing Functions

#### 13. **GET /api/customer/products**
- **Function:** Get available FD products
- **Authentication:** Required
- **Process:**
  1. Query active products
  2. Return cached results
- **Output:** Array of product summaries
- **Service:** `ProductManagementService.getActiveProducts()`
- **Cache:** `@Cacheable("activeProducts")`

#### 14. **GET /api/customer/products/{id}**
- **Function:** Get detailed product information
- **Authentication:** Required
- **Output:** Product details with rates
- **Service:** `ProductManagementService.getProductDetails()`

#### 15. **GET /api/customer/products/{id}/rates**
- **Function:** Get interest rates for product
- **Authentication:** Required
- **Output:** Rate matrix based on customer type and tenure
- **Service:** `ProductManagementService.getRates()`

---

## 🛠️ FD MODULE INTERNAL FUNCTIONS

### Service Layer Functions

#### **FixedDepositService**

1. **createFixedDeposit(user, principal, rate, tenure, currency)**
   - Creates new FD entity
   - Calculates interest and maturity
   - Saves to database
   - Sends notifications
   - Returns: FixedDeposit object

2. **calculateInterest(principal, rate, months)**
   - Formula: P × R × (months/12) / 100
   - Returns: BigDecimal interest amount
   - Precision: 2 decimal places

3. **calculateMaturityAmount(principal, rate, months)**
   - Formula: Principal + Interest
   - Returns: BigDecimal maturity amount

4. **getFixedDepositsByUser(user)**
   - Queries: `findByUser(user)`
   - Cached: 15 minutes
   - Returns: List<FixedDeposit>

5. **getFixedDepositsByUserAndStatus(user, status)**
   - Queries: `findByUserAndStatus(user, status)`
   - Returns: List<FixedDeposit>

6. **getFixedDepositById(id)**
   - Queries: `findById(id)`
   - Cached: 15 minutes
   - Returns: FixedDeposit or throws exception

7. **updateFixedDepositStatus(id, newStatus, user)**
   - Updates FD status
   - Logs audit
   - Clears cache
   - Returns: Updated FixedDeposit

8. **closeFixedDeposit(id, user)**
   - Changes status to PREMATURE_CLOSED
   - Sends SMS notification
   - Logs audit
   - Clears cache

9. **processMaturedFds()** (Scheduled)
   - Runs: Daily at midnight
   - Finds FDs with maturity_date <= today
   - Updates status to MATURED
   - Sends notifications

10. **getFdCountByUser(user)**
    - Queries: `countByUser(user)`
    - Returns: Long count

11. **getTotalActiveAmountByUser(user)**
    - Queries: Custom SQL SUM(principal_amount)
    - Returns: Double total

---

## 👤 CUSTOMER MODULE INTERNAL FUNCTIONS

### Service Layer Functions

#### **UserService**

1. **createUser(user, passwordEncoder)**
   - Encodes password with BCrypt
   - Saves user to database
   - Logs audit event
   - Clears cache
   - Returns: User object

2. **findByUsername(username)**
   - Queries: `findByUsername(username)`
   - Cached: 30 minutes
   - Returns: Optional<User>

3. **findByEmail(email)**
   - Queries: `findByEmail(email)`
   - Cached: 30 minutes
   - Returns: Optional<User>

4. **findById(id)**
   - Queries: `findById(id)`
   - Cached: 30 minutes
   - Returns: User or throws exception

5. **findByPhoneNumber(phoneNumber)**
   - Queries: `findByPhoneNumber(phoneNumber)`
   - Returns: Optional<User>

6. **updateUser(user)**
   - Updates user record
   - Logs audit with old/new values
   - Clears cache
   - Returns: Updated User

7. **deleteUser(userId)**
   - Deletes user
   - Logs audit
   - Clears cache

8. **existsByUsername(username)**
   - Checks uniqueness
   - Returns: boolean

9. **existsByEmail(email)**
   - Checks uniqueness
   - Returns: boolean

10. **loadUserByUsername(username)** (Spring Security)
    - Loads UserDetails for authentication
    - Returns: UserDetails with authorities

---

## 🔐 Security Functions

### **JwtUtil**

1. **generateToken(userDetails)**
   - Creates JWT token
   - Subject: username
   - Expiration: 2 hours
   - Signature: HMAC-SHA256
   - Returns: String token

2. **validateToken(token, userDetails)**
   - Verifies signature
   - Checks expiration
   - Validates username
   - Returns: boolean

3. **extractUsername(token)**
   - Parses token
   - Returns: String username

### **JwtAuthenticationFilter**

1. **doFilterInternal(request, response, chain)**
   - Extracts token from Authorization header
   - Validates token
   - Sets authentication in SecurityContext
   - Continues filter chain

---

## 📦 Batch Processing Functions

### **BatchProcessingService**

1. **processMaturedDeposits()**
   - Finds matured FDs
   - Updates status
   - Sends notifications
   - Returns: BatchProcessingResult

2. **processInterestAccrual()**
   - Calculates accrued interest
   - Updates records
   - Returns: BatchProcessingResult

3. **findFdsNearingMaturity(daysThreshold)**
   - Finds FDs maturing within X days
   - Returns: List<FixedDeposit>

4. **generateSummaryReport()**
   - Aggregates FD statistics
   - Returns: FdSummaryReport

---

## 💾 Cache Strategy

| Cache Name | TTL | Eviction Trigger |
|------------|-----|------------------|
| customers | 30 min | User create/update/delete |
| fixedDeposits | 15 min | FD create/close/update |
| products | 2 hours | Product changes |
| activeProducts | 1 hour | Product activation |
| reports | 30 min | Data changes |

---

## 🎯 Request Flow Example

### Create FD Request:
```
1. Client → POST /api/customer/fixed-deposits + JWT token
2. JwtAuthenticationFilter → Extract & validate token
3. CustomerController.createFixedDeposit() → Extract username
4. UserService.findByUsername() → Get User entity (cached)
5. FixedDepositService.createFixedDeposit() → Business logic
6. FixedDepositRepository.save() → Database INSERT
7. AuditService.logUserAction() → Audit log
8. SmsService.sendNotification() → SMS notification
9. @CacheEvict → Clear FD cache
10. Response → Return FD object
```

---

## 📊 Total Function Count

- **Customer Endpoints:** 15 functions
- **FD Service Functions:** 11 functions
- **User Service Functions:** 10 functions
- **Security Functions:** 4 functions
- **Batch Functions:** 4 functions
- **Total:** 44 functions

---

**All functions are tested, documented, and production-ready!** ✅
