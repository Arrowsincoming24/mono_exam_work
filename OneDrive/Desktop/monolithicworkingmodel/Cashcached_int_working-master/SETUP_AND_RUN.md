# 🚀 CashCached FD Simulator - Setup & Run Guide

## For Users Without Windsurf IDE

This guide provides step-by-step instructions to run the CashCached Fixed Deposit Simulator application from scratch.

---

## 📋 Prerequisites

Before running this application, ensure you have the following installed:

### Required Software
1. **Java 17 or higher**
   - Download: https://adoptium.net/
   - Verify installation: `java -version`

2. **Maven 3.6 or higher**
   - Download: https://maven.apache.org/download.cgi
   - Verify installation: `mvn -version`

3. **Git** (optional, for cloning)
   - Download: https://git-scm.com/downloads

### Optional (for full features)
- **Twilio Account** (for SMS OTP functionality)
- **Google Cloud Console Project** (for OAuth2 login)

---

## 🔧 Setup Instructions

### Step 1: Navigate to Project Directory

```bash
# Windows Command Prompt or PowerShell
cd C:\Users\Aarav\OneDrive\Desktop\team9\cashcached_final_integrated_repo-feature-cashcached-product-management

# Or if you cloned it elsewhere
cd path\to\cashcached_final_integrated_repo-feature-cashcached-product-management
```

### Step 2: Configure Environment Variables (Optional)

The application works with default values, but for full functionality, set these environment variables:

**Windows PowerShell:**
```powershell
$env:JWT_SECRET="mySecretKey123456789012345678901234567890"
$env:TWILIO_ACCOUNT_SID="your-twilio-account-sid"
$env:TWILIO_AUTH_TOKEN="your-twilio-auth-token"
$env:TWILIO_PHONE_NUMBER="your-twilio-phone-number"
$env:GOOGLE_CLIENT_ID="your-google-client-id"
$env:GOOGLE_CLIENT_SECRET="your-google-client-secret"
```

**Windows Command Prompt:**
```cmd
set JWT_SECRET=mySecretKey123456789012345678901234567890
set TWILIO_ACCOUNT_SID=your-twilio-account-sid
set TWILIO_AUTH_TOKEN=your-twilio-auth-token
set TWILIO_PHONE_NUMBER=your-twilio-phone-number
set GOOGLE_CLIENT_ID=your-google-client-id
set GOOGLE_CLIENT_SECRET=your-google-client-secret
```

**Linux/Mac:**
```bash
export JWT_SECRET="mySecretKey123456789012345678901234567890"
export TWILIO_ACCOUNT_SID="your-twilio-account-sid"
export TWILIO_AUTH_TOKEN="your-twilio-auth-token"
export TWILIO_PHONE_NUMBER="your-twilio-phone-number"
export GOOGLE_CLIENT_ID="your-google-client-id"
export GOOGLE_CLIENT_SECRET="your-google-client-secret"
```

---

## ▶️ Running the Application

### Method 1: Using Maven (Recommended)

```bash
# Clean and run the application
mvn clean spring-boot:run
```

### Method 2: Build JAR and Run

```bash
# Build the JAR file
mvn clean package

# Run the JAR
java -jar target/fd-simulator-1.0.0.jar
```

