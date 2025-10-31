@echo off
:: FoundIt Backend Direct Run Script

title FoundIt Backend Direct Run

echo FoundIt Backend Direct Run
echo ========================

:: Create required directories
if not exist "logs" mkdir logs
if not exist "images" mkdir images

:: Compile the Java files
echo Compiling Java files...
javac -cp ".;lib\*;..\lib\*" -d target/classes src/main/java/com/foundit/backend/Main.java src/main/java/com/foundit/backend/controllers/*.java src/main/java/com/foundit/backend/db/*.java src/main/java/com/foundit/backend/models/*.java src/main/java/com/foundit/backend/services/*.java src/main/java/com/foundit/backend/utils/*.java

if %errorlevel% neq 0 (
    echo.
    echo Compilation failed!
    pause
    exit /b 1
)

echo.
echo Compilation successful!

:: Copy resources if they exist
if exist "src/main/resources" (
    xcopy /E /I /Y src/main/resources target/classes >nul
)

:: Run the application
echo.
echo Starting FoundIt Backend...
echo Press Ctrl+C to stop the server
echo.
java -cp ".;target/classes;lib\*;..\lib\*" com.foundit.backend.Main

pause