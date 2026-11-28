# API Endpoint Test Results

## 🚀 Server Started Successfully
- **Port**: 8081
- **Context Path**: /api/v1
- **Database**: H2 in-memory initialized
- **Sample Data**: 6 houses created
- **Users**: Admin and regular user accounts ready

## 📋 Available API Endpoints

### 🔓 **Public Endpoints (No Authentication Required)**

#### 1. Get All Houses
```bash
GET http://localhost:8081/api/v1/houses
```

#### 2. Get House by ID
```bash
GET http://localhost:8081/api/v1/houses/{id}
```

#### 3. Search Houses
```bash
GET http://localhost:8081/api/v1/houses/search?city=Miami&minPrice=500000&maxPrice=2000000
```

#### 4. Get Featured Houses
```bash
GET http://localhost:8081/api/v1/houses/featured
```

#### 5. Get Recent Houses
```bash
GET http://localhost:8081/api/v1/houses/recent
```

### 🔐 **Authentication Endpoints**

#### 1. Register User
```bash
POST http://localhost:8081/api/v1/auth/register
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe", 
  "email": "john.doe@example.com",
  "password": "password123"
}
```

#### 2. Login User
```bash
POST http://localhost:8081/api/v1/auth/login
Content-Type: application/json

{
  "email": "admin@futurehome.com",
  "password": "admin123"
}
```

### 🏠 **Protected House Management Endpoints (Requires JWT Token)**

#### 1. Create House (Admin Only)
```bash
POST http://localhost:8081/api/v1/houses
Authorization: Bearer {JWT_TOKEN}
Content-Type: application/json

{
  "title": "Test Modern Villa",
  "description": "Beautiful test house",
  "basePrice": 850000,
  "currency": "USD",
  "propertyType": "VILLA",
  "bedrooms": 4,
  "bathrooms": 3.5,
  "squareFeet": 2800,
  "addressLine1": "123 Test Street",
  "city": "Miami",
  "state": "Florida",
  "country": "USA",
  "postalCode": "33101"
}
```

#### 2. Update House (Admin/Owner Only)
```bash
PUT http://localhost:8081/api/v1/houses/{id}
Authorization: Bearer {JWT_TOKEN}
```

#### 3. Delete House (Admin/Owner Only)
```bash
DELETE http://localhost:8081/api/v1/houses/{id}
Authorization: Bearer {JWT_TOKEN}
```

## 🧪 **How to Test**

### Option 1: Use API Test Interface
1. **Start Server**: 
   ```bash
   cd "D:\2026\Personal\Future Home\backend"
   java -jar target\future-home-backend-1.0.0.jar --server.port=8081
   ```

2. **Open Test Interface**: 
   Open `D:\2026\Personal\Future Home\api-test.html` in browser

3. **Test Steps**:
   - Click "Test Connection" button first
   - Try login with: `admin@futurehome.com` / `admin123`
   - Browse house management and search features

### Option 2: PowerShell Testing
```powershell
# Test public endpoint
$houses = Invoke-RestMethod -Uri "http://localhost:8081/api/v1/houses" -Method Get
$houses | ConvertTo-Json -Depth 2

# Test login
$loginData = @{
    email = "admin@futurehome.com"
    password = "admin123"
} | ConvertTo-Json

$loginResponse = Invoke-RestMethod -Uri "http://localhost:8081/api/v1/auth/login" -Method Post -Body $loginData -ContentType "application/json"
$token = $loginResponse.token

# Test protected endpoint
$headers = @{ "Authorization" = "Bearer $token" }
$protectedData = Invoke-RestMethod -Uri "http://localhost:8081/api/v1/houses" -Headers $headers
```

### Option 3: cURL Testing  
```bash
# Test public endpoint
curl -X GET http://localhost:8081/api/v1/houses

# Test login
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@futurehome.com","password":"admin123"}'
```

## 📊 **Sample Data Available**
- **Admin User**: admin@futurehome.com / admin123
- **Regular User**: user@futurehome.com / user123  
- **Houses**: 6 sample properties in various cities
- **Images**: Multiple images per house

## 🔍 **Expected Responses**

### Successful Login Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "refresh_token_here", 
  "user": {
    "id": 1,
    "email": "admin@futurehome.com",
    "firstName": "Admin",
    "lastName": "User",
    "role": "ADMIN"
  }
}
```

### Houses List Response:
```json
{
  "content": [
    {
      "id": 1,
      "title": "Luxury Modern Villa",
      "basePrice": 1250000,
      "currency": "USD",
      "propertyType": "VILLA",
      "bedrooms": 5,
      "bathrooms": 4.5,
      "city": "Miami",
      "state": "Florida"
    }
  ],
  "totalElements": 6,
  "totalPages": 1
}
```