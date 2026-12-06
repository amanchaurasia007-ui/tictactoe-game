@echo off
REM Tic Tac Toe Game Runner
REM Usage: Double-click or run from command line

echo Starting Tic Tac Toe Game...
echo.

cd /d "%~dp0backend"

java -jar target\tictactoe-game-1.0.0.jar ..\frontend

pause