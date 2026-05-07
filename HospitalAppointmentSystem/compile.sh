#!/bin/bash
echo "============================================================"
echo "  MediSlot - Hospital Appointment Management System"
echo "  Compile Script (Linux / macOS)"
echo "============================================================"

# Create output directory
mkdir -p out

# Find all Java source files
find src -name "*.java" > sources.txt

echo "Compiling Java sources..."
javac -cp "lib/*" -d out @sources.txt

if [ $? -eq 0 ]; then
    echo ""
    echo "[SUCCESS] Compilation completed successfully!"
    echo "Run with: ./run.sh"
else
    echo ""
    echo "[ERROR] Compilation failed. Check errors above."
fi

rm -f sources.txt
