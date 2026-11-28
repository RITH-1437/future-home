#!/bin/bash
# Full deployment script for Future Home project

echo "🚀 Future Home - Full Deployment Script"
echo "========================================"

# Backend Build and Deploy
echo "📦 Building Backend..."
cd backend
mvn clean package -DskipTests
if [ $? -eq 0 ]; then
    echo "✅ Backend build successful"
else
    echo "❌ Backend build failed"
    exit 1
fi

# Start Backend Server
echo "🔧 Starting Backend Server..."
nohup java -jar target/future-home-backend-1.0.0.jar --server.port=8081 > logs/backend.log 2>&1 &
echo $! > backend.pid
echo "✅ Backend server started on port 8081"

# Wait for backend to be ready
echo "⏳ Waiting for backend to be ready..."
for i in {1..30}; do
    if curl -s http://localhost:8081/api/v1/houses > /dev/null; then
        echo "✅ Backend is ready"
        break
    fi
    sleep 2
done

# Frontend Build
echo "📦 Building Frontend..."
cd ..
npm install
npm run build
if [ $? -eq 0 ]; then
    echo "✅ Frontend build successful"
else
    echo "❌ Frontend build failed"
    exit 1
fi

# Health Check
echo "🩺 Running Health Checks..."
backend_status=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8081/api/v1/houses)
if [ $backend_status -eq 200 ]; then
    echo "✅ Backend health check passed"
else
    echo "❌ Backend health check failed (HTTP $backend_status)"
fi

echo ""
echo "🎉 Deployment Complete!"
echo "========================"
echo "📍 Backend API: http://localhost:8081/api/v1"
echo "📍 Frontend Build: ./dist/"
echo "📍 API Documentation: http://localhost:8081/api/v1/swagger-ui.html"
echo ""
echo "📋 Test Credentials:"
echo "   Admin: admin@futurehome.com / admin123"
echo "   User: user@futurehome.com / user123"
echo ""
echo "🛑 To stop backend: kill \$(cat backend/backend.pid)"