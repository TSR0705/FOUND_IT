#!/bin/bash

# FoundIt Demo Script
# This script launches the FoundIt application in demo mode

# Check if Java is installed
if ! command -v java &> /dev/null
then
    echo "Java is not installed. Please install Java 21 or later."
    exit 1
fi

# Check if the demo config file exists, if not create it
if [ ! -f "demo_config.properties" ]; then
    echo "Creating demo configuration file..."
    echo "# Demo configuration file" > demo_config.properties
    echo "# When this file exists, the application will run in demo mode" >> demo_config.properties
    echo "demo.mode=true" >> demo_config.properties
    echo "mock.apis=true" >> demo_config.properties
    echo "local.websocket=true" >> demo_config.properties
fi

# Find the JAR file
JAR_FILE=$(ls target/FoundItFrontend-*.jar 2>/dev/null | head -n 1)

if [ -z "$JAR_FILE" ]; then
    echo "JAR file not found. Please build the project first using 'mvn clean package'"
    exit 1
fi

echo "Launching FoundIt in demo mode..."
echo "Demo configuration file: demo_config.properties"
echo "JAR file: $JAR_FILE"
echo ""

# Run the application
java -jar "$JAR_FILE"

echo "FoundIt demo session ended."