# Simple Guide - Language, Currency & FD Creation

## ✅ **What I Did**

### **Added JPY Currency**
- Added Japanese Yen (¥) to currency selector
- Now supports: USD, INR, KWD, JPY

### **Language & Currency Selectors**
- **Already there** at top-right corner
- Just refresh your browser to see them

---

## 🎯 **How to Use**

### **1. Access Customer Dashboard**
```
URL: http://localhost:8080/fd-simulator/customer/dashboard
```

### **2. Change Language**
- Look at **top-right corner** (next to logout button)
- Click the **first dropdown** (English / 日本語)
- Select your preferred language
- UI will update automatically

### **3. Change Currency**
- Look at **top-right corner**
- Click the **second dropdown** (USD / INR / KWD / JPY)
- Select your preferred currency
- All amounts will update

### **4. View Your FDs**
- Scroll down to "My Fixed Deposits" section
- All your FDs are listed there
- Shows: Amount, Rate, Tenure, Status, Maturity Date

---

## 🔧 **FD Creation - Two Options**

### **Option 1: Use Login (Recommended)**
```
1. Go to: http://localhost:8080/fd-simulator/login
2. Login with your credentials
3. Go to customer dashboard
4. Click "Create FD" button
5. Fill the form and submit
```

### **Option 2: For Testing Without Login**
If you want to test without login, I need to add one small function to the backend. Let me know and I'll add it safely.

---

## 📍 **Where Are the Selectors?**

```
┌─────────────────────────────────────────────────┐
│  Customer Dashboard                             │
│                                                 │
│                    [English ▼] [USD ▼] [Logout]│ ← HERE!
│                                                 │
│  Dashboard Statistics                           │
│  ┌─────┐ ┌─────┐ ┌─────┐ ┌─────┐             │
│  │  5  │ │  3  │ │  2  │ │ $50K│             │
│  └─────┘ └─────┘ └─────┘ └─────┘             │
│                                                 │
│  My Fixed Deposits                              │
│  ┌───────────────────────────────────────────┐ │
│  │ Amount │ Rate │ Tenure │ Status │ Date   │ │
│  └───────────────────────────────────────────┘ │
└─────────────────────────────────────────────────┘
```

---

## ✅ **What's Working Now**

1. ✅ **Language Selector** - English / Japanese
2. ✅ **Currency Selector** - USD / INR / KWD / JPY
3. ✅ **View FDs** - All your FDs are visible
4. ✅ **Dashboard Stats** - Total, Active, Matured counts
5. ⚠️ **Create FD** - Needs login (or I can add test mode)

---

## 🚀 **Quick Test**

1. **Open**: `http://localhost:8080/fd-simulator/customer/dashboard`
2. **Press**: `Ctrl + F5` (hard refresh)
3. **Look**: Top-right corner for two dropdowns
4. **Click**: Language dropdown → Select 日本語
5. **Click**: Currency dropdown → Select INR
6. **See**: UI updates with new language and currency

**If you still can't see the selectors, let me know and I'll make them more visible!** 🎯
