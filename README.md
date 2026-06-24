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

## Main Components

### Main Application Class
- `Main.java` - Entry point of the application that initializes the JavaFX runtime and sets up the primary stage

### Scene Manager
- `SceneManager.java` - Centralized scene management system that handles switching between different screens:
  - Login screen
  - Registration screen
  - Home dashboard
  - Report lost/found item screen
  - Search for items screen
- Implements scene caching for improved performance
- Applies consistent CSS styling across all scenes

### Login Screen
- `login.fxml` - UI layout with:
  - Email input field
  - Password input field
  - Login button
  - Register button
- `LoginController.java` - Controller with:
  - Email validation (must end with @srmist.edu.in)
  - Password validation (not empty)
  - Console output of email/password on submit
  - Navigation to register screen
  - Popup notifications for validation errors and success

### Registration Screen
- `register.fxml` - UI layout with:
  - Name input field
  - Email input field
  - Password input field
  - Register button
  - Back to login button
- `RegisterController.java` - Controller with:
  - Name validation (not empty)
  - Email validation (must end with @srmist.edu.in)
  - Password validation (not empty)
  - Console output of user details on submit
  - Navigation back to login screen
  - Popup notifications for validation errors and success

### Home Screen
- `home.fxml` - UI layout with:
  - Report Lost Item button
  - Report Found Item button
  - Search Items button
  - My Reports button (optional for prototype)
  - Logout button
- `HomeController.java` - Controller with:
  - Navigation to report item screen (for both lost and found items)
  - Navigation to search items screen
  - My Reports functionality (placeholder for prototype)
  - Logout functionality
  - Popup notifications for user actions

### Report Item Screen
- `report_item.fxml` - UI layout with:
  - Type selection (Lost/Found radio buttons)
  - Item Name input
  - Category dropdown
  - Description text area
  - Location input
  - Date picker
  - Photo upload (file chooser)
  - Contact Info input
  - Submit button
  - Cancel button
- `ReportItemController.java` - Controller with:
  - File chooser for photo selection
  - Input validation
  - Console output of all item details on submit
  - Navigation back to home screen
  - Popup notifications for validation errors, success, and simulated "Match found!" notifications

### Search Items Screen
- `search_item.fxml` - UI layout with:
  - Category dropdown filter
  - Type dropdown filter
  - Location input filter
  - Date range picker filters (start/end date)
  - Keyword input filter
  - Search button
  - Clear filters button
  - Results display in cards with:
    - Image placeholder
    - Item name
    - Category
    - Type
    - Location
    - Date
    - Contact info
  - Back to home button
- `SearchItemController.java` - Controller with:
  - Filter handling
  - Mock data display for prototype
  - Card-based results display with color-coded statuses
  - Navigation back to home screen
  - Popup notifications for search actions

### Models
- `User` - Represents application users
- `Item` - Represents lost/found items

## Validation Rules
1. Email must end with "@srmist.edu.in" (for both login and registration)
2. Password cannot be empty
3. Name cannot be empty (for registration)
4. Item Name, Category, and Location cannot be empty (for report item)
5. On successful validation, user details are printed to console
6. On failed validation, appropriate error messages are displayed in popup notifications

