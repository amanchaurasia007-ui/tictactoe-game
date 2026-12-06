#!/bin/bash
# Tic Tac Toe Build and Run Script
# Usage: chmod +x run.sh && ./run.sh

echo "Building Tic Tac Toe Game..."
echo

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR/backend"

# Build the project
mvn clean package -DskipTests

if [ $? -eq 0 ]; then
    echo ""
    echo "Build successful!"
    echo ""
    echo "To run the game:"
    echo "  java -jar target/tictactoe-game-1.0.0.jar ../frontend"
    echo ""
else
    echo "Build failed! Check the output above for errors."
fi