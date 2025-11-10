-- Complete Setup for aaravj User with 2 Active FDs
-- Run this in H2 Console: http://localhost:8080/fd-simulator/h2-console

-- Step 1: Clean up existing data
DELETE FROM fixed_deposits WHERE user_id IN (SELECT id FROM users WHERE username = 'aaravj');
DELETE FROM users WHERE username = 'aaravj';

-- Step 2: Create aaravj user
-- Username: aaravj, Password: aaravj (BCrypt hash)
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

-- Step 5: Verification queries
SELECT 'USER CREATED:' AS info, id, username, email, role, enabled, preferred_currency, preferred_language 
FROM users WHERE username = 'aaravj';

SELECT 'FDS CREATED:' AS info, 
       fd.id, 
       fd.principal_amount, 
       fd.interest_rate, 
       fd.tenure_in_months, 
       fd.status, 
       fd.currency,
       fd.maturity_amount,
       fd.maturity_date,
       u.username 
FROM fixed_deposits fd 
JOIN users u ON fd.user_id = u.id 
WHERE u.username = 'aaravj'
ORDER BY fd.principal_amount;

-- Expected Results:
-- 1 user: aaravj with CUSTOMER role, enabled=TRUE
-- 2 FDs: $50,000 and $75,000, both ACTIVE status
-- Total investment: $125,000
-- Total maturity value: $140,750

-- Login credentials:
-- Username: aaravj
-- Password: aaravj
