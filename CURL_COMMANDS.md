# 📋 CURL & PowerShell API Command Reference

## Testing Your Spring Boot REST API

All commands assume the API is running on `http://localhost:8080`

---

## 🔗 CURL COMMANDS (if curl is available)

### 1. GET ALL USERS
```bash
curl -X GET http://localhost:8080/api/users
```

### 2. GET USER BY ID (ID = 1)
```bash
curl -X GET http://localhost:8080/api/users/1
```

### 3. GET USER BY EMAIL
```bash
curl -X GET http://localhost:8080/api/users/email/john.doe@example.com
```

### 4. CREATE NEW USER
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Sarah Johnson",
    "email": "sarah.johnson@example.com",
    "phone": "5555551234",
    "address": "100 Tech Dr, San Francisco"
  }'
```

### 5. UPDATE USER (ID = 1)
```bash
curl -X PUT http://localhost:8080/api/users/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe Updated",
    "email": "john.updated@example.com",
    "phone": "1111111111",
    "address": "Updated Address"
  }'
```

### 6. DELETE USER (ID = 1)
```bash
curl -X DELETE http://localhost:8080/api/users/1
```

### 7. GET API DOCUMENTATION (JSON)
```bash
curl -X GET http://localhost:8080/api-docs
```

---

## 🔷 POWERSHELL COMMANDS (Windows)

### 1. GET ALL USERS - Display as Table
```powershell
$response = Invoke-WebRequest -Uri "http://localhost:8080/api/users" -UseBasicParsing
$response.Content | ConvertFrom-Json | Format-Table -AutoSize
```

### 2. GET ALL USERS - Pretty JSON
```powershell
$response = Invoke-WebRequest -Uri "http://localhost:8080/api/users" -UseBasicParsing
$response.Content | ConvertFrom-Json | ConvertTo-Json
```

### 3. GET USER BY ID
```powershell
$response = Invoke-WebRequest -Uri "http://localhost:8080/api/users/1" -UseBasicParsing
$response.Content | ConvertFrom-Json | Format-List
```

### 4. CREATE NEW USER
```powershell
$newUser = @{
    name = "Emma Davis"
    email = "emma.davis@example.com"
    phone = "5555559999"
    address = "200 Future Ave, Seattle"
} | ConvertTo-Json

$response = Invoke-WebRequest -Uri "http://localhost:8080/api/users" `
    -Method POST `
    -ContentType "application/json" `
    -Body $newUser `
    -UseBasicParsing

Write-Host "Created User:"
$response.Content | ConvertFrom-Json | Format-List
Write-Host "Status: $($response.StatusCode)"
```

### 5. UPDATE USER
```powershell
$updateUser = @{
    name = "Emma Davis Updated"
    email = "emma.updated@example.com"
    phone = "5555558888"
    address = "Updated Address"
} | ConvertTo-Json

$response = Invoke-WebRequest -Uri "http://localhost:8080/api/users/2" `
    -Method PUT `
    -ContentType "application/json" `
    -Body $updateUser `
    -UseBasicParsing

Write-Host "Updated User:"
$response.Content | ConvertFrom-Json | Format-List
Write-Host "Status: $($response.StatusCode)"
```

### 6. DELETE USER
```powershell
$response = Invoke-WebRequest -Uri "http://localhost:8080/api/users/3" `
    -Method DELETE `
    -UseBasicParsing

Write-Host "Delete Status: $($response.StatusCode)"
if ($response.StatusCode -eq 204) {
    Write-Host "✅ User deleted successfully"
}
```

### 7. GET ALL USERS WITH ERROR HANDLING
```powershell
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/users" -UseBasicParsing -TimeoutSec 5
    Write-Host "✅ API is UP - Status: $($response.StatusCode)" -ForegroundColor Green
    $response.Content | ConvertFrom-Json | Format-Table -AutoSize
} catch {
    Write-Host "❌ API is DOWN or unreachable" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
}
```

### 8. TEST ALL ENDPOINTS
```powershell
Write-Host "Testing Spring Boot REST API..." -ForegroundColor Cyan
Write-Host ""

# Test 1: GET all users
Write-Host "1. GET /api/users" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/users" -UseBasicParsing
    Write-Host "   Status: $($response.StatusCode) ✅" -ForegroundColor Green
} catch { Write-Host "   ❌ Failed" -ForegroundColor Red }

# Test 2: GET by ID
Write-Host "2. GET /api/users/1" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/users/1" -UseBasicParsing
    Write-Host "   Status: $($response.StatusCode) ✅" -ForegroundColor Green
} catch { Write-Host "   ❌ Failed" -ForegroundColor Red }

