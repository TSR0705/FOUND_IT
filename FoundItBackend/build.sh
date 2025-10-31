#!/bin/bash

# FoundIt Backend Build Script

echo "Building FoundIt Backend..."

# Create logs directory if it doesn't exist
mkdir -p logs

# Create images directory if it doesn't exist
mkdir -p images

# Run Maven build
mvn clean package

if [ $? -eq 0 ]; then
    echo "Build successful!"
    echo "JAR file location: target/FoundItBackend-1.0-SNAPSHOT.jar"
    echo ""
    echo "To run the application:"
    echo "  java -jar target/FoundItBackend-1.0-SNAPSHOT.jar"
    echo ""
    echo "To run with Docker:"
    echo "  docker-compose up --build"
else
    echo "Build failed!"
    exit 1
fi