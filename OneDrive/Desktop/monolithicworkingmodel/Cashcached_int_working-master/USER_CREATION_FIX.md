# 🔧 User Creation - How to Fix the Error

## ❌ Your Error

```
Failed to save user: Error: could not execute statement [Duplicate entry 'admin' 
for key 'users.UK_r43af9ap4edm43mmtq01oddj6']
```

## 🎯 What This Means

You tried to create a user with username **"admin"** but that username **already exists** in the database!

---

## ✅ Solution: Use a Unique Username

### Try Creating a User With:

**Option 1: Different Username**
- **Name:** `testuser` (instead of admin)
- **Email:** `testuser@example.com`
- **Phone:** `+919876543210`
- **Password:** `Test@123`
- **Role:** Customer

**Option 2: Add Number to Username**
- **Name:** `admin2` or `admin123`
- **Email:** `admin2@example.com`
- **Phone:** `+919876543211`
- **Password:** `Admin@123`
- **Role:** Admin

**Option 3: Use Your Name**
- **Name:** `aarav`
- **Email:** `aarav@example.com`
- **Phone:** `+919999999999`
- **Password:** `Aarav@123`
- **Role:** Customer

---

## 📋 Existing Users in Database

Based on previous tests, these usernames already exist:
1. `admin` ❌ (already exists)
2. `testuser` (might exist)
3. `abcde` (might exist)
4. `testuser142256` (might exist)
5. `testuser184343` (might exist)

---

## ✅ How to Create User Successfully

### Step 1: Go to User Management
http://localhost:8080/fd-simulator/admin/users

### Step 2: Click "Create User"

### Step 3: Fill Form with UNIQUE Values
- **Name:** `newuser123` ← Use a unique name!
- **Email:** `newuser123@test.com` ← Use unique email!
- **Phone:** `+919123456789` ← Use unique phone!
- **Password:** `Test@123`
- **Role:** Customer

### Step 4: Click "Save User"

### Step 5: Success!
✅ Should see: "User saved successfully!"

---

## 🔍 How to Check Existing Users

### View All Users:
1. Go to: http://localhost:8080/fd-simulator/admin/users
2. You'll see a list of all existing users
3. Check usernames before creating new ones

### Current Users (from database):
- Total Users: 5
- You can see them all in the user management page

---

## 💡 Tips

1. **Always use unique usernames** - No duplicates allowed
2. **Email must be unique** - Each user needs different email
3. **Phone must be unique** - Each user needs different phone number
4. **Password requirements:**
   - At least 8 characters
   - Include uppercase, lowercase, number, special character
   - Example: `Test@123`, `Admin@456`, `User@789`

---

## ✅ Test User Creation Now

Try creating a user with these details:

```
Username: mytest123
Email: mytest123@example.com
Phone: +919876543210
Password: MyTest@123
Role: Customer
```

This should work! ✅