# Test 3: POST create
Write-Host "3. POST /api/users (Create)" -ForegroundColor Yellow
try {
    $newUser = @{name="Test"; email="test@test.com"; phone="1234"; address="Test"} | ConvertTo-Json
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/users" -Method POST -ContentType "application/json" -Body $newUser -UseBasicParsing
    Write-Host "   Status: $($response.StatusCode) ✅" -ForegroundColor Green
} catch { Write-Host "   ❌ Failed" -ForegroundColor Red }

# Test 4: Swagger UI
Write-Host "4. Swagger UI" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/swagger-ui.html" -UseBasicParsing -TimeoutSec 5
    Write-Host "   Status: $($response.StatusCode) ✅" -ForegroundColor Green
} catch { Write-Host "   ❌ Failed" -ForegroundColor Red }

# Test 5: API Docs
Write-Host "5. API Documentation" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api-docs" -UseBasicParsing -TimeoutSec 5
    Write-Host "   Status: $($response.StatusCode) ✅" -ForegroundColor Green
} catch { Write-Host "   ❌ Failed" -ForegroundColor Red }

Write-Host ""
Write-Host "Testing complete!" -ForegroundColor Cyan
```

---

## 📝 SAVE AS POWERSHELL SCRIPT

Save the test commands as `test-api.ps1`:

```powershell
# test-api.ps1
# Add the commands above here
# Run with: .\test-api.ps1
```

---

## 🌐 POSTMAN COLLECTION

Import these requests into Postman:

### Create new environment:
```
BASE_URL: http://localhost:8080
```

### Requests:

**1. Get All Users**
- Method: GET
- URL: {{BASE_URL}}/api/users

**2. Get User by ID**
- Method: GET
- URL: {{BASE_URL}}/api/users/1

**3. Create User**
- Method: POST
- URL: {{BASE_URL}}/api/users
- Body (JSON):
```json
{
  "name": "New User",
  "email": "newuser@example.com",
  "phone": "1234567890",
  "address": "Some Address"
}
```

**4. Update User**
- Method: PUT
- URL: {{BASE_URL}}/api/users/1
- Body (JSON):
```json
{
  "name": "Updated Name",
  "email": "updated@example.com",
  "phone": "9876543210",
  "address": "Updated Address"
}
```

**5. Delete User**
- Method: DELETE
- URL: {{BASE_URL}}/api/users/1

---

## 🧪 RESPONSE EXAMPLES

### GET /api/users - 200 OK
```json
[
  {
    "id": 1,
    "name": "John Doe",
    "email": "john.doe@example.com",
    "phone": "1234567890",
    "address": "123 Main St, New York"
  },
  {
    "id": 2,
    "name": "Jane Smith",
    "email": "jane.smith@example.com",
    "phone": "0987654321",
    "address": "456 Oak Ave, Los Angeles"
  }
]
```

### POST /api/users - 201 CREATED
```json
{
  "id": 5,
  "name": "New User",
  "email": "newuser@example.com",
  "phone": "1234567890",
  "address": "Some Address"
}
```

### GET /api/users/1 - 200 OK
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john.doe@example.com",
  "phone": "1234567890",
  "address": "123 Main St, New York"
}
```

### PUT /api/users/1 - 200 OK
```json
{
  "id": 1,
  "name": "John Doe Updated",
  "email": "john.updated@example.com",
  "phone": "9999999999",
  "address": "Updated Address"
}
```

### DELETE /api/users/1 - 204 NO CONTENT
(Empty response)

### GET /api/users/999 - 404 NOT FOUND
(Empty response)

---

## 💡 TIPS

1. **Pretty Print JSON Response**
   ```powershell
   Invoke-WebRequest -Uri "..." -UseBasicParsing | ConvertFrom-Json | ConvertTo-Json
   ```

2. **Save Response to File**
   ```powershell
   Invoke-WebRequest -Uri "..." -OutFile response.json -UseBasicParsing
   ```

3. **Check Response Headers**
   ```powershell
   $response = Invoke-WebRequest -Uri "..."
   $response.Headers
   ```

4. **Test with Different Status Codes**
   ```powershell
   $response = Invoke-WebRequest -Uri "http://localhost:8080/api/users/999" -UseBasicParsing
   Write-Host "Status: $($response.StatusCode)"
   ```

---

## 🔗 USEFUL LINKS

- Swagger UI: http://localhost:8080/swagger-ui.html
- API Docs: http://localhost:8080/api-docs
- H2 Console: http://localhost:8080/h2-console
- Server: http://localhost:8080

---

Last Updated: May 12, 2026

