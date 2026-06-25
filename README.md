# FoundIt - Lost and Found Application

## Project Overview
FoundIt is a JavaFX desktop application for managing lost and found items. Users can report lost items, search for found items, and connect with others who have found their belongings.

## Project Structure
```
src/
├── main/
│   ├── java/
│   │   └── com/foundit/
│   │       ├── ui/           # Main application and scene management
│   │       ├── controllers/  #FXML controllers for each screen
│   │       ├── models/       # Data models (User, Item)
│   │       └── utils/        # Utility classes (API client, notifications)
│   └── resources/
│       ├── fxml/             #FXML layout files
│       └── css/              # Stylesheets
```

## Dependencies
- JavaFX 21.0.8
- Gson 2.10.1

## Setup Instructions

### Prerequisites
1. Java 21
2. JavaFX SDK 21.0.8
3. Maven (optional, for building)

### Installing JavaFX
JavaFX SDK 21.0.8 should already be installed at:
`C:\Users\tanma\Downloads\openjfx-21.0.8_windows-x64_bin-sdk\javafx-sdk-21.0.8`

### Setting up JavaFX with your IDE
If you're using an IDE like IntelliJ IDEA or Eclipse, you'll need to add the JavaFX SDK to your project:
1. In your IDE, go to project settings
2. Add the JavaFX SDK lib directory to your module path or classpath:
   `C:\Users\tanma\Downloads\openjfx-21.0.8_windows-x64_bin-sdk\javafx-sdk-21.0.8\lib`
3. Add the required VM options: 
   `--module-path "C:\Users\tanma\Downloads\openjfx-21.0.8_windows-x64_bin-sdk\javafx-sdk-21.0.8\lib" --add-modules javafx.controls,javafx.fxml`

### Running the Application with Maven
```bash
mvn javafx:run
```

### Running the Application Manually
If you don't have Maven installed:

1. First, compile the application:
```bash
javac --module-path "C:\Users\tanma\Downloads\openjfx-21.0.8_windows-x64_bin-sdk\javafx-sdk-21.0.8\lib;lib" --add-modules javafx.controls,javafx.fxml -d target/classes src/main/java/module-info.java src/main/java/com/foundit/**/*.java
```

2. Copy the resources to the target/classes directory:
```bash
mkdir target\classes\fxml
mkdir target\classes\css
copy src\main\resources\fxml\*.fxml target\classes\fxml\
copy src\main\resources\css\*.css target\classes\css\
```

3. Then run the application:
```bash
java --module-path "C:\Users\tanma\Downloads\openjfx-21.0.8_windows-x64_bin-sdk\javafx-sdk-21.0.8\lib;lib" --add-modules javafx.controls,javafx.fxml -cp target/classes com.foundit.ui.Main
```

4. Or simply run the provided batch file:
```bash
run.bat
```

## Features
- User authentication (login/registration)
- Report lost items
- Report found items
- Search for items
- My reports (optional for prototype)
- Popup notifications for user feedback
- Modern UI with rounded buttons and hover effects
- Card-based layout for search results
- Color-coded statuses
- Responsive UI with CSS styling
- Scene caching for improved performance

## Validation Rules
1. Email must end with "@srmist.edu.in" (for both login and registration)
2. Password cannot be empty
3. Name cannot be empty (for registration)
4. Item Name, Category, and Location cannot be empty (for report item)
5. On successful validation, user details are printed to console
6. On failed validation, appropriate error messages are displayed in popup notifications

