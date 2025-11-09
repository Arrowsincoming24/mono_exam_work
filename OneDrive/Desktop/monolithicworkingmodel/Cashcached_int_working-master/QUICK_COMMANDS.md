# ⚡ Quick Commands Reference

## 🚀 Start Application

```bash
# Navigate to project directory
cd C:\Users\Aarav\OneDrive\Desktop\team9\cashcached_final_integrated_repo-feature-cashcached-product-management

# Run application
mvn spring-boot:run
```

## 🌐 Access URLs

| Service | URL |
|---------|-----|
| **Home Page** | http://localhost:8080/fd-simulator/cashcached |
| **Login** | http://localhost:8080/fd-simulator/login |
| **Swagger UI** | http://localhost:8080/fd-simulator/swagger-ui/index.html |
| **H2 Console** | http://localhost:8080/fd-simulator/h2-console |

## 🔑 Default Credentials

**Admin:**
- Username: `admin`
- Password: `admin123`

**Database:**
- JDBC URL: `jdbc:h2:file:./data/fddb`
- Username: `sa`
- Password: `sa`

## 🧪 Test All Endpoints

```powershell
# Windows PowerShell
.\test-all-working.ps1
```

## 🛑 Stop Application

Press `Ctrl + C` in the terminal where the application is running

## 🔄 Restart Application

```bash
# Stop (Ctrl+C), then run again
mvn spring-boot:run
```

## 🧹 Clean Build

```bash
# Clean and rebuild
mvn clean package

# Run the JAR
java -jar target/fd-simulator-1.0.0.jar
```

## 📊 Test Individual Endpoints

### Login (Get Token)
```bash
curl -X POST "http://localhost:8080/fd-simulator/api/auth/login" ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"admin\",\"password\":\"admin123\"}"
```

### Get Products
```bash
curl -X GET "http://localhost:8080/fd-simulator/api/customer/products" ^
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Get All Users (Admin)
```bash
curl -X GET "http://localhost:8080/fd-simulator/api/admin/users" ^
  -H "Authorization: Bearer YOUR_TOKEN"
```

## 🐛 Troubleshooting

### Kill Java Processes
```powershell
Get-Process | Where-Object {$_.ProcessName -like "*java*"} | Stop-Process -Force
```

### Delete Database Lock
```powershell
Remove-Item data\fddb.mv.db.lock -Force
```

### Check Port Usage
```powershell
netstat -ano | findstr :8080
```

## 📝 Quick Test Checklist

- [ ] Application starts without errors
- [ ] Home page loads: http://localhost:8080/fd-simulator/cashcached
- [ ] Can login with admin credentials
- [ ] Dashboard displays data
- [ ] Swagger UI accessible
- [ ] Test script passes 100%

## 🎯 One-Line Setup & Test

```bash
mvn spring-boot:run & timeout /t 20 & powershell -File test-all-working.ps1
```

---

**For detailed instructions, see:** `SETUP_AND_RUN.md`
