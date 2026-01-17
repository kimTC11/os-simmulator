#!/bin/bash

# Compilation script for OS Simulation Project
# Compiles all Java source files into the bin directory

echo "=================================="
echo "  OS Simulation - Compilation"
echo "=================================="

# Clean previous build
echo "Cleaning previous build..."
rm -rf bin/*

# Compile all Java files
echo "Compiling Java source files..."
javac -d bin -sourcepath src src/*.java

if [ $? -eq 0 ]; then
    echo "✓ Compilation successful!"
    echo ""
    echo "To run the simulation:"
    echo "  cd bin && java OSSimulator"
    echo ""
else
    echo "✗ Compilation failed!"
    exit 1
fi
