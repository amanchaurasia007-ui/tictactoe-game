package com.tictactoe;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Core game logic service
 * Manages game states and enforces game rules
 */
public class GameService {

    private final Map<String, GameGameState> games = new ConcurrentHashMap<>();

    /**
     * Create a new game
     * @param mode "multiplayer" or "ai"
     * @param difficulty "easy", "medium", or "hard"
     * @return the new game ID
     */
    public String newGame(String mode, String difficulty) {
        String gameId = UUID.randomUUID().toString();
        char[] board = new char[9];
        for (int i = 0; i < 9; i++) {
            board[i] = ' ';
        }
        GameGameState state = new GameGameState(gameId, board, 'X', "active", mode, difficulty, null);
        games.put(gameId, state);
        return gameId;
    }

    /**
     * Make a move in the game
     * @param gameId the game ID
     * @param cell the cell index (0-8)
     * @return the result of the move
     */
    public MoveResult makeMove(String gameId, int cell) {
        GameGameState state = games.get(gameId);
        if (state == null) {
            return new MoveResult(new char[9], ' ', "error", "", "Game not found");
        }

        // Check if game is active
        if (!state.getStatus().equals("active")) {
            return new MoveResult(state.getBoard(), state.getCurrentTurn(), state.getStatus(),
                    state.getWinner(), "Game is already over");
        }

        // Check if cell is valid and empty
        if (cell < 0 || cell > 8) {
            return new MoveResult(state.getBoard(), state.getCurrentTurn(), "error",
                    "", "Invalid cell index");
        }
        if (state.getBoard()[cell] != ' ') {
            return new MoveResult(state.getBoard(), state.getCurrentTurn(), "error",
                    "", "Cell already occupied");
        }

        // Make the move
        char[] newBoard = state.getBoard().clone();
        newBoard[cell] = state.getCurrentTurn();

        // Check for win or draw
        String result = checkGameResult(newBoard);
        String winner = null;
        String status;
        String message = "";

        if (result.equals("win")) {
            status = "win";
            winner = String.valueOf(state.getCurrentTurn());
            message = "Player " + winner + " wins!";
        } else if (result.equals("draw")) {
            status = "draw";
            message = "Game ended in a draw!";
        } else {
            // Switch turns
            status = "active";
            message = "Move made successfully";
        }

        char nextTurn = state.getCurrentTurn() == 'X' ? 'O' : 'X';

        // Update game state
        GameGameState newState = new GameGameState(gameId, newBoard, nextTurn, status,
                state.getMode(), state.getDifficulty(), winner);
        games.put(gameId, newState);

        return new MoveResult(newBoard, nextTurn, status, winner, message);
    }

    /**
     * Get the current game state
     * @param gameId the game ID
     * @return the game state
     */
    public GameGameState getGameState(String gameId) {
        return games.get(gameId);
    }

    /**
     * Reset a game
     * @param gameId the game ID
     */
    public void resetGame(String gameId) {
        games.remove(gameId);
    }

    /**
     * Get the difficulty for a game
     * @param gameId the game ID
     * @return the difficulty level
     */
    public String getDifficulty(String gameId) {
        GameGameState state = games.get(gameId);
        return state != null ? state.getDifficulty() : "medium";
    }

    /**
     * Check if the game is over and who won
     * @param board the current board
     * @return "win", "draw", or "ongoing"
     */
    private String checkGameResult(char[] board) {
        // Winning combinations
        int[][] wins = {
                {0, 1, 2}, {3, 4, 5}, {6, 7, 8},  // Rows
                {0, 3, 6}, {1, 4, 7}, {2, 5, 8},  // Columns
                {0, 4, 8}, {2, 4, 6}               // Diagonals
        };

        // Check for win
        for (int[] win : wins) {
            if (board[win[0]] != ' ' &&
                board[win[0]] == board[win[1]] &&
                board[win[1]] == board[win[2]]) {
                return "win";
            }
        }

        // Check for draw
        for (char c : board) {
            if (c == ' ') {
                return "ongoing";
            }
        }

        return "draw";
    }
}