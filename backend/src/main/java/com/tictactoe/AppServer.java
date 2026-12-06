package com.tictactoe;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import spark.Spark;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Main HTTP Server for Tic Tac Toe Game
 * Uses SparkJava framework for REST API endpoints
 */
public class AppServer {

    private static final Gson gson = new Gson();
    private static final GameService gameService = new GameService();
    private static final StatisticsService statsService = new StatisticsService();
    private static final AIService aiService = new AIService();

    public static void main(String[] args) {
        // Configure SparkJava
        int port = 4567;
        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.isEmpty()) {
            try {
                port = Integer.parseInt(envPort);
            } catch (NumberFormatException e) {
                // Use default port
            }
        }
        Spark.port(port);
        Spark.ipAddress("0.0.0.0");

        // Create database directory if it doesn't exist (relative to working dir)
        try {
            Path dbDir = Paths.get("database");
            if (Files.notExists(dbDir)) {
                Files.createDirectories(dbDir);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Spark automatically serves static files from classpath:public/ (bundled in JAR)

        // Serve the main game page (SPA) from classpath resources
        Spark.get("/", (req, res) -> {
            res.type("text/html");
            return loadResourceAsString("/game.html");
        });

        Spark.get("/game", (req, res) -> {
            res.type("text/html");
            return loadResourceAsString("/game.html");
        });

        // API Endpoints
        setupGameRoutes();

        // Start the server
        Spark.init();
        System.out.println("Tic Tac Toe Server running on http://localhost:4567");
    }

    private static void setupGameRoutes() {
        // Create a new game
        Spark.post("/api/game/new", (req, res) -> {
            res.type("application/json");
            JsonObject params = gson.fromJson(req.body(), JsonObject.class);
            String mode = params.has("mode") ? params.get("mode").getAsString() : "multiplayer";
            String difficulty = params.has("difficulty") ? params.get("difficulty").getAsString() : "medium";

            String gameId = gameService.newGame(mode, difficulty);

            JsonObject response = new JsonObject();
            response.addProperty("gameId", gameId);
            response.addProperty("mode", mode);
            response.addProperty("difficulty", difficulty);
            response.addProperty("currentTurn", "X");
            response.addProperty("status", "active");
            response.addProperty("board", gson.toJson(new char[]{' ',' ',' ',' ',' ',' ',' ',' ',' '}));

            return response.toString();
        });

        // Make a move
        Spark.post("/api/game/move", (req, res) -> {
            res.type("application/json");
            JsonObject params = gson.fromJson(req.body(), JsonObject.class);
            String gameId = params.get("gameId").getAsString();
            int cell = params.get("cell").getAsInt();

            MoveResult result = gameService.makeMove(gameId, cell);

            JsonObject response = new JsonObject();
            response.addProperty("gameId", gameId);
            response.addProperty("cell", cell);
            response.addProperty("board", gson.toJson(result.getBoard()));
            response.addProperty("currentTurn", String.valueOf(result.getCurrentTurn()));
            response.addProperty("status", result.getStatus());
            response.addProperty("winner", result.getWinner());
            response.addProperty("message", result.getMessage());

            // Record statistics when a game ends
            if (result.getStatus().equals("win") || result.getStatus().equals("draw")) {
                statsService.recordGame(result.getStatus(), gameService.getDifficulty(gameId));
            }

            return response.toString();
        });

        // AI move
        Spark.post("/api/game/ai-move", (req, res) -> {
            res.type("application/json");
            JsonObject params = gson.fromJson(req.body(), JsonObject.class);
            String gameId = params.get("gameId").getAsString();

            MoveResult aiResult = aiService.getAIMove(gameId);

            JsonObject response = new JsonObject();
            response.addProperty("gameId", gameId);
            response.addProperty("cell", aiResult.getLastMove());
            response.addProperty("board", gson.toJson(aiResult.getBoard()));
            response.addProperty("currentTurn", String.valueOf(aiResult.getCurrentTurn()));
            response.addProperty("status", aiResult.getStatus());
            response.addProperty("winner", aiResult.getWinner());
            response.addProperty("message", aiResult.getMessage());

            // Record statistics when a game ends
            if (aiResult.getStatus().equals("win") || aiResult.getStatus().equals("draw")) {
                statsService.recordGame(aiResult.getStatus(), gameService.getDifficulty(gameId));
            }

            return response.toString();
        });

        // Get game status
        Spark.get("/api/game/:gameId", (req, res) -> {
            res.type("application/json");
            String gameId = req.params(":gameId");
            GameGameState state = gameService.getGameState(gameId);

            if (state == null) {
                JsonObject err = new JsonObject();
                err.addProperty("error", "Game not found");
                return err.toString();
            }

            JsonObject response = new JsonObject();
            response.addProperty("gameId", gameId);
            response.addProperty("board", gson.toJson(state.getBoard()));
            response.addProperty("currentTurn", String.valueOf(state.getCurrentTurn()));
            response.addProperty("status", state.getStatus());
            response.addProperty("mode", state.getMode());
            response.addProperty("difficulty", state.getDifficulty());
            response.addProperty("winner", state.getWinner());

            return response.toString();
        });

        // Reset game
        Spark.post("/api/game/reset", (req, res) -> {
            res.type("application/json");
            JsonObject params = gson.fromJson(req.body(), JsonObject.class);
            String gameId = params.get("gameId").getAsString();

            gameService.resetGame(gameId);

            JsonObject response = new JsonObject();
            response.addProperty("gameId", gameId);
            response.addProperty("board", gson.toJson(new char[]{' ',' ',' ',' ',' ',' ',' ',' ',' '}));
            response.addProperty("currentTurn", "X");
            response.addProperty("status", "active");
            response.addProperty("message", "Game reset successfully");

            return response.toString();
        });

        // Statistics endpoints
        Spark.get("/api/stats", (req, res) -> {
            res.type("application/json");
            return statsService.getAllStatistics().toString();
        });

        Spark.post("/api/stats/reset", (req, res) -> {
            res.type("application/json");
            statsService.resetAllStatistics();
            JsonObject response = new JsonObject();
            response.addProperty("message", "Statistics reset successfully");
            return response.toString();
        });
    }

    private static String loadResourceAsString(String path) {
        try (var is = AppServer.class.getResourceAsStream(path)) {
            if (is != null) {
                return new String(is.readAllBytes());
            }
            // Fallback to disk if not in JAR
            return Files.readString(Paths.get(frontendPath, path));
        } catch (IOException e) {
            return "<html><body><h1>Resource not found: " + path + "</h1></body></html>";
        }
    }
}