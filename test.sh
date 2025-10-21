#!/bin/bash
# Compile and run tests
echo "Compiling Java source and test files..."
javac -d build src/main/java/com/assessment/*.java src/test/java/com/assessment/*.java

if [ $? -eq 0 ]; then
    echo "Compilation successful!"
    echo "Running tests..."
    java -ea -cp build com.assessment.EmployeeAnalyzerTest
else
    echo "Compilation failed!"
    exit 1
fi
