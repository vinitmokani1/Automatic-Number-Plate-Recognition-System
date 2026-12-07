#!/bin/bash
# =============================================
# ANPR System — Build & Run Script (Linux/Mac)
# =============================================

echo "╔═══════════════════════════════════════╗"
echo "║  ANPR System — Build Script           ║"
echo "╚═══════════════════════════════════════╝"

# Check Java
if ! command -v javac &> /dev/null; then
    echo "ERROR: Java not found. Please install JDK 11 or higher."
    echo "Download: https://adoptium.net"
    exit 1
fi

JAVA_VER=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
echo "Java version: $JAVA_VER detected"

# Directories
BACKEND_SRC="backend/src/main/java"
OUT_DIR="out"

echo ""
echo "[1/3] Cleaning output directory..."
rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

echo "[2/3] Compiling Java sources..."
find "$BACKEND_SRC" -name "*.java" > sources.txt
javac -d "$OUT_DIR" @sources.txt
rm sources.txt

if [ $? -ne 0 ]; then
    echo "ERROR: Compilation failed."
    exit 1
fi

echo "[3/3] Starting ANPR server..."
echo ""
echo "Open your browser at: http://localhost:8080"
echo "Press Ctrl+C to stop."
echo ""

cd "$OUT_DIR"
java -cp . com.anpr.ANPRApplication
