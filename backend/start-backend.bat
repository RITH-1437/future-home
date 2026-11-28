@echo off
cd /d "D:\2026\Personal\Future Home\backend"
echo Starting Future Home Backend Server...
echo Admin Login: admin@demo.com / admin123
echo Server will start on: http://localhost:8081/api/v1
echo.
mvn spring-boot:run "-Dspring-boot.run.jvmArguments=-Dspring.profiles.active=development"