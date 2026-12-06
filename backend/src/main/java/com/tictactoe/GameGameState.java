package com.tictactoe;

/**
 * Represents the state of a game
 */
public class GameGameState {
    private final String gameId;
    private final char[] board;
    private final char currentTurn;
    private final String status; // "active", "win", "draw", "error"
    private final String mode;   // "multiplayer" or "ai"
    private final String difficulty; // "easy", "medium", "hard"
    private final String winner;

    public GameGameState(String gameId, char[] board, char currentTurn, String status,
                         String mode, String difficulty, String winner) {
        this.gameId = gameId;
        this.board = board;
        this.currentTurn = currentTurn;
        this.status = status;
        this.mode = mode;
        this.difficulty = difficulty;
        this.winner = winner;
    }

    public String getGameId() { return gameId; }
    public char[] getBoard() { return board; }
    public char getCurrentTurn() { return currentTurn; }
    public String getStatus() { return status; }
    public String getMode() { return mode; }
    public String getDifficulty() { return difficulty; }
    public String getWinner() { return winner; }
}