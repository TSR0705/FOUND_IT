@echo off
echo Compiling FoundIt Backend...

if not exist "target" mkdir target
if not exist "target\classes" mkdir target\classes

javac -d target/classes -cp "src/main/java;../lib/*" src/main/java/com/foundit/backend/*.java src/main/java/com/foundit/backend/db/*.java src/main/java/com/foundit/backend/models/*.java src/main/java/com/foundit/backend/utils/*.java src/main/java/com/foundit/backend/services/*.java src/main/java/com/foundit/backend/controllers/*.java

if %errorlevel% == 0 (
    echo Compilation successful!
    echo Running FoundIt Backend...
    java -cp "target/classes;../lib/*" com.foundit.backend.Main
) else (
    echo Compilation failed. Please check the errors above.
)

pause