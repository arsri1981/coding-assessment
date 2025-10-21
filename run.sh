#!/bin/bash
# Compile the Java source files
echo "Compiling Java source files..."
javac -d build src/main/java/com/assessment/*.java

if [ $? -eq 0 ]; then
    echo "Compilation successful!"
    
    # Check if a CSV file argument is provided
    if [ -z "$1" ]; then
        echo "Usage: ./run.sh <path-to-csv-file>"
        echo "Example: ./run.sh data/employees.csv"
        exit 1
    fi
    
    echo "Running analysis on: $1"
    java -cp build com.assessment.Main "$1"
else
    echo "Compilation failed!"
    exit 1
fi
