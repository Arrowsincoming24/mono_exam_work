# ⏰ Time Travel - Complete Explanation & Testing Guide

## 🎯 What is Time Travel?

Time Travel is a **simulation feature** that allows you to:
- **Fast-forward time** without actually waiting
- **Test FD maturity** scenarios instantly
- **Process batch operations** for future dates
- **Calculate interest** for any future date

Think of it as a **time machine for testing** - you can jump to any future date and see what happens to FDs!

---

## 🔧 How Time Travel Works

### Normal Mode (Time Travel Disabled):
```
System Date: October 23, 2025
FD Created: October 23, 2025
Maturity Date: April 23, 2026 (6 months)
Status: ACTIVE
```
**You have to wait 6 months for FD to mature!** ❌

### Time Travel Mode (Time Travel Enabled):
```
System Date: October 23, 2025
Simulated Date: April 23, 2026 (time traveled!)
FD Created: October 23, 2025
Maturity Date: April 23, 2026
Status: MATURED ✅
```
**FD matures instantly when you time travel to maturity date!** ✅

---

## 🧪 Step-by-Step Time Travel Testing

### Test Scenario: Test FD Maturity in 6 Months

#### Step 1: Create an FD
1. Login as customer
2. Go to Dashboard
3. Create FD:
   - Amount: ₹100,000
   - Tenure: 6 months
   - Product: Any product
4. Note the **Maturity Date** (e.g., April 23, 2026)
5. Current Status: **ACTIVE**

#### Step 2: Enable Time Travel
1. Login as admin
2. Go to: http://localhost:8080/fd-simulator/admin/time-travel
3. You'll see:
   ```
   Current System Date: 23/10/2025
   Time Travel Status: Disabled
   Simulated Date: N/A
   ```

4. **Select a date** in the date picker (e.g., 2026-04-23)
5. Click **"Set Date"** button
6. You'll see:
   ```
   ✅ Time Travel enabled with date: 2026-04-23
   ```

7. Page refreshes and shows:
   ```
   Current System Date: 23/10/2025
   Time Travel Status: Enabled ✅
   Simulated Date: 2026-04-23
   ```

#### Step 3: Verify Time Travel is Active
1. Check the status card:
   - **Time Travel Status:** Enabled (green)
   - **Simulated Date:** 2026-04-23

2. The system now uses **2026-04-23** for all operations!

#### Step 4: Process Matured FDs
1. Go to: http://localhost:8080/fd-simulator/admin/batch-processing
2. Click **"Process Matured FDs"**
3. The system:
   - Checks all FDs
   - Finds FDs with maturity date ≤ 2026-04-23
   - Marks them as MATURED
   - Calculates final maturity amount
   - Credits interest

4. You'll see:
   ```
   ✅ Processed X matured FDs
   ```

#### Step 5: Verify FD is Matured
1. Go back to customer dashboard
2. Check "My Fixed Deposits"
3. Your FD status is now: **MATURED** ✅
4. Maturity amount is calculated and shown

#### Step 6: Disable Time Travel
1. Go back to Time Travel page
2. Click **"Disable"** button
3. System returns to normal date (23/10/2025)
4. FD remains MATURED (changes are permanent!)

---

## 🎮 Time Travel Controls Explained

### 1. **Set Date** Button
- **What it does:** Enables time travel and jumps to specific date
- **How to use:** Select date → Click "Set Date"
- **Example:** Jump to 2026-12-31 to test year-end scenarios

### 2. **Enable** Button
- **What it does:** Activates time travel with selected date
- **How to use:** Select date → Click "Enable"
- **Same as "Set Date"** - both do the same thing

### 3. **Fast Forward** Button
- **What it does:** Advances time by X days from current simulated date
- **How to use:** Enter days (e.g., 30) → Click "Fast Forward"
- **Example:** 
  ```
  Current Simulated: 2026-01-01
  Fast Forward: 30 days
  New Simulated: 2026-01-31
  ```

### 4. **+1 Day** Button
- **What it does:** Adds 1 day to simulated date
- **Quick action** for day-by-day testing
- **Example:** Test daily interest calculations

### 5. **+1 Week** Button
- **What it does:** Adds 7 days to simulated date
- **Quick action** for weekly testing
- **Example:** Test weekly reports

### 6. **+1 Month** Button
- **What it does:** Adds ~30 days to simulated date
- **Quick action** for monthly testing
- **Example:** Test monthly interest credits

### 7. **Reset to Today** Button
- **What it does:** Sets simulated date = current system date
- **Keeps time travel enabled**
- **Use case:** Start fresh without disabling

### 8. **Disable** Button
- **What it does:** Turns off time travel completely
- **System returns to real date**
- **All changes made during time travel are permanent!**

---

## 📊 What Gets Affected by Time Travel?

