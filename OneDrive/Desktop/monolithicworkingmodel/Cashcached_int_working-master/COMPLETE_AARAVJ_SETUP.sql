-- COMPLETE SETUP FOR AARAVJ USER
-- Copy and paste ALL of this into H2 Console and run

-- Step 1: Clean up existing data
DELETE FROM fixed_deposits WHERE user_id IN (SELECT id FROM users WHERE username = 'aaravj');
DELETE FROM users WHERE username = 'aaravj';

-- Step 2: Create aaravj user
-- Username: aaravj, Password: aaravj
INSERT INTO users (username, email, password, role, preferred_currency, preferred_language, enabled, account_non_expired, account_non_locked, credentials_non_expired)
VALUES ('aaravj', 'aaravj@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CUSTOMER', 'USD', 'EN', TRUE, TRUE, TRUE, TRUE);

-- Step 3: Get or create a default product (if products exist)
-- If no products exist, we'll create FDs without product_id

-- Step 4: Create FD 1 - $50,000 @ 7.5% for 12 months
INSERT INTO fixed_deposits (
    user_id, 
    principal_amount, 
    interest_rate, 
    tenure_in_months, 
    status, 
    currency, 
    created_date, 
    maturity_date, 
    maturity_amount,
    interest_amount,
    start_date
)
VALUES (
    (SELECT id FROM users WHERE username = 'aaravj'),
    50000.00,
    7.5,
    12,
    'ACTIVE',
    'USD',
    CURRENT_TIMESTAMP,
    DATEADD('MONTH', 12, CURRENT_TIMESTAMP),
    53750.00,
    3750.00,
    CURRENT_TIMESTAMP
);

-- Step 5: Create FD 2 - $75,000 @ 8.0% for 24 months
INSERT INTO fixed_deposits (
    user_id, 
    principal_amount, 
    interest_rate, 
    tenure_in_months, 
    status, 
    currency, 
    created_date, 
    maturity_date, 
    maturity_amount,
    interest_amount,
    start_date
)
VALUES (
    (SELECT id FROM users WHERE username = 'aaravj'),
    75000.00,
    8.0,
    24,
    'ACTIVE',
    'USD',
    CURRENT_TIMESTAMP,
    DATEADD('MONTH', 24, CURRENT_TIMESTAMP),
    87000.00,
    12000.00,
    CURRENT_TIMESTAMP
);

-- Step 6: Verify everything was created
SELECT 'USER CHECK' AS check_type, id, username, email, role, enabled FROM users WHERE username = 'aaravj';

SELECT 'FD CHECK' AS check_type, 
       fd.id, 
       fd.principal_amount, 
       fd.interest_rate, 
       fd.tenure_in_months, 
       fd.status, 
       fd.currency,
       u.username 
FROM fixed_deposits fd 
JOIN users u ON fd.user_id = u.id 
WHERE u.username = 'aaravj';

-- You should see:
-- 1 user row with username = aaravj
-- 2 FD rows with amounts $50,000 and $75,000
