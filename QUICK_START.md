# 🚀 QUICK START GUIDE

## Your Spring Boot REST API is Ready!

Your complete Maven Spring Boot project with Swagger documentation is **RUNNING NOW** on `http://localhost:8080`

---

## 📱 IMMEDIATE ACCESS

### Swagger UI (Try Endpoints Interactively)
👉 **[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)**

### API Documentation (JSON)
👉 **[http://localhost:8080/api-docs](http://localhost:8080/api-docs)**

### Database Console
👉 **[http://localhost:8080/h2-console](http://localhost:8080/h2-console)**
- Username: `sa`
- Password: (leave empty)

---

## 🧪 QUICK TEST - COPY & PASTE

### PowerShell - Get All Users (200 OK)
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/users" -UseBasicParsing | ConvertFrom-Json | Format-Table
```

### PowerShell - Create User (201 Created)
```powershell
$user = @{name="Test User"; email="test@example.com"; phone="1234567890"; address="Test Address"} | ConvertTo-Json
Invoke-WebRequest -Uri "http://localhost:8080/api/users" -Method POST -ContentType "application/json" -Body $user -UseBasicParsing
```

### PowerShell - Update User (200 OK)
```powershell
$user = @{name="Updated Name"; email="updated@example.com"; phone="9999999999"; address="New Address"} | ConvertTo-Json
Invoke-WebRequest -Uri "http://localhost:8080/api/users/1" -Method PUT -ContentType "application/json" -Body $user -UseBasicParsing
```

### PowerShell - Delete User (204 No Content)
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/users/1" -Method DELETE -UseBasicParsing
```

---

## 📋 ALL ENDPOINTS

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/users | Get all users |
| GET | /api/users/{id} | Get user by ID |
| GET | /api/users/email/{email} | Get user by email |
| POST | /api/users | Create new user |
| PUT | /api/users/{id} | Update user |
| DELETE | /api/users/{id} | Delete user |

---

## 📦 WHAT'S INCLUDED

✅ **Complete Maven POM**
- Spring Boot 3.2.0
- Spring Data JPA
- H2 Database
- Swagger/OpenAPI
- Lombok

✅ **Full REST API**
- User Controller with CRUD endpoints
- User Service (business logic)
- User Repository (data access)
- User Entity (model)

✅ **API Documentation**
- Interactive Swagger UI
- OpenAPI 3.0 specification
- Detailed endpoint descriptions
- Request/response examples

✅ **Database**
- H2 in-memory database
- Auto table creation
- Sample data (4 users pre-loaded)

✅ **Project Files**
- Application.java (main class)
- DataInitializer.java (sample data)
- UserController.java (API endpoints)
- application.properties (config)
- pom.xml (Maven)

---

## 🎯 SAMPLE DATA LOADED

The app starts with 4 sample users:
1. John Doe (john.doe@example.com)
2. Jane Smith (jane.smith@example.com)
3. Bob Johnson (bob.johnson@example.com)
4. Alice Williams (alice.williams@example.com)

---

## 🔄 HOW TO RESTART

If the server stops:

```powershell
$env:Path = "$env:USERPROFILE\maven\apache-maven-3.9.5\bin;" + $env:Path
cd C:\Projects\my-project
java -jar target/springboot-rest-api-1.0.0.jar
```

Or using Maven:
```powershell
cd C:\Projects\my-project
mvn spring-boot:run
```

---

## ✨ FEATURES

✅ GET - Retrieve users (all or by ID)
✅ POST - Create new users
✅ PUT - Update existing users
✅ DELETE - Delete users
✅ Swagger UI - Interactive documentation
✅ OpenAPI - Standard API specification
✅ Error handling - Proper HTTP status codes
✅ Database - H2 in-memory with sample data

---

## 📖 FULL DOCUMENTATION

See **README.md** for:
- Complete project structure
- Database configuration
- Detailed API documentation
- Troubleshooting guide
- How to customize

See **TEST_REPORT.md** for:
- All test results
- Sample responses
- Status codes
- Features checklist

---

## 🎉 YOU'RE ALL SET!

Your Spring Boot REST API with Swagger documentation is **READY TO USE**

1. ✅ Project created
2. ✅ Dependencies installed
3. ✅ Server running (port 8080)
4. ✅ API working
5. ✅ Swagger documentation available
6. ✅ Sample data loaded

**Start exploring now**: http://localhost:8080/swagger-ui.html

---

Need help? Open **README.md** or **TEST_REPORT.md** in your project folder.

