package com.tictactoe;

/**
 * Represents the result of a move
 */
public class MoveResult {
    private final char[] board;
    private final char currentTurn;
    private final String status;
    private final String winner;
    private final String message;
    private final int lastMove;

    public MoveResult(char[] board, char currentTurn, String status, String winner, String message) {
        this(board, currentTurn, status, winner, message, -1);
    }

    public MoveResult(char[] board, char currentTurn, String status, String winner, String message, int lastMove) {
        this.board = board;
        this.currentTurn = currentTurn;
        this.status = status;
        this.winner = winner;
        this.message = message;
        this.lastMove = lastMove;
    }

    public char[] getBoard() { return board; }
    public char getCurrentTurn() { return currentTurn; }
    public String getStatus() { return status; }
    public String getWinner() { return winner; }
    public String getMessage() { return message; }
    public int getLastMove() { return lastMove; }
}