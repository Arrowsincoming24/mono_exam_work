# Complete Testing & Deployment Guide

## 🎯 **Overview**

This guide covers:
1. ✅ JUnit Testing
2. ✅ Regression Testing
3. ✅ Redis Caching
4. ✅ Complete Deployment
5. ✅ aaravj User Setup

---

## 📋 **Part 1: Run All Tests**

### **Step 1: Run JUnit Tests**
```bash
cd c:\Users\Aarav\OneDrive\Desktop\monolithicworkingmodel\Cashcached_int_working-master
mvn test
```

**Expected Output**:
```
[INFO] Tests run: 15, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

**Tests Included**:
- ✅ `FixedDepositServiceTest` - 15 unit tests
- ✅ `RegressionTests` - 12 regression tests
- ✅ Interest calculation tests
- ✅ FD creation tests
- ✅ Status update tests
- ✅ Multi-currency tests
- ✅ Edge case tests

### **Step 2: Run Specific Test Class**
```bash
# Run only FixedDepositServiceTest
mvn test -Dtest=FixedDepositServiceTest

# Run only RegressionTests
mvn test -Dtest=RegressionTests
```

### **Step 3: View Test Report**
After running tests, open:
```
target/surefire-reports/index.html
```

---

## 🔴 **Part 2: Redis Caching Setup**

### **Option A: Use In-Memory Cache (Default - No Redis Required)**

**Current Configuration** (application.yml):
```yaml
spring:
  data:
    redis:
      enabled: false  # Uses in-memory cache
```

**Features**:
- ✅ Works without Redis installation
- ✅ Automatic fallback
- ✅ Good for development
- ✅ Already configured

**No action needed - it's already working!**

---

### **Option B: Enable Redis Cache (Optional)**

**Step 1: Install Redis**

**Windows**:
1. Download: https://github.com/microsoftarchive/redis/releases
2. Extract and run `redis-server.exe`
3. Default port: 6379

**Or use Docker**:
```bash
docker run -d -p 6379:6379 redis:latest
```

**Step 2: Update application.yml**
```yaml
spring:
  data:
    redis:
      enabled: true  # Enable Redis
      host: localhost
      port: 6379
```

**Step 3: Restart Application**
```bash
mvn spring-boot:run
```

**Verify Redis is Working**:
```bash
# Connect to Redis CLI
redis-cli

# Check keys
KEYS *

# Should see cached data like:
# fixedDeposits::*
# products::*
# customers::*
```

---

## 🚀 **Part 3: Complete Application Deployment**

### **Step 1: Clean Build**
```bash
mvn clean install
```

### **Step 2: Run Application**
```bash
mvn spring-boot:run
```

**Wait for**:
```
Started FdSimulatorApplication in X.XXX seconds
```

### **Step 3: Verify Application is Running**
Open browser:
- Main: http://localhost:8080/fd-simulator
- H2 Console: http://localhost:8080/fd-simulator/h2-console
- Swagger: http://localhost:8080/fd-simulator/swagger-ui/index.html

---

## 👤 **Part 4: Setup aaravj User**

### **Step 1: Open H2 Console**
1. URL: `http://localhost:8080/fd-simulator/h2-console`
2. JDBC URL: `jdbc:h2:mem:testdb`
3. Username: `sa`
4. Password: (empty)
5. Click "Connect"

### **Step 2: Run Setup SQL**
Copy and paste from `COMPLETE_AARAVJ_SETUP.sql`:

```sql
-- Delete existing
DELETE FROM fixed_deposits WHERE user_id IN (SELECT id FROM users WHERE username = 'aaravj');
DELETE FROM users WHERE username = 'aaravj';

-- Create user (password: aaravj)
INSERT INTO users (username, email, password, role, preferred_currency, preferred_language, enabled, account_non_expired, account_non_locked, credentials_non_expired)
VALUES ('aaravj', 'aaravj@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CUSTOMER', 'USD', 'EN', TRUE, TRUE, TRUE, TRUE);

-- Create FD 1
INSERT INTO fixed_deposits (user_id, principal_amount, interest_rate, tenure_in_months, status, currency, created_date, maturity_date, maturity_amount, interest_amount, start_date)
VALUES ((SELECT id FROM users WHERE username = 'aaravj'), 50000.00, 7.5, 12, 'ACTIVE', 'USD', CURRENT_TIMESTAMP, DATEADD('MONTH', 12, CURRENT_TIMESTAMP), 53750.00, 3750.00, CURRENT_TIMESTAMP);

-- Create FD 2
INSERT INTO fixed_deposits (user_id, principal_amount, interest_rate, tenure_in_months, status, currency, created_date, maturity_date, maturity_amount, interest_amount, start_date)
VALUES ((SELECT id FROM users WHERE username = 'aaravj'), 75000.00, 8.0, 24, 'ACTIVE', 'USD', CURRENT_TIMESTAMP, DATEADD('MONTH', 24, CURRENT_TIMESTAMP), 87000.00, 12000.00, CURRENT_TIMESTAMP);

-- Verify
SELECT * FROM users WHERE username = 'aaravj';
SELECT * FROM fixed_deposits WHERE user_id IN (SELECT id FROM users WHERE username = 'aaravj');
```

