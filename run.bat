@echo off
REM Tic Tac Toe Build and Run Script
REM Usage: Double-click or run from command line

echo Building Tic Tac Toe Game...
echo.

cd /d "%~dp0backend"

REM Build the project
mvn clean package -DskipTests

if %errorlevel% equ 0 (
    echo.
    echo Build successful!
    echo.
    echo To run the game:
    echo   java -jar target\tictactoe-game-1.0.0.jar ..\frontend
    echo.
) else (
    echo Build failed! Check the output above for errors.
    pause
)

pause