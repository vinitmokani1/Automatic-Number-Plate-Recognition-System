@echo off
:: =============================================
:: ANPR System — Build & Run Script (Windows)
:: =============================================

echo ==========================================
echo   ANPR System — Build Script (Windows)
echo ==========================================

where javac >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Java not found. Install JDK 11+ from https://adoptium.net
    pause
    exit /b 1
)

set BACKEND_SRC=backend\src\main\java
set OUT_DIR=out

echo.
echo [1/3] Cleaning output directory...
if exist "%OUT_DIR%" rmdir /s /q "%OUT_DIR%"
mkdir "%OUT_DIR%"

echo [2/3] Compiling Java sources...
dir /s /b "%BACKEND_SRC%\*.java" > sources.txt
javac -d "%OUT_DIR%" @sources.txt
del sources.txt

if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Compilation failed.
    pause
    exit /b 1
)

echo [3/3] Starting ANPR server...
echo.
echo Open your browser at: http://localhost:8080
echo Press Ctrl+C to stop.
echo.

cd "%OUT_DIR%"
java -cp . com.anpr.ANPRApplication
pause