### ✅ Affected Operations:
1. **FD Maturity Checks** - Uses simulated date
2. **Interest Calculations** - Calculated up to simulated date
3. **Batch Processing** - Processes based on simulated date
4. **Maturity Date Comparisons** - Compares with simulated date
5. **Reports & Analytics** - Shows data as of simulated date

### ❌ NOT Affected:
1. **FD Creation Date** - Always uses real date
2. **User Registration Date** - Always uses real date
3. **Audit Logs Timestamp** - Always uses real date
4. **Database Timestamps** - Always uses real date

---

## 🧪 Complete Test Scenarios

### Scenario 1: Test 1-Year FD Maturity
```
1. Create FD: Amount=₹500,000, Tenure=12 months
2. Note maturity date: e.g., Oct 23, 2026
3. Enable Time Travel: Set date to Oct 23, 2026
4. Process Matured FDs
5. Verify FD is MATURED
6. Check maturity amount = Principal + Interest
```

### Scenario 2: Test Interest Calculation at 6 Months
```
1. Create FD: Amount=₹100,000, Tenure=12 months, Rate=7.5%
2. Enable Time Travel: Set date to 6 months from now
3. Check FD status: Should still be ACTIVE
4. Calculate expected interest for 6 months
5. Verify interest earned so far
```

### Scenario 3: Test Batch Processing
```
1. Create multiple FDs with different maturity dates
2. Enable Time Travel: Set date to middle date
3. Run "Nearing Maturity" report (30 days)
4. Should show FDs maturing in next 30 days
5. Fast Forward 30 days
6. Process Matured FDs
7. Verify correct FDs are matured
```

### Scenario 4: Test Premature Closure
```
1. Create FD: Tenure=12 months
2. Enable Time Travel: Set date to 3 months from now
3. Close FD prematurely
4. Verify penalty is applied
5. Check reduced interest
```

---

## 🎯 API Endpoints for Time Travel

### Check Status
```http
GET /api/admin/time-travel/status
Authorization: Bearer {token}

Response:
{
  "enabled": true,
  "simulatedDate": "2026-04-23",
  "currentDate": "2025-10-23"
}
```

### Enable Time Travel
```http
POST /api/admin/time-travel/enable?date=2026-04-23
Authorization: Bearer {token}

Response:
{
  "message": "Time travel enabled",
  "simulatedDate": "2026-04-23"
}
```

### Fast Forward
```http
POST /api/admin/time-travel/fast-forward?days=30
Authorization: Bearer {token}

Response:
{
  "message": "Fast forwarded 30 days",
  "newDate": "2026-05-23"
}
```

### Disable
```http
POST /api/admin/time-travel/disable
Authorization: Bearer {token}

Response:
{
  "message": "Time travel disabled",
  "currentDate": "2025-10-23"
}
```

---

## 🔍 How to Verify Time Travel is Working

### Method 1: Check Status Card
- Go to Time Travel page
- Look at status card
- **Enabled** = Time travel is ON
- **Simulated Date** shows current time-traveled date

### Method 2: Check FD Maturity
- Create FD with future maturity
- Enable time travel to maturity date
- Process matured FDs
- FD should be MATURED

### Method 3: Check Batch Reports
- Run "Nearing Maturity" report
- Should show FDs based on simulated date
- Not based on real date

### Method 4: Check Logs
- Look at application logs
- Should show "Using simulated date: YYYY-MM-DD"
- Confirms time travel is active

---

## ⚠️ Important Notes

### 1. Changes are Permanent!
- When you mature an FD using time travel, it stays matured
- Even after disabling time travel
- **This is by design** - simulates real passage of time

### 2. Only Admin Can Use
- Time travel is admin-only feature
- Customers cannot access it
- Prevents abuse

### 3. Affects All Users
- When time travel is enabled, it affects ALL users
- All FD calculations use simulated date
- Global system setting

### 4. Use for Testing Only
- **NOT for production use**
- Only for testing and demonstrations
- Can cause data inconsistencies if misused

---

## ✅ Quick Test Checklist

- [ ] Enable time travel with future date
- [ ] Verify status shows "Enabled"
- [ ] Create FD with maturity in simulated future
- [ ] Fast forward to maturity date
- [ ] Process matured FDs
- [ ] Verify FD is matured
- [ ] Check maturity amount is correct
- [ ] Disable time travel
- [ ] Verify status shows "Disabled"
- [ ] Verify FD remains matured

---

## 🎉 Summary

**Time Travel allows you to:**
1. ✅ Test FD maturity instantly
2. ✅ Skip waiting periods
3. ✅ Test batch processing
4. ✅ Verify interest calculations
5. ✅ Simulate future scenarios
6. ✅ Test edge cases

**Perfect for:**
- Testing
- Demonstrations
- Development
- QA validation

**Time Travel = Your Testing Superpower!** ⏰🚀
