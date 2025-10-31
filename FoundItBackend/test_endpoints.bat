@echo off
echo Testing FoundIt Backend Authentication Endpoints
echo.

echo Testing Health Endpoint:
curl -X GET http://localhost:7070/health
echo.
echo.

echo Testing Register Endpoint with valid data:
curl -X POST http://localhost:7070/auth/register -H "Content-Type: application/json" -d "{\"username\":\"testuser\",\"email\":\"testuser@srmist.edu.in\",\"password\":\"password123\"}"
echo.
echo.

echo Testing Register Endpoint with invalid email:
curl -X POST http://localhost:7070/auth/register -H "Content-Type: application/json" -d "{\"username\":\"testuser2\",\"email\":\"testuser2@gmail.com\",\"password\":\"password123\"}"
echo.
echo.

echo Testing Login Endpoint with valid credentials:
curl -X POST http://localhost:7070/auth/login -H "Content-Type: application/json" -d "{\"email\":\"testuser@srmist.edu.in\",\"password\":\"password123\"}"
echo.
echo.

echo Testing Login Endpoint with invalid credentials:
curl -X POST http://localhost:7070/auth/login -H "Content-Type: application/json" -d "{\"email\":\"testuser@srmist.edu.in\",\"password\":\"wrongpassword\"}"
echo.
echo.

echo Tests completed.
pause