### **Step 3: Clear Browser & Login**
1. Close all browser tabs
2. Press `Ctrl + Shift + Delete`
3. Clear "All time" - Cookies and Cache
4. Open: `http://localhost:8080/fd-simulator/login`
5. Username: `aaravj`
6. Password: `aaravj`

---

## ✅ **Part 5: Verification Checklist**

### **Backend Tests**:
- [ ] Run `mvn test` - All tests pass
- [ ] Check test report - 0 failures
- [ ] Regression tests pass
- [ ] Unit tests pass

### **Redis Caching**:
- [ ] In-memory cache working (default)
- [ ] OR Redis cache working (if enabled)
- [ ] Cache keys visible in Redis (if using Redis)
- [ ] Performance improved with caching

### **Application Running**:
- [ ] Application starts without errors
- [ ] H2 Console accessible
- [ ] Swagger UI accessible
- [ ] Login page loads

### **aaravj User**:
- [ ] User created in database
- [ ] 2 FDs created
- [ ] Can login with aaravj/aaravj
- [ ] Dashboard shows 2 FDs
- [ ] Total amount: $125,000
- [ ] Language selector visible
- [ ] Currency selector visible
- [ ] Can create new FDs

### **Admin Features**:
- [ ] Admin dashboard accessible
- [ ] Time Travel link visible
- [ ] Batch Processing link visible
- [ ] ER Diagram link visible
- [ ] All features working

---

## 📊 **Part 6: Test Coverage**

### **Unit Tests (FixedDepositServiceTest)**:
1. ✅ FD Creation
2. ✅ Interest Calculation (Simple)
3. ✅ Interest Calculation (6 months)
4. ✅ Maturity Amount Calculation
5. ✅ Get FDs by User
6. ✅ Get FDs by Status
7. ✅ Get FD by ID
8. ✅ FD Not Found Exception
9. ✅ Update FD Status
10. ✅ Close FD
11. ✅ Get FD Count
12. ✅ Get Total Amount
13. ✅ Null Total Amount
14. ✅ Zero Interest Rate
15. ✅ Three Months Interest

### **Regression Tests (RegressionTests)**:
1. ✅ User Registration & Login
2. ✅ FD Creation with Valid Data
3. ✅ Interest Calculation Accuracy
4. ✅ Maturity Amount Calculation
5. ✅ Retrieve User's FDs
6. ✅ FD Status Update
7. ✅ Multi-Currency Support (USD, INR, KWD, JPY)
8. ✅ Language Preference (EN, JA)
9. ✅ FD Count and Total Amount
10. ✅ Edge Case - Zero Interest Rate
11. ✅ Edge Case - Minimum Principal
12. ✅ Data Consistency Check

**Total: 27 Tests**

---

## 🔧 **Part 7: Troubleshooting**

### **If Tests Fail**:
```bash
# Clean and rebuild
mvn clean install

# Run tests with verbose output
mvn test -X

# Check specific test
mvn test -Dtest=FixedDepositServiceTest#testCreateFixedDeposit_Success
```

### **If Redis Connection Fails**:
```bash
# Check if Redis is running
redis-cli ping
# Should return: PONG

# If not, start Redis
redis-server

# Or disable Redis in application.yml
spring.data.redis.enabled: false
```

### **If Application Won't Start**:
```bash
# Kill existing Java processes
taskkill /F /IM java.exe

# Clean and restart
mvn clean spring-boot:run
```

### **If aaravj Login Fails**:
```sql
-- Check user exists
SELECT * FROM users WHERE username = 'aaravj';

-- Check password hash
SELECT username, password FROM users WHERE username = 'aaravj';
-- Should be: $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy

-- Recreate user
DELETE FROM fixed_deposits WHERE user_id IN (SELECT id FROM users WHERE username = 'aaravj');
DELETE FROM users WHERE username = 'aaravj';
-- Then run insert statements again
```

---

## 🎉 **Part 8: Success Criteria**

### **All Green When**:
1. ✅ `mvn test` shows BUILD SUCCESS
2. ✅ All 27 tests pass
3. ✅ Application starts without errors
4. ✅ aaravj user can login
5. ✅ Dashboard shows 2 FDs
6. ✅ Language/Currency selectors work
7. ✅ Can create new FDs
8. ✅ Admin features accessible
9. ✅ Caching is working (in-memory or Redis)
10. ✅ No errors in console

---

## 📝 **Quick Commands Summary**

```bash
# Run all tests
mvn test

# Clean build
mvn clean install

# Start application
mvn spring-boot:run

# Run specific test
mvn test -Dtest=RegressionTests

# Package for deployment
mvn clean package

# Run packaged JAR
java -jar target/fd-simulator-1.0.0.jar
```

---

## 🚀 **Ready for Presentation!**

When all checkboxes are ✅:
- Application is fully tested
- Redis caching is configured
- aaravj user is set up
- All features are working
- You're ready to present!

**Everything should work flawlessly! 🎯**
