@echo off
echo Building FoundIt Application with Maven...

mvn clean package

if %errorlevel% == 0 (
    echo Build successful!
    echo Running FoundIt Application...
    mvn javafx:run
) else (
    echo Build failed. Please check the errors above.
)

pause