@echo off
REM Full deployment script for Future Home project (Windows)

echo 🚀 Future Home - Full Deployment Script
echo ========================================

REM Backend Build and Deploy
echo 📦 Building Backend...
cd backend
call mvn clean package -DskipTests
if %errorlevel% neq 0 (
    echo ❌ Backend build failed
    exit /b 1
)
echo ✅ Backend build successful

REM Start Backend Server
echo 🔧 Starting Backend Server...
start /B java -jar target\future-home-backend-1.0.0.jar --server.port=8081 > logs\backend.log 2>&1

REM Wait for backend to be ready
echo ⏳ Waiting for backend to be ready...
timeout /t 15 /nobreak

REM Frontend Build
echo 📦 Building Frontend...
cd ..
call npm install
call npm run build
if %errorlevel% neq 0 (
    echo ❌ Frontend build failed
    exit /b 1
)
echo ✅ Frontend build successful

echo.
echo 🎉 Deployment Complete!
echo ========================
echo 📍 Backend API: http://localhost:8081/api/v1
echo 📍 Frontend Build: .\dist\
echo 📍 Frontend Dev: http://localhost:3000 (run 'npm run dev')
echo.
echo 📋 Test Credentials:
echo    Admin: admin@futurehome.com / admin123
echo    User: user@futurehome.com / user123
echo.
echo 🧪 Test API: Open api-test.html in browser
echo 🛑 To stop backend: Use Task Manager or Ctrl+C