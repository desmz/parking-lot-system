#!/bin/bash

echo "=================================================="
echo "Phase 1-2 Compilation Test"
echo "=================================================="
echo ""

# Check if SQLite JAR exists
if [ ! -f "lib/sqlite-jdbc-3.45.0.0.jar" ]; then
    echo "ERROR: SQLite JDBC driver not found!"
    echo "Please download it from:"
    echo "https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.0.0/sqlite-jdbc-3.45.0.0.jar"
    echo ""
    echo "Place it in: lib/sqlite-jdbc-3.45.0.0.jar"
    exit 1
fi

echo "✓ SQLite JDBC driver found"
echo ""

# Test compilation
echo "Testing compilation..."
ant compile

if [ $? -eq 0 ]; then
    echo ""
    echo "=================================================="
    echo "✓ COMPILATION SUCCESSFUL"
    echo "=================================================="
    echo ""
    echo "You can now run the application:"
    echo "  ant run"
    echo ""
else
    echo ""
    echo "=================================================="
    echo "✗ COMPILATION FAILED"
    echo "=================================================="
    echo "Please check the error messages above."
    exit 1
fi
