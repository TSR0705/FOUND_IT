#!/bin/bash

# FoundIt Backend Direct Run Script

echo "FoundIt Backend Direct Run"
echo "========================"

# Create required directories
mkdir -p logs
mkdir -p images

# Compile the Java files
echo "Compiling Java files..."
javac -cp ".:../lib/*" -d target/classes src/main/java/com/foundit/backend/Main.java src/main/java/com/foundit/backend/controllers/*.java src/main/java/com/foundit/backend/db/*.java src/main/java/com/foundit/backend/models/*.java src/main/java/com/foundit/backend/services/*.java src/main/java/com/foundit/backend/utils/*.java

if [ $? -ne 0 ]; then
    echo ""
    echo "Compilation failed!"
    exit 1
fi

echo ""
echo "Compilation successful!"

# Copy resources if they exist
if [ -d "src/main/resources" ]; then
    cp -r src/main/resources/* target/classes/ 2>/dev/null || true
fi

# Run the application
echo ""
echo "Starting FoundIt Backend..."
echo "Press Ctrl+C to stop the server"
echo ""
java -cp ".:target/classes:../lib/*" com.foundit.backend.Main