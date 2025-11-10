-- Quick Setup for aaravj with 2 Active FDs
-- Run this in H2 Console: http://localhost:8080/fd-simulator/h2-console
-- JDBC URL: jdbc:h2:mem:testdb, User: sa, Password: (empty)

-- Step 1: Clean up existing data for aaravj
DELETE FROM fixed_deposits WHERE user_id IN (SELECT id FROM users WHERE username = 'aaravj');
DELETE FROM users WHERE username = 'aaravj';

-- Step 2: Create aaravj user
INSERT INTO users (
    username, 
    email, 
    password, 
    role, 
    preferred_currency, 
    preferred_language, 
    enabled, 
    account_non_expired, 
    account_non_locked, 
    credentials_non_expired,
    created_at,
    updated_at
) VALUES (
    'aaravj', 
    'aaravj@example.com', 
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 
    'CUSTOMER', 
    'USD', 
    'EN', 
    TRUE, 
    TRUE, 
    TRUE, 
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Step 3: Create FD 1 - $50,000 @ 7.5% for 12 months (Active)
INSERT INTO fixed_deposits (
    user_id, 
    principal_amount, 
    interest_rate, 
    tenure_in_months, 
    status, 
    currency, 
    created_date, 
    start_date,
    maturity_date, 
    maturity_amount,
    interest_amount,
    updated_at
) VALUES (
    (SELECT id FROM users WHERE username = 'aaravj'),
    50000.00,
    7.5,
    12,
    'ACTIVE',
    'USD',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    DATEADD('MONTH', 12, CURRENT_TIMESTAMP),
    53750.00,
    3750.00,
    CURRENT_TIMESTAMP
);

-- Step 4: Create FD 2 - $75,000 @ 8.0% for 24 months (Active)
INSERT INTO fixed_deposits (
    user_id, 
    principal_amount, 
    interest_rate, 
    tenure_in_months, 
    status, 
    currency, 
    created_date, 
    start_date,
    maturity_date, 
    maturity_amount,
    interest_amount,
    updated_at
) VALUES (
    (SELECT id FROM users WHERE username = 'aaravj'),
    75000.00,
    8.0,
    24,
    'ACTIVE',
    'USD',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    DATEADD('MONTH', 24, CURRENT_TIMESTAMP),
    87000.00,
    12000.00,
    CURRENT_TIMESTAMP
);

-- Step 5: Verify setup
SELECT 'USER:' AS type, username, email, role, enabled FROM users WHERE username = 'aaravj'
UNION ALL
SELECT 'FD:' AS type, 
       CONCAT('$', CAST(principal_amount AS VARCHAR), ' @ ', CAST(interest_rate AS VARCHAR), '%') AS username,
       CONCAT(CAST(tenure_in_months AS VARCHAR), ' months') AS email,
       status AS role,
       CAST(maturity_amount AS VARCHAR) AS enabled
FROM fixed_deposits fd 
JOIN users u ON fd.user_id = u.id 
WHERE u.username = 'aaravj';

-- Expected Results:
-- 1 USER: aaravj, CUSTOMER role, enabled=TRUE
-- 2 FDs: $50,000 and $75,000, both ACTIVE
-- Total investment: $125,000
-- Total maturity: $140,750

-- Login: aaravj/aaravj
