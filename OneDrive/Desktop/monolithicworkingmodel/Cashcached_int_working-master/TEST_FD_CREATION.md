# Testing FD Creation - Troubleshooting Guide

## Issue: Create FD throws an error on customer dashboard

---

## Step 1: Test Login First

### Using Browser Console:
1. Open: `http://localhost:8080/fd-simulator/login`
2. Login with: `admin` / `admin123`
3. Open Developer Tools (F12)
4. Go to Console tab
5. Check if token is stored:
```javascript
console.log('Token:', localStorage.getItem('token'));
console.log('Role:', localStorage.getItem('userRole'));
console.log('Username:', localStorage.getItem('username'));
```

**Expected Output:**
```
Token: eyJhbGciOiJIUzI1NiJ9... (long string)
Role: ADMIN
Username: admin
```

---

## Step 2: Test FD Creation API Directly

### Using Swagger UI:
1. Open: `http://localhost:8080/fd-simulator/swagger-ui/index.html`
2. Find: `customer-controller` → `POST /api/customer/fixed-deposits`
3. Click "Try it out"
4. Click "Authorize" button (top right)
5. Enter: `Bearer YOUR_TOKEN_HERE` (paste token from localStorage)
6. Click "Authorize"
7. In the request body, enter:
```json
{
  "principalAmount": 100000,
  "interestRate": 7.5,
  "tenureInMonths": 12,
  "currency": "INR"
}
```
8. Click "Execute"

**Expected Response (200 OK):**
```json
{
  "id": 1,
  "principalAmount": 100000,
  "interestRate": 7.5,
  "tenureInMonths": 12,
  "maturityAmount": 107500,
  "interestAmount": 7500,
  "status": "ACTIVE",
  "currency": "INR",
  "startDate": "2025-11-09",
  "maturityDate": "2026-11-09"
}
```

---

## Step 3: Check Browser Console for Errors

### On Customer Dashboard:
1. Go to: `http://localhost:8080/fd-simulator/customer/dashboard`
2. Open Developer Tools (F12)
3. Go to Console tab
4. Click "Create FD" button
5. Fill in the form
6. Click "Create" button
7. **Check console for errors**

### Common Errors:

#### Error 1: "Authentication failed"
**Cause:** No token in localStorage
**Solution:**
```javascript
// Manually set token in console
localStorage.setItem('token', 'YOUR_TOKEN_FROM_LOGIN');
localStorage.setItem('userRole', 'CUSTOMER');
localStorage.setItem('username', 'admin');
location.reload();
```

#### Error 2: "401 Unauthorized"
**Cause:** Token expired or invalid
**Solution:** Login again to get fresh token

#### Error 3: "500 Internal Server Error"
**Cause:** Backend error (check server logs)
**Solution:** Check application logs in terminal

#### Error 4: "Network Error" or "Failed to fetch"
**Cause:** API endpoint incorrect or CORS issue
**Solution:** Verify API_BASE is set correctly

---

## Step 4: Check Network Tab

### In Developer Tools:
1. Go to "Network" tab
2. Click "Create FD"
3. Look for the request to `/api/customer/fixed-deposits`
4. Click on the request
5. Check:
   - **Request URL:** Should be `http://localhost:8080/fd-simulator/api/customer/fixed-deposits`
   - **Request Method:** Should be `POST`
   - **Request Headers:** Should include `Authorization: Bearer ...`
   - **Request Payload:** Should have principalAmount, interestRate, etc.
   - **Response Status:** Should be `200 OK`
   - **Response Body:** Should have FD details

---

## Step 5: Verify API Endpoint in Code

### Check customer-modern.html:
```javascript
// Around line 863
const response = await fetch(`${API_BASE}/fixed-deposits`, {
    method: 'POST',
    headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({
        principalAmount: parseFloat(amount),
        interestRate: 7.5,
        tenureInMonths: parseInt(tenureMonths),
        currency: 'INR'
    })
});
```

### Verify API_BASE:
```javascript
// Should be defined at top of script
const API_BASE = '/fd-simulator/api/customer';
```

---

## Step 6: Quick Fix - Manual Test

### Test in Browser Console:
```javascript
// 1. Get token
const token = localStorage.getItem('token');
console.log('Token:', token);

// 2. Test API call
fetch('http://localhost:8080/fd-simulator/api/customer/fixed-deposits', {
    method: 'POST',
    headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({
        principalAmount: 100000,
        interestRate: 7.5,
        tenureInMonths: 12,
        currency: 'INR'
    })
})
.then(response => {
    console.log('Status:', response.status);
    return response.json();
})
.then(data => {
    console.log('Success:', data);
})
.catch(error => {
    console.error('Error:', error);
});
```

---

## Step 7: Check Server Logs

### In Terminal where app is running:
Look for errors like:
- `NullPointerException`
- `Authentication failed`
- `User not found`
- `Product not found`

---

## Common Solutions:

### Solution 1: Token Not Set
```javascript
// After login, check if token is stored
if (!localStorage.getItem('token')) {
    alert('Please login first');
    window.location.href = '/fd-simulator/login';
}
```

### Solution 2: Wrong API Endpoint
Check if using correct endpoint:
- ✅ Correct: `/api/customer/fixed-deposits`
- ❌ Wrong: `/api/fixed-deposits`
- ❌ Wrong: `/customer/fixed-deposits`

### Solution 3: Missing Product
FD creation might need a product. Check if products exist:
```javascript
fetch('http://localhost:8080/fd-simulator/api/admin/products', {
    headers: { 'Authorization': `Bearer ${token}` }
})
.then(r => r.json())
.then(products => console.log('Products:', products));
```

---

## Expected Working Flow:

1. User logs in → Token stored in localStorage
2. User goes to dashboard → Token verified
3. User clicks "Create FD" → Modal opens
4. User fills form (amount, tenure)
5. User clicks "Create" → API call with token
6. Backend validates token → Gets user from token
7. Backend creates FD → Links to user
8. Backend returns FD data → Success message shown
9. Dashboard refreshes → New FD appears in list

---

## If Still Not Working:

### Provide These Details:
1. **Error message** from browser console
2. **Network request details** (URL, status code, response)
3. **Server logs** from terminal
4. **Token value** (first 20 characters)
5. **Which dashboard** you're using (customer-modern.html or customer-dashboard.html)

---

## Quick Debug Commands:

```javascript
// Run these in browser console
console.log('=== DEBUG INFO ===');
console.log('Token exists:', !!localStorage.getItem('token'));
console.log('Token length:', localStorage.getItem('token')?.length);
console.log('User role:', localStorage.getItem('userRole'));
console.log('Current URL:', window.location.href);
console.log('API Base:', typeof API_BASE !== 'undefined' ? API_BASE : 'NOT DEFINED');
```

---

**Run these tests and let me know what error you see!**
