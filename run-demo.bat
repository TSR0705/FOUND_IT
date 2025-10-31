@echo off
:: FoundIt Demo Script
:: This script launches the FoundIt application in demo mode

title FoundIt Demo Launcher

echo FoundIt Demo Launcher
echo =====================

:: Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: Java is not installed or not in PATH.
    echo Please install Java 21 or later and make sure it's in your PATH.
    pause
    exit /b 1
)

:: Check if the demo config file exists, if not create it
if not exist "demo_config.properties" (
    echo Creating demo configuration file...
    echo # Demo configuration file> demo_config.properties
    echo # When this file exists, the application will run in demo mode>> demo_config.properties
    echo demo.mode=true>> demo_config.properties
    echo mock.apis=true>> demo_config.properties
    echo local.websocket=true>> demo_config.properties
)

:: Find the JAR file
for /f "delims=" %%i in ('dir /b /s "target\FoundItFrontend-*.jar" 2^>nul') do set JAR_FILE=%%i

if not defined JAR_FILE (
    echo Error: JAR file not found.
    echo Please build the project first using 'mvn clean package'
    pause
    exit /b 1
)

echo Launching FoundIt in demo mode...
echo Demo configuration file: demo_config.properties
echo JAR file: %JAR_FILE%
echo.

:: Run the application
java -jar "%JAR_FILE%"

echo.
echo FoundIt demo session ended.
pause