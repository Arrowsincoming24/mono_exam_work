# 🧪 Test It Yourself - CashCached FD Simulator

## ✅ Application is Running!

**Status:** Application is currently running on your machine  
**Database:** MySQL (fd_simulator) - Connected ✅  
**Port:** 8080

---

## 🌐 Access URLs

### Main Application
- **Home Page:** http://localhost:8080/fd-simulator/cashcached
- **Login Page:** http://localhost:8080/fd-simulator/login
- **Admin Dashboard:** http://localhost:8080/fd-simulator/admin/dashboard
- **Product Management:** http://localhost:8080/fd-simulator/admin/product-management

### API Documentation
- **Swagger UI:** http://localhost:8080/fd-simulator/swagger-ui/index.html

---

## 🔑 Login Credentials

### Admin Account
- **Username:** `admin`
- **Password:** `admin123`

### Test Customer (if needed)
- Register a new account at: http://localhost:8080/fd-simulator/register

---

## ✅ What to Test

### 1. Product Management
1. Go to: http://localhost:8080/fd-simulator/login
2. Login as admin (admin/admin123)
3. Click "Product Management" or go to: http://localhost:8080/fd-simulator/admin/product-management
4. **Test Create:** Click "Create New Product" button
   - Fill in the form
   - Click "Save Product"
   - ✅ Should see success message
5. **Test View:** See all products listed
6. **Test Update:** Click "Edit" on any product
   - Modify details
   - Click "Save Product"
   - ✅ Should see success message
7. **Test Delete:** Click "Delete" on any product
   - Confirm deletion
   - ✅ Product should be removed

### 2. User Management
1. From admin dashboard, click "User Management"
2. View all users (currently 5 users)
3. Can view, edit, or delete users

### 3. Time Travel
1. Go to: http://localhost:8080/fd-simulator/admin/time-travel
2. **Enable Time Travel:**
   - Select a future date
   - Click "Enable"
   - ✅ Should see confirmation
3. **Fast Forward:**
   - Enter number of days
   - Click "Fast Forward"
   - ✅ Should advance time
4. **Disable:**
   - Click "Disable Time Travel"
   - ✅ Should return to normal time

### 4. Batch Processing
1. Go to: http://localhost:8080/fd-simulator/admin/batch-processing
2. **View Summary Report:**
   - Click "Generate Summary"
   - ✅ Should show statistics
3. **Process Matured FDs:**
   - Click "Process Matured"
   - ✅ Should process any matured deposits
4. **View Nearing Maturity:**
   - Enter days (e.g., 30)
   - Click "Check"
   - ✅ Should show FDs nearing maturity

### 5. Dashboard & Statistics
1. Go to: http://localhost:8080/fd-simulator/admin/dashboard
2. View statistics:
   - Total Users: 5
   - Total Products: 13
   - Total FDs: 2
   - ✅ All stats should display

### 6. Customer Features
1. Logout and register as a new customer
2. Login with new credentials
3. **View Products:** See available FD products
4. **Create FD:** Select a product and create a fixed deposit
5. **View My FDs:** See your fixed deposits
6. **Use Calculator:** Calculate FD returns

---

## 🔧 API Testing (Optional)

### Using Swagger UI
1. Go to: http://localhost:8080/fd-simulator/swagger-ui/index.html
2. Click "Authorize" button
3. Login to get token
4. Test any endpoint directly

### Key Endpoints
- **Create Product:** `POST /api/admin/product-create`
- **Update Product:** `PUT /api/admin/product-update/{id}`
- **Delete Product:** `DELETE /api/admin/product-delete/{id}`
- **Time Travel Enable:** `POST /api/admin/time-travel/enable?date=YYYY-MM-DD`
- **Batch Summary:** `GET /api/admin/batch/summary-report`

---

## 📊 Current Database Status

**MySQL Database: fd_simulator**
- ✅ Products: 13
- ✅ Users: 5
- ✅ Fixed Deposits: 2
- ✅ All tables created and working

---

## 🐛 If Something Doesn't Work

### Check Application Status
```powershell
# Run this in PowerShell
.\check-db.ps1
```

### View Logs
The application logs are displayed in the terminal where it's running.

### Restart Application
```powershell
# Stop
taskkill /F /IM java.exe

# Start
java -jar target/fd-simulator-1.0.0.jar
```

### Run Full Test
```powershell
.\COMPREHENSIVE_TEST.ps1
```

---

## ✅ Expected Results

All features should work:
- ✅ Login/Registration
- ✅ Product CRUD operations
- ✅ User management
- ✅ Time travel
- ✅ Batch processing
- ✅ Dashboard statistics
- ✅ FD creation and management

---

## 📝 Notes

- **Database:** All data is persisted in MySQL
- **Session:** 2-minute timeout
- **Multi-language:** Supports EN, ES, FR, DE, HI, AR
- **Multi-currency:** Supports INR, USD, EUR, GBP, KWD

---

**Happy Testing! 🎉**

If everything works as expected, you have a fully functional FD Simulator with:
- Complete product management
- Time travel capabilities
- Batch processing
- User management
- And much more!
