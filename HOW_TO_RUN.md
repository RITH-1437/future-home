# How to Run - Future Home Project

## Prerequisites
- Java 11+ installed
- Node.js 16+ installed (for frontend)
- Port 8081 available

## Backend Server

### Build (if needed)
```bash
cd backend
mvn clean package -DskipTests
```

### Run Server
```bash
cd backend
java -jar target/future-home-backend-1.0.0.jar --server.port=8081
```

### Health Check
```bash
curl -X GET http://localhost:8081/api/v1/houses
```

## Frontend Development Server

### Install Dependencies (first time)
```bash
npm install
```

### Start Development Server
```bash
npm run dev
```

## API Testing
Open in browser: `file:///D:/2026/Personal/Future%20Home/api-test.html`

## Jenkins Automation Commands

### Backend Build & Deploy
```bash
cd backend
mvn clean package -DskipTests
nohup java -jar target/future-home-backend-1.0.0.jar --server.port=8081 > backend.log 2>&1 &
echo $! > backend.pid
```

### Health Check Script
```bash
# Wait for server startup
sleep 30

# Test connection
response=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8081/api/v1/houses)
if [ $response -eq 200 ]; then
  echo "✅ Backend server is running"
  exit 0
else
  echo "❌ Backend server failed to start"
  exit 1
fi
```

### Stop Server
```bash
if [ -f backend.pid ]; then
  kill $(cat backend.pid)
  rm backend.pid
fi
```

### Frontend Build
```bash
npm install
npm run build
```

## Default Test Credentials
- **Admin**: admin@futurehome.com / admin123
- **User**: user@futurehome.com / user123

## Ports
- **Backend**: 8081
- **Frontend Dev**: 5173 (Vite default)
- **Database**: H2 in-memory (no external setup needed)