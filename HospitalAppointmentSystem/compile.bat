@echo off
echo ============================================================
echo   MediSlot - Hospital Appointment Management System
echo   Compile Script (Windows)
echo ============================================================

REM Create output directory
if not exist "out" mkdir out

REM Find all Java source files
dir /s /b src\*.java > sources.txt

echo Compiling Java sources...
javac -cp "lib\*" -d out @sources.txt

if %ERRORLEVEL% == 0 (
    echo.
    echo [SUCCESS] Compilation completed successfully!
    echo Run with: run.bat
) else (
    echo.
    echo [ERROR] Compilation failed. Check errors above.
)

del sources.txt
pause
