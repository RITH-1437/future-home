# Future Home Integration Test

## Test Plan

### 1. Backend API Tests
- [ ] Server startup verification
- [ ] Authentication endpoints
- [ ] House management endpoints
- [ ] Search functionality

### 2. Frontend Development Server
- [ ] Vite dev server startup
- [ ] Component loading
- [ ] API integration
- [ ] Authentication flow

### 3. Full Integration Tests
- [ ] User registration
- [ ] User login
- [ ] House browsing
- [ ] House details
- [ ] Admin functionality

## Test Commands

### Start Backend Server
```bash
cd backend
java -jar target\future-home-backend-1.0.0.jar --server.port=8081
```

### Start Frontend Server
```bash
npm run dev
```

### Test API Connection
```bash
curl -X GET http://localhost:8081/api/v1/houses
```

### Test Frontend Access
Open: http://localhost:3000

## Test Credentials
- Admin: admin@futurehome.com / admin123
- User: user@futurehome.com / user123

## Expected Results
1. Backend server runs on port 8081
2. Frontend dev server runs on port 3000
3. API calls work through Vite proxy
4. Authentication flows properly
5. House data displays correctly
6. All pages load without errors

## Status
- ✅ Backend setup complete
- ✅ Frontend dependencies installed
- ✅ API configuration updated for port 8081
- ✅ Vite proxy configured
- ⏳ Integration testing in progress