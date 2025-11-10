# Complete Setup Guide - aaravj User & Admin Features

## 🎯 **Part 1: Fix aaravj User Account**

### **Step 1: Open H2 Console**
1. Go to: `http://localhost:8080/fd-simulator/h2-console`
2. Enter connection details:
   - **JDBC URL**: `jdbc:h2:mem:testdb`
   - **User Name**: `sa`
   - **Password**: (leave empty)
3. Click **"Connect"**

### **Step 2: Run Complete Setup SQL**
1. Open file: `COMPLETE_AARAVJ_SETUP.sql`
2. **Copy ALL the SQL** (Ctrl+A, Ctrl+C)
3. **Paste in H2 Console** (Ctrl+V)
4. Click **"Run"** button

### **Step 3: Verify Data Created**
You should see at bottom:
- **USER CHECK**: 1 row with username = aaravj
- **FD CHECK**: 2 rows with $50,000 and $75,000

### **Step 4: Clear Browser & Login**
1. **Close ALL browser tabs**
2. **Clear browser data**:
   - Press `Ctrl + Shift + Delete`
   - Select "All time"
   - Check: Cookies, Cache
   - Click "Clear data"
3. **Open new browser**
4. Go to: `http://localhost:8080/fd-simulator/login`
5. Login:
   - Username: `aaravj`
   - Password: `aaravj`

### **Step 5: Verify Dashboard Works**
After login, you should see:
- ✅ **Total FDs**: 2
- ✅ **Active FDs**: 2  
- ✅ **Total Amount**: $125,000
- ✅ **My Fixed Deposits** section shows 2 FDs
- ✅ **Language selector** visible (top-right)
- ✅ **Currency selector** visible (top-right)

---

## 🎯 **Part 2: Admin Dashboard Features**

### **Admin Sidebar Now Has**:
1. ✅ **Dashboard** - Main overview
2. ✅ **Products** - FD product management
3. ✅ **Users** - User management
4. ✅ **Fixed Deposits** - All FDs
5. ✅ **Analytics** - Charts and stats
6. ✅ **Reports** - Generate reports
7. ✅ **Time Travel** - Date simulation ⭐ NEW POSITION
8. ✅ **Batch Processing** - Automated tasks ⭐ NEW
9. ✅ **ER Diagram** - Database schema ⭐ NEW
10. ✅ **API Docs** - Swagger UI

### **How to Access Each Feature**:

#### **Time Travel**
- Click "Time Travel" in sidebar
- URL: `/fd-simulator/admin/time-travel`
- Features:
  - Set simulation date
  - Fast-forward time
  - Test maturity scenarios

#### **Batch Processing**
- Click "Batch Processing" in sidebar
- URL: `/fd-simulator/admin/batch-processing`
- Features:
  - Process matured FDs
  - Calculate interest
  - Generate reports
  - View processing logs

#### **ER Diagram**
- Click "ER Diagram" in sidebar
- Opens in **new window**
- Shows complete database schema
- Includes all tables and relationships

---

## 🔧 **Part 3: Troubleshooting**

### **If FDs Still Don't Show**:

1. **Check Database**:
```sql
-- Run in H2 Console
SELECT * FROM users WHERE username = 'aaravj';
SELECT * FROM fixed_deposits WHERE user_id IN (SELECT id FROM users WHERE username = 'aaravj');
```

2. **Check Browser Console** (F12):
   - Look for red errors
   - Check Network tab for failed API calls
   - Look for `/api/customer/fixed-deposits` request

3. **Check Backend Logs**:
   - Look in terminal where Spring Boot is running
   - Check for errors when accessing dashboard

### **If Language Switching Doesn't Work**:

1. **Verify Selectors Exist**:
   - Press F12
   - Go to Console tab
   - Type: `document.getElementById('languageSelect')`
   - Should show the element, not null

2. **Check JavaScript**:
```javascript
// In browser console
console.log(typeof changeLanguage);  // Should be "function"
changeLanguage();  // Should trigger language change
```

### **If FD Creation Fails**:

1. **Check Authentication**:
```javascript
// In browser console
console.log(localStorage.getItem('token'));  // Should show JWT token
console.log(localStorage.getItem('userRole'));  // Should show "CUSTOMER"
```

2. **Check API Response**:
   - Open Network tab (F12)
   - Try to create FD
   - Look for POST to `/api/customer/fixed-deposits`
   - Check response status and error message

---

## ✅ **Expected Final State**

### **Customer Dashboard (aaravj)**:
- ✅ Login works with aaravj/aaravj
- ✅ Shows 2 pre-created FDs
- ✅ Language selector visible and working
- ✅ Currency selector visible and working
- ✅ Can create new FDs
- ✅ Calculator works
- ✅ All sections functional

### **Admin Dashboard**:
- ✅ All 10 menu items visible
- ✅ Time Travel accessible
- ✅ Batch Processing accessible
- ✅ ER Diagram opens in new window
- ✅ All features streamlined and organized

---

## 🚀 **Quick Test Checklist**

### **Test aaravj Account**:
- [ ] Run COMPLETE_AARAVJ_SETUP.sql
- [ ] Clear browser cache
- [ ] Login with aaravj/aaravj
- [ ] See 2 FDs in dashboard
- [ ] Change language to Japanese
- [ ] Change currency to INR
- [ ] Create a new FD
- [ ] Use calculator

### **Test Admin Features**:
- [ ] Login as admin
- [ ] See all 10 sidebar items
- [ ] Click "Time Travel" - page loads
- [ ] Click "Batch Processing" - page loads
- [ ] Click "ER Diagram" - opens in new window
- [ ] All features accessible

---

## 📝 **SQL Script Location**

**File**: `COMPLETE_AARAVJ_SETUP.sql`

This script:
1. Deletes existing aaravj data
2. Creates fresh aaravj user
3. Creates 2 FDs with all required fields
4. Verifies data was created

**Just run this ONE script and everything should work!**

---

## 🎉 **Success Indicators**

You'll know everything is working when:
1. ✅ aaravj can login
2. ✅ Dashboard shows 2 FDs
3. ✅ Language/currency selectors work
4. ✅ Can create new FDs
5. ✅ Admin sidebar has 10 items
6. ✅ Time Travel page loads
7. ✅ Batch Processing page loads
8. ✅ ER Diagram opens in new window

**If all these work, you're ready for your presentation! 🚀**
