# Fix aaravj Account - Step by Step

## 🔧 **Problem**
- aaravj user exists but no FDs showing
- Cannot create FDs
- Language switching not working

## ✅ **Solution**

### **Step 1: Clear and Recreate User**

1. **Open H2 Console**:
   - Go to: `http://localhost:8080/fd-simulator/h2-console`
   - **JDBC URL**: `jdbc:h2:mem:testdb`
   - **Username**: `sa`
   - **Password**: (leave empty)
   - Click "Connect"

2. **Run This SQL** (copy-paste all at once):
```sql
-- Delete existing data
DELETE FROM fixed_deposits WHERE user_id IN (SELECT id FROM users WHERE username = 'aaravj');
DELETE FROM users WHERE username = 'aaravj';

-- Create user
INSERT INTO users (username, email, password, role, preferred_currency, preferred_language, enabled, account_non_expired, account_non_locked, credentials_non_expired)
VALUES ('aaravj', 'aaravj@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CUSTOMER', 'USD', 'EN', TRUE, TRUE, TRUE, TRUE);

-- Create FD 1
INSERT INTO fixed_deposits (user_id, principal_amount, interest_rate, tenure_in_months, status, currency, created_date, maturity_date, maturity_amount)
VALUES (
    (SELECT id FROM users WHERE username = 'aaravj'),
    50000.00,
    7.5,
    12,
    'ACTIVE',
    'USD',
    CURRENT_DATE,
    DATEADD('MONTH', 12, CURRENT_DATE),
    53750.00
);

-- Create FD 2
INSERT INTO fixed_deposits (user_id, principal_amount, interest_rate, tenure_in_months, status, currency, created_date, maturity_date, maturity_amount)
VALUES (
    (SELECT id FROM users WHERE username = 'aaravj'),
    75000.00,
    8.0,
    24,
    'ACTIVE',
    'USD',
    CURRENT_DATE,
    DATEADD('MONTH', 24, CURRENT_DATE),
    87000.00
);

-- Verify
SELECT * FROM users WHERE username = 'aaravj';
SELECT fd.* FROM fixed_deposits fd JOIN users u ON fd.user_id = u.id WHERE u.username = 'aaravj';
```

3. **Check Results**:
   - You should see 1 user row
   - You should see 2 FD rows

---

### **Step 2: Logout and Login Again**

1. **Clear Browser Data**:
   - Press `Ctrl + Shift + Delete`
   - Clear "Cookies and site data"
   - Clear "Cached images and files"
   - Click "Clear data"

2. **Close Browser Tab**

3. **Open Fresh Tab**:
   - Go to: `http://localhost:8080/fd-simulator/login`

4. **Login**:
   - Username: `aaravj`
   - Password: `aaravj`
   - Click "Login"

---

### **Step 3: Verify Everything Works**

After login, you should see:

✅ **Dashboard shows**:
- Total FDs: 2
- Active FDs: 2
- Total Amount: $125,000

✅ **My Fixed Deposits section shows**:
- FD 1: $50,000 @ 7.5% for 12 months
- FD 2: $75,000 @ 8.0% for 24 months

✅ **Language selector** (top-right):
- Click dropdown
- Select 日本語
- UI should change to Japanese

✅ **Currency selector** (top-right):
- Click dropdown
- Select INR
- Amounts should change to ₹

✅ **Create FD**:
- Click "Create FD" button
- Fill form
- Submit
- Should work!

---

## 🐛 **If Still Not Working**

### **Check 1: Verify User in Database**
```sql
SELECT id, username, email, role, enabled FROM users WHERE username = 'aaravj';
```
Should return 1 row with enabled = TRUE

### **Check 2: Verify FDs in Database**
```sql
SELECT fd.id, fd.principal_amount, fd.status, u.username 
FROM fixed_deposits fd 
JOIN users u ON fd.user_id = u.id 
WHERE u.username = 'aaravj';
```
Should return 2 rows

### **Check 3: Check Browser Console**
- Press F12
- Go to "Console" tab
- Look for errors (red text)
- Share any errors you see

### **Check 4: Check Network Tab**
- Press F12
- Go to "Network" tab
- Reload page
- Look for failed requests (red)
- Check `/api/customer/fixed-deposits` request

---

## 🚀 **Quick Fix Commands**

If you need to start fresh:

```sql
-- Complete reset
DELETE FROM fixed_deposits WHERE user_id IN (SELECT id FROM users WHERE username = 'aaravj');
DELETE FROM users WHERE username = 'aaravj';

-- Then run the create_aaravj_user.sql script again
```

---

## ✅ **Expected Result**

After following all steps:
- ✅ Login works
- ✅ 2 FDs visible
- ✅ Language switching works
- ✅ Currency switching works
- ✅ Can create new FDs

**If this doesn't work, there may be a deeper issue with authentication or the backend API.**
