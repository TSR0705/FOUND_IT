@echo off
echo Compiling FoundIt Application...

if not exist "target" mkdir target
if not exist "target\classes" mkdir target\classes
if not exist "target\classes\fxml" mkdir target\classes\fxml
if not exist "target\classes\css" mkdir target\classes\css

echo Copying resources...
xcopy /Y src\main\resources\fxml\*.fxml target\classes\fxml\ >nul
xcopy /Y src\main\resources\css\*.css target\classes\css\ >nul

echo Compiling Java files...
javac --module-path "javafx-sdk-20/javafx-sdk-20.0.2/lib;lib" --add-modules javafx.controls,javafx.fxml -d target/classes src/main/java/module-info.java src/main/java/com/foundit/ui/Main.java src/main/java/com/foundit/ui/SceneManager.java src/main/java/com/foundit/controllers/*.java src/main/java/com/foundit/models/*.java src/main/java/com/foundit/utils/*.java

if %errorlevel% == 0 (
    echo Compilation successful!
    echo Running FoundIt Application...
    java --module-path "javafx-sdk-20/javafx-sdk-20.0.2/lib;lib" --add-modules javafx.controls,javafx.fxml -cp "target/classes;lib/*" com.foundit.ui.Main
    echo.
    echo Application finished with exit code: %errorlevel%
) else (
    echo Compilation failed. Please check the errors above.
)

echo.
echo Press any key to close this window.
pause >nul