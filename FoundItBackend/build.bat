@echo off
:: FoundIt Backend Build Script

title FoundIt Backend Build

echo FoundIt Backend Build Script
echo ===========================

:: Create logs directory if it doesn't exist
if not exist "logs" mkdir logs

:: Create images directory if it doesn't exist
if not exist "images" mkdir images

:: Run Maven build
echo Building with Maven...
mvn clean package

if %errorlevel% equ 0 (
    echo.
    echo Build successful!
    echo JAR file location: target\FoundItBackend-1.0-SNAPSHOT.jar
    echo.
    echo To run the application:
    echo   java -jar target\FoundItBackend-1.0-SNAPSHOT.jar
    echo.
    echo To run with Docker:
    echo   docker-compose up --build
) else (
    echo.
    echo Build failed!
    pause
    exit /b 1
)

pause