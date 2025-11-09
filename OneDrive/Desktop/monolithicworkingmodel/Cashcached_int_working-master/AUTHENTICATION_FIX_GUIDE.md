# Customer Dashboard Authentication Fix

## 🐛 Current Problem

**Issue:** Customer dashboard shows "Authentication failed. Please login again" immediately

**Root Cause:** 
1. Customer dashboard page (`/customer/dashboard`) is accessible without authentication
2. Page expects JWT token in `localStorage` but token doesn't exist
3. No login flow before accessing dashboard

---

## ✅ How to Access Customer Dashboard Properly

### Method 1: Using Swagger UI (Current Working Method)

1. **Go to Swagger UI:**
   ```
   http://localhost:8080/fd-simulator/swagger-ui/index.html
   ```

2. **Login:**
   - Find `auth-controller` section
   - Expand `POST /api/auth/login`
   - Click "Try it out"
   - Enter credentials:
     ```json
     {
       "username": "customer1",
       "password": "password123"
     }
     ```
   - Click "Execute"
   - **Copy the JWT token** from response

3. **Open Browser Console:**
   - Press F12
   - Go to Console tab
   - Run this command:
     ```javascript
     localStorage.setItem('token', 'YOUR_JWT_TOKEN_HERE');
     localStorage.setItem('userRole', 'CUSTOMER');
     localStorage.setItem('username', 'customer1');
     ```

4. **Access Dashboard:**
   ```
   http://localhost:8080/fd-simulator/customer/dashboard
   ```

5. **Now you can create FDs!**

---

### Method 2: Using API Directly

```powershell
# Login and get token
$response = Invoke-RestMethod -Uri "http://localhost:8080/fd-simulator/api/auth/login" `
    -Method POST `
    -ContentType "application/json" `
    -Body '{"username":"customer1","password":"password123"}'

$token = $response.token
Write-Host "Token: $token"

# Now use this token in browser localStorage (see Method 1, step 3)
```

---

## 🔧 Permanent Fix Needed

### Option A: Create Dedicated Login Page (Recommended)

Need to create: `login.html` with:
- Username/password fields
- Bank logo placeholder
- Language selector
- Decimal format selector
- "Remember me" checkbox
- On successful login:
  - Store token in localStorage
  - Redirect to appropriate dashboard (admin/customer)

### Option B: Add Authentication to Dashboard Route

Modify `WebController.java` to:
1. Check if user is authenticated
2. If not, redirect to login page
3. If yes, serve dashboard with token

---

## 📝 Quick Test Users

### Admin User
```json
{
  "username": "admin",
  "password": "admin123"
}
```

### Customer Users (if they exist)
```json
{
  "username": "customer1",
  "password": "password123"
}
```

**Note:** If customer users don't exist, create them via:
```
POST /api/auth/register
{
  "username": "customer1",
  "password": "password123",
  "email": "customer1@example.com",
  "phoneNumber": "+1234567890",
  "role": "CUSTOMER"
}
```

---

## 🎯 Why FD Creation Fails

1. **No Token:** Dashboard loads without JWT token
2. **API Calls Fail:** All `/api/customer/*` endpoints require authentication
3. **401 Unauthorized:** Server returns 401, triggers "Please login again" alert

---

## ✅ Verification Steps

After setting token in localStorage:

1. **Check Token Exists:**
   ```javascript
   console.log(localStorage.getItem('token'));
   // Should show your JWT token
   ```

2. **Check Token is Valid:**
   ```javascript
   // Token should be a long string like:
   // eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
   ```

3. **Test API Call:**
   ```javascript
   fetch('/fd-simulator/api/customer/dashboard/stats', {
     headers: {
       'Authorization': 'Bearer ' + localStorage.getItem('token')
     }
   })
   .then(r => r.json())
   .then(d => console.log('Success:', d))
   .catch(e => console.error('Error:', e));
   ```

---

## 🚀 Next Steps to Implement

### Priority 1: Create Login Page
- [ ] Design login UI with bank branding
- [ ] Add language selector (EN, JA, etc.)
- [ ] Add decimal format selector (2 or 3 decimals)
- [ ] Implement login logic
- [ ] Store token in localStorage
- [ ] Redirect to dashboard

### Priority 2: Add Route Guards
- [ ] Protect `/customer/dashboard` route
- [ ] Protect `/admin/dashboard` route
- [ ] Redirect unauthenticated users to login

### Priority 3: Token Refresh
- [ ] Implement token refresh mechanism
- [ ] Auto-refresh before expiration
- [ ] Handle token expiration gracefully

---

## 📊 Current Authentication Flow

```
User → Swagger UI → Login API → Get Token → Manual localStorage → Dashboard
```

## 🎯 Desired Authentication Flow

```
User → Login Page → Login API → Auto Store Token → Redirect to Dashboard
```

---

## 💡 Temporary Workaround

**For immediate testing:**

1. Open Swagger: `http://localhost:8080/fd-simulator/swagger-ui/index.html`
2. Login via `/api/auth/login`
3. Copy token
4. Open dashboard: `http://localhost:8080/fd-simulator/customer/dashboard`
5. Press F12, go to Console
6. Run:
   ```javascript
   localStorage.setItem('token', 'PASTE_TOKEN_HERE');
   localStorage.setItem('userRole', 'CUSTOMER');
   localStorage.setItem('username', 'customer1');
   location.reload();
   ```
7. Dashboard should now work!

---

## 🔍 Debugging

If still not working:

1. **Check Token in Console:**
   ```javascript
   console.log('Token:', localStorage.getItem('token'));
   console.log('Role:', localStorage.getItem('userRole'));
   ```

2. **Check Network Tab:**
   - Open F12 → Network
   - Try creating FD
   - Look for failed requests
   - Check if Authorization header is present

3. **Check Token Expiration:**
   - Token lasts 2 hours
   - If older, get new token

4. **Check Server Logs:**
   - Look for authentication errors
   - Check JWT validation logs

---

## ✅ Summary

**Current Status:**
- ❌ No dedicated login page
- ❌ Dashboard accessible without auth
- ❌ No automatic token storage
- ✅ JWT authentication works via API
- ✅ Token lasts 2 hours

**To Fix:**
1. Create proper login page
2. Add route guards
3. Implement automatic token storage
4. Add token refresh mechanism

**Temporary Solution:**
- Use Swagger to login
- Manually set token in localStorage
- Then access dashboard

---

**See `DELIVERABLES_CHECKLIST.md` for complete status of all requirements.**
