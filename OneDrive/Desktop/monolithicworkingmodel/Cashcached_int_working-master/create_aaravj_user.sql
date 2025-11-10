-- Create aaravj user with 2 Fixed Deposits
-- Run this in H2 Console: http://localhost:8080/fd-simulator/h2-console

-- First, delete existing aaravj user and FDs if any
DELETE FROM fixed_deposits WHERE user_id IN (SELECT id FROM users WHERE username = 'aaravj');
DELETE FROM users WHERE username = 'aaravj';

-- 1. Create user 'aaravj'
-- Password: aaravj (BCrypt hash below)
INSERT INTO users (username, email, password, role, preferred_currency, preferred_language, enabled, account_non_expired, account_non_locked, credentials_non_expired)
VALUES ('aaravj', 'aaravj@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CUSTOMER', 'USD', 'EN', TRUE, TRUE, TRUE, TRUE);

-- 2. Create first FD for aaravj (50,000 USD @ 7.5% for 12 months)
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

-- 3. Create second FD for aaravj (75,000 USD @ 8.0% for 24 months)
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

-- 4. Verify the data
SELECT 'User created:' AS info, username, email, role FROM users WHERE username = 'aaravj';
SELECT 'FDs created:' AS info, principal_amount, interest_rate, tenure_in_months, status, maturity_date 
FROM fixed_deposits fd
JOIN users u ON fd.user_id = u.id
WHERE u.username = 'aaravj';

-- Login credentials for aaravj:
-- Username: aaravj
-- Password: aaravj
-- (Password is BCrypt hashed above)
