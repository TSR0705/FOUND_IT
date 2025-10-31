@echo off
echo Testing Matching Algorithm
echo =========================

echo Registering user...
curl -X POST http://localhost:7070/auth/register -H "Content-Type: application/json" -d "{\"username\":\"testuser\",\"email\":\"testuser@srmist.edu.in\",\"password\":\"password123\"}"
echo.
echo.

echo Creating lost item...
curl -X POST http://localhost:7070/items -H "Content-Type: application/json" -d "{\"name\":\"Water Bottle\",\"description\":\"Blue thermos water bottle\",\"category\":\"Accessories\",\"location\":\"Library\",\"date\":\"2023-10-15\",\"type\":\"LOST\",\"ownerId\":1,\"contactInfo\":\"testuser@srmist.edu.in\"}"
echo.
echo.

timeout /t 2 /nobreak >nul

echo Creating found item with high match score...
curl -X POST http://localhost:7070/items -H "Content-Type: application/json" -d "{\"name\":\"Water Bottle\",\"description\":\"Blue thermos water bottle found in library\",\"category\":\"Accessories\",\"location\":\"Library\",\"date\":\"2023-10-16\",\"type\":\"FOUND\",\"ownerId\":1,\"contactInfo\":\"testuser@srmist.edu.in\"}"
echo.
echo.

timeout /t 2 /nobreak >nul

echo Creating another lost item...
curl -X POST http://localhost:7070/items -H "Content-Type: application/json" -d "{\"name\":\"Laptop\",\"description\":\"MacBook Pro\",\"category\":\"Electronics\",\"location\":\"Cafeteria\",\"date\":\"2023-10-10\",\"type\":\"LOST\",\"ownerId\":1,\"contactInfo\":\"testuser@srmist.edu.in\"}"
echo.
echo.

timeout /t 2 /nobreak >nul

echo Creating found item with low match score...
curl -X POST http://localhost:7070/items -H "Content-Type: application/json" -d "{\"name\":\"Laptop\",\"description\":\"MacBook Pro found in dormitory\",\"category\":\"Computers\",\"location\":\"Dormitory\",\"date\":\"2023-10-01\",\"type\":\"FOUND\",\"ownerId\":1,\"contactInfo\":\"testuser@srmist.edu.in\"}"
echo.
echo.

echo Checking matches for user...
curl -X GET http://localhost:7070/items/matches/1
echo.
echo.

echo Test completed!
echo Expected: Only the first pair (Water Bottle) should be matched with a score ^>= 0.8
pause