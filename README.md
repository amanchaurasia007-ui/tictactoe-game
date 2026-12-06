# Tic Tac Toe - College Project

A professional, fully-featured Tic Tac Toe game built with Java backend and modern frontend technologies.

## Features

- **Local Multiplayer (1v1)**: Two players on the same device
- **AI Opponent**: Three difficulty levels
  - Easy: Random moves
  - Medium: Strategic with occasional mistakes
  - Hard: Optimal play using Minimax algorithm
- **Theme Customization**: 5 professional themes
- **Statistics Tracking**: Wins, losses, draws, and win percentages
- **Clean UI/UX**: Responsive design with smooth animations

## Technology Stack

| Layer | Technology |
|-------|------------|
| Backend | Java 17 with SparkJava framework |
| Database | SQLite (via JDBC) |
| Frontend | HTML5, CSS3, JavaScript (ES6) |
| API | RESTful JSON endpoints |
| Build | Maven |

## Architecture

The project follows a clean, simple architecture:

```
TicTacToe/
├── backend/
│   ├── src/main/java/com/tictactoe/
│   │   ├── AppServer.java      # Main HTTP server and routes
│   │   ├── GameService.java    # Game state and rules logic
│   │   ├── AIService.java      # AI algorithms (random, strategy, minimax)
│   │   ├── GameGameState.java  # Game state data class
│   │   ├── MoveResult.java     # Move result data class
│   │   └── StatisticsService.java  # SQLite database operations
│   └── pom.xml                 # Maven dependencies
├── frontend/
│   ├── index.html              # Main application page (SPA)
│   ├── style.css               # All styles with theme support
│   ├── api.js                  # API wrapper functions
│   └── game.js                 # Game logic and UI interactions
└── database/
    └── game.db                 # SQLite database (created at runtime)
```

### Data Flow

1. **Frontend** (HTML/CSS/JS) makes HTTP requests to the backend
2. **Backend** (Java) processes requests, manages game state, runs AI
3. **Database** (SQLite) stores persistent statistics
4. **Frontend** renders updated UI based on JSON responses

## Installation

### Prerequisites

- Java 17 JDK
- Maven 3.8+
- Node.js (optional, for npm-based builds)

### Build and Run

1. **Clone the repository** (or download the project)

2. **Build the project**:
   ```bash
   cd TicTacToe/backend
   mvn clean package
   ```

3. **Run the application**:
   ```bash
   # From the TicTacToe directory
   java -jar backend/target/tictactoe-game-1.0.0.jar ../frontend
   ```

   Or from the backend directory:
   ```bash
   cd backend
   java -jar target/tictactoe-game-1.0.0.jar ../frontend
   ```

4. **Open in browser**: Navigate to `http://localhost:4567`

## API Reference

### Game Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/game/new` | Create new game |
| POST | `/api/game/move` | Make a move |
| POST | `/api/game/ai-move` | Get AI move |
| GET | `/api/game/:gameId` | Get game status |
| POST | `/api/game/reset` | Reset game |

### Statistics Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/stats` | Get all statistics |
| POST | `/api/stats/reset` | Reset statistics |

### Request/Response Examples

**Create New Game:**
```json
// Request
POST /api/game/new
{ "mode": "ai", "difficulty": "hard" }

// Response
{
  "gameId": "abc-123-def",
  "mode": "ai",
  "difficulty": "hard",
  "currentTurn": "X",
  "status": "active"
}
```

**Make a Move:**
```json
// Request
POST /api/game/move
{ "gameId": "abc-123-def", "cell": 4 }

// Response
{
  "gameId": "abc-123-def",
  "cell": 4,
  "board": ["X","O"," "," ","X","O"," "," "," "],
  "currentTurn": "O",
  "status": "active",
  "winner": null,
  "message": "Move made successfully"
}
```

## Themes

1. **Standard**: Clean modern interface with gradient accents
2. **Neon**: Dark gaming theme with glowing effects
3. **Blackboard**: Classroom-style chalkboard design
4. **Dark**: Minimal dark interface
5. **Light**: Clean light background

Themes are saved in localStorage and persist across sessions.

## Development

### Project Structure

The project follows a simple, maintainable structure. All game logic and AI algorithms are implemented in Java:

- **GameService**: Core game rules, win detection, turn management
- **AIService**: Three difficulty levels of AI opponents
- **StatisticsService**: Database persistence

### Key Design Decisions

1. **Single Page Application**: All UI state managed by JavaScript
2. **Java-only Backend**: No Python/Node.js dependencies
3. **Minimal Dependencies**: Only SparkJava, SQLite JDBC, and Gson
4. **REST API**: Clean separation between frontend and backend

## Screenshots

*Add screenshots here after running the game*

### Home Screen
- Game title and logo
- Two game mode buttons (Multiplayer, AI)
- Quick links to Statistics and Settings

### Game Screen
- 3x3 game board
- Turn indicator showing current player
- Restart and Back buttons

### Statistics Screen
- Overall statistics (games, wins, losses, draws)
- Win percentage
- Difficulty-wise breakdown

### Settings Screen
- Theme selection
- Future: Sound toggle, Reset statistics

## GitHub Setup

```bash
# Initialize git (if not already)
git init

# Add all files
git add .

# Commit
git commit -m "Initial commit: Tic Tac Toe game with AI and themes"

# Create repository on GitHub (via github.com)

# Add remote
git remote add origin https://github.com/yourusername/tictactoe.git

# Push
git push -u origin main
```

## Troubleshooting

**Port 4567 in use**: Change the port in `AppServer.java` by modifying `Spark.port(4567);`

**Database locked**: Close the application and delete `database/game.db`

**Static files not loading**: Ensure frontend folder is in correct relative path

## License

This is a college project - feel free to use as learning resource.

## Author

College Project - Built with Java and modern web technologies.