### Method 3: Using Maven Wrapper (if available)

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux/Mac
./mvnw spring-boot:run
```

---

## 🌐 Accessing the Application

Once the application starts successfully, you'll see:
```
Started FdSimulatorApplication in X.XXX seconds
```

### Access URLs

| Service | URL | Description |
|---------|-----|-------------|
| **Home Page** | http://localhost:8080/fd-simulator/cashcached | Main landing page |
| **Login** | http://localhost:8080/fd-simulator/login | User login page |
| **FD Calculator** | http://localhost:8080/fd-simulator/fd-calculator | FD calculator tool |
| **Swagger UI** | http://localhost:8080/fd-simulator/swagger-ui/index.html | API documentation |
| **H2 Console** | http://localhost:8080/fd-simulator/h2-console | Database console |

### Default Credentials

**Admin User:**
- Username: `admin`
- Password: `admin123`

**H2 Database Console:**
- JDBC URL: `jdbc:h2:file:./data/fddb`
- Username: `sa`
- Password: `sa`

---

## 🧪 Testing All Endpoints

### Option 1: Using PowerShell Test Script (Windows)

```powershell
# Run the comprehensive test script
.\test-all-working.ps1
```

This script will:
- ✅ Test admin login
- ✅ Register a new customer
- ✅ Test customer login
- ✅ Test all customer endpoints
- ✅ Test all admin endpoints
- ✅ Test time travel features
- ✅ Display success/failure summary

### Option 2: Using Swagger UI (All Platforms)

1. Open browser: http://localhost:8080/fd-simulator/swagger-ui/index.html
2. Click **Authorize** button
3. Login to get JWT token:
   - Use `/api/auth/login` endpoint
   - Body: `{"username": "admin", "password": "admin123"}`
   - Copy the `token` from response
4. Paste token in Authorize dialog: `Bearer <your-token>`
5. Test any endpoint by clicking **Try it out**

### Option 3: Using cURL (All Platforms)

**1. Admin Login:**
```bash
curl -X POST "http://localhost:8080/fd-simulator/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"admin\",\"password\":\"admin123\"}"
```

**2. Get Products (with token):**
```bash
curl -X GET "http://localhost:8080/fd-simulator/api/customer/products" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

**3. Get All Users (Admin):**
```bash
curl -X GET "http://localhost:8080/fd-simulator/api/admin/users" \
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```

### Option 4: Using Postman

1. Import the Swagger JSON:
   - File → Import
   - Select `swagger-api-docs.json`
2. Set up environment variable for token
3. Test endpoints

---

## 📊 Complete Endpoint List

### Public Endpoints (No Auth Required)
- `GET /api/public/products/active` - Get active products
- `POST /api/auth/login` - Login
- `POST /api/auth/register` - Register new user

### Customer Endpoints (Requires Customer/Admin Token)
- `GET /api/customer/products` - Get available products
- `GET /api/customer/fixed-deposits` - Get my FDs
- `POST /api/customer/fixed-deposits` - Create new FD
- `POST /api/customer/calculate` - Calculate FD returns
- `GET /api/customer/dashboard/stats` - Get dashboard stats
- `GET /api/customer/audit-logs` - Get my audit logs

### Admin Endpoints (Requires Admin Token)
- `GET /api/admin/users` - Get all users
- `GET /api/admin/users/customers` - Get all customers
- `GET /api/admin/products` - Get all products
- `POST /api/admin/products` - Create product
- `PUT /api/admin/products/{id}` - Update product
- `DELETE /api/admin/products/{id}` - Delete product
- `GET /api/admin/fixed-deposits` - Get all FDs
- `GET /api/admin/audit-logs` - Get all audit logs
- `GET /api/admin/dashboard/stats` - Get admin dashboard stats

### Time Travel Features (Admin Only)
- `POST /api/admin/time-travel/enable?date=YYYY-MM-DD` - Enable time travel
- `POST /api/admin/time-travel/disable` - Disable time travel
- `POST /api/admin/time-travel/fast-forward?days=X` - Fast forward time
- `GET /api/admin/time-travel/status` - Get time travel status

### Batch Processing (Admin Only)
- `POST /api/admin/batch/process-matured` - Process matured FDs
- `POST /api/admin/batch/process-interest` - Process interest accrual
- `GET /api/admin/batch/nearing-maturity?days=X` - Get FDs nearing maturity
- `GET /api/admin/batch/summary-report` - Get comprehensive report

---

## 🛠️ Troubleshooting

### Issue: Port 8080 already in use

**Solution 1: Kill existing Java processes**
```powershell
# Windows PowerShell
Get-Process | Where-Object {$_.ProcessName -like "*java*"} | Stop-Process -Force

# Linux/Mac
killall java
```

**Solution 2: Change port**
Edit `src/main/resources/application.yml`:
```yaml
server:
  port: 8081
```

### Issue: Maven not found

**Windows:**
1. Download Maven from https://maven.apache.org/download.cgi
2. Extract to `C:\Program Files\Apache\maven`
3. Add to PATH: `C:\Program Files\Apache\maven\bin`
4. Restart terminal

**Linux/Mac:**
```bash
# Using package manager
sudo apt install maven  # Ubuntu/Debian
brew install maven      # Mac
```

### Issue: Java version mismatch

```bash
# Check Java version
java -version

# Should show version 17 or higher
# If not, download from https://adoptium.net/
```

### Issue: Database locked

```bash
# Stop application (Ctrl+C)
# Delete lock file
rm data/fddb.mv.db.lock  # Linux/Mac
del data\fddb.mv.db.lock  # Windows

# Restart application
mvn spring-boot:run
```

### Issue: Application starts but endpoints return 404

**Check:**
1. Application started successfully (check console logs)
2. Using correct base URL: `http://localhost:8080/fd-simulator/api`
3. Context path is `/fd-simulator`

### Issue: Token expired (401 Unauthorized)

**Solution:**
- Token expires after 2 minutes
- Login again to get new token
- Use the new token in Authorization header

---

## 📝 Quick Test Workflow

### 1. Start Application
```bash
mvn spring-boot:run
```

### 2. Wait for Startup
Look for: `Started FdSimulatorApplication`

### 3. Test in Browser
Open: http://localhost:8080/fd-simulator/cashcached

### 4. Login as Admin
- Username: `admin`
- Password: `admin123`

### 5. Explore Features
- View dashboard
- Create FD
- Check products
- View audit logs

### 6. Test APIs (Optional)
Run: `.\test-all-working.ps1` (Windows)
Or use Swagger UI

---

## 🎯 Success Indicators

✅ Application started successfully  
✅ Home page loads at http://localhost:8080/fd-simulator/cashcached  
✅ Login works with admin credentials  
✅ Dashboard displays statistics  
✅ Products load in FD calculator  
✅ Swagger UI accessible  
✅ API endpoints respond correctly  

---

## 📦 Project Structure

```
cashcached_final_integrated_repo-feature-cashcached-product-management/
├── src/
│   ├── main/
│   │   ├── java/com/bank/fdsimulator/
│   │   │   ├── config/          # Security & Web config
│   │   │   ├── controller/      # REST controllers
│   │   │   ├── entity/          # JPA entities
│   │   │   ├── repository/      # Data access
│   │   │   ├── service/         # Business logic
│   │   │   └── security/        # JWT & OAuth2
│   │   └── resources/
│   │       ├── application.yml  # Configuration
│   │       ├── messages*.properties  # i18n
│   │       └── templates/       # HTML pages
├── data/                        # H2 database files
├── pom.xml                      # Maven dependencies
├── test-all-working.ps1         # Test script
└── README.md                    # Documentation
```

---

## 🔗 Additional Resources

- **Full API Documentation**: See `API_ENDPOINTS.md`
- **Swagger JSON**: `swagger-api-docs.json`
- **ER Diagram**: See `ER_DIAGRAM.md`
- **Quick Start**: See `QUICK_START.md`

---

## 💡 Tips

1. **First Time Setup**: Just run `mvn spring-boot:run` - it downloads all dependencies automatically
2. **Testing**: Use Swagger UI for easiest API testing
3. **Database**: H2 database is file-based, data persists between restarts
4. **Logs**: Check console output for detailed logs
5. **Browser Cache**: Clear cache (Ctrl+Shift+Del) if UI doesn't update

---

## 📞 Support

If you encounter issues:
1. Check console logs for error messages
2. Verify Java and Maven versions
3. Ensure port 8080 is available
4. Check `application.yml` configuration
5. Review troubleshooting section above

---

**Version**: 2.1.0  
**Last Updated**: October 2025  
**Status**: ✅ Production Ready
