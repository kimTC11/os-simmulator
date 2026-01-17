#!/bin/bash

# Run script for OS Simulation Project

echo "=================================="
echo "   OS Simulation - Running"
echo "=================================="

# Check if bin directory exists and has class files
if [ ! -d "bin" ] || [ ! -f "bin/OSSimulator.class" ]; then
    echo "Class files not found. Compiling first..."
    ./compile.sh
    echo ""
fi

# Run the simulation
cd bin && java OSSimulator
