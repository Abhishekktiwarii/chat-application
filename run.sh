#!/bin/bash

# Redis Chat Application Runner Script

echo "=================================="
echo "Redis Chat Application Runner"
echo "=================================="
echo ""

# Check Java
echo "Checking Java installation..."
if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed. Please install Java 17 or higher."
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')
echo "✅ Java version: $JAVA_VERSION"
echo ""

# Check Maven
echo "Checking Maven installation..."
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven is not installed. Please install Maven 3.6 or higher."
    exit 1
fi

MVN_VERSION=$(mvn -version | head -n 1)
echo "✅ $MVN_VERSION"
echo ""

# Check Redis
echo "Checking Redis connection..."
if ! redis-cli ping &> /dev/null; then
    echo "❌ Redis is not running or not accessible."
    echo "Please start Redis using: redis-server"
    echo "Or on Linux: sudo systemctl start redis-server"
    echo "Or on Mac: brew services start redis"
    exit 1
fi
echo "✅ Redis is running"
echo ""

# Build and run
echo "Building and running the application..."
echo "This may take a few moments on first run..."
echo ""

mvn clean spring-boot:run

# If the script reaches here, the application has stopped
echo ""
echo "Application stopped."
