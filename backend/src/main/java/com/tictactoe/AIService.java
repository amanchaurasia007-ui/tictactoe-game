package com.tictactoe;

import java.util.*;

/**
 * AI Service implementing different difficulty levels
 * - Easy: Random moves
 * - Medium: Basic strategy with occasional mistakes
 * - Hard: Minimax algorithm (optimal play)
 */
public class AIService {

    private final Map<String, GameGameState> games = new HashMap<>();
    private final Random random = new Random();

    /**
     * Get AI move based on difficulty
     * @param gameId The game ID
     * @return The move result including board state
     */
    public MoveResult getAIMove(String gameId) {
        GameService gameService = new GameService();
        GameGameState state = gameService.getGameState(gameId);

        if (state == null) {
            return new MoveResult(new char[9], ' ', "error", "", "Game not found");
        }

        int aiCell = getNextAIMove(state.getBoard(), state.getDifficulty(), state.getCurrentTurn());
        return gameService.makeMove(gameId, aiCell);
    }

    /**
     * Calculate the best AI move
     * @param board Current board state
     * @param difficulty AI difficulty level
     * @param player Current player ('X' or 'O')
     * @return The cell index to play
     */
    private int getNextAIMove(char[] board, String difficulty, char player) {
        char aiSymbol = player;
        char humanSymbol = player == 'X' ? 'O' : 'X';

        switch (difficulty.toLowerCase()) {
            case "easy":
                return getRandomValidMove(board);
            case "medium":
                return getMediumMove(board, aiSymbol, humanSymbol);
            case "hard":
            default:
                return getBestMove(board, aiSymbol, humanSymbol);
        }
    }

    /**
     * Easy difficulty - Random valid move
     */
    private int getRandomValidMove(char[] board) {
        List<Integer> validMoves = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            if (board[i] == ' ') {
                validMoves.add(i);
            }
        }

        if (validMoves.isEmpty()) {
            return -1;
        }

        return validMoves.get(random.nextInt(validMoves.size()));
    }

    /**
     * Medium difficulty - Basic strategy with occasional mistakes
     */
    private int getMediumMove(char[] board, char aiSymbol, char humanSymbol) {
        // 85% chance to use good strategy, 15% chance to make a random move
        if (random.nextDouble() < 0.85) {
            // Try to win
            int winningMove = findWinningMove(board, aiSymbol);
            if (winningMove != -1) {
                return winningMove;
            }

            // Block human from winning
            int blockingMove = findWinningMove(board, humanSymbol);
            if (blockingMove != -1) {
                return blockingMove;
            }

            // Take center if available
            if (board[4] == ' ') {
                return 4;
            }

            // Take a corner
            int corner = findBestCorner(board);
            if (corner != -1) {
                return corner;
            }

            // Take any available side
            return getRandomValidMoveFromOptions(board, new int[]{1, 3, 5, 7});
        }

        // Make a random move (intentional mistake)
        return getRandomValidMove(board);
    }

    /**
     * Hard difficulty - Minimax algorithm
     */
    private int getBestMove(char[] board, char aiSymbol, char humanSymbol) {
        int bestScore = Integer.MIN_VALUE;
        int bestMove = -1;

        for (int i = 0; i < 9; i++) {
            if (board[i] == ' ') {
                board[i] = aiSymbol;
                int score = minimax(board, 0, false, aiSymbol, humanSymbol);
                board[i] = ' ';

                if (score > bestScore) {
                    bestScore = score;
                    bestMove = i;
                }
            }
        }

        return bestMove;
    }

    /**
     * Minimax algorithm implementation
     */
    private int minimax(char[] board, int depth, boolean isMaximizing, char aiSymbol, char humanSymbol) {
        String result = checkWinner(board);

        if (result.equals("win")) {
            // Check if AI won (based on whose turn we're at)
            return evaluateBoard(board, aiSymbol, humanSymbol);
        }
        if (result.equals("draw")) {
            return 0;
        }

        if (isMaximizing) {
            int bestEval = Integer.MIN_VALUE;
            for (int i = 0; i < 9; i++) {
                if (board[i] == ' ') {
                    board[i] = aiSymbol;
                    int eval = minimax(board, depth + 1, false, aiSymbol, humanSymbol);
                    board[i] = ' ';
                    bestEval = Math.max(bestEval, eval);
                }
            }
            return bestEval;
        } else {
            int bestEval = Integer.MAX_VALUE;
            for (int i = 0; i < 9; i++) {
                if (board[i] == ' ') {
                    board[i] = humanSymbol;
                    int eval = minimax(board, depth + 1, true, aiSymbol, humanSymbol);
                    board[i] = ' ';
                    bestEval = Math.min(bestEval, eval);
                }
            }
            return bestEval;
        }
    }

    /**
     * Evaluate the board - positive for AI win, negative for human win
     */
    private int evaluateBoard(char[] board, char aiSymbol, char humanSymbol) {
        // Check rows
        for (int i = 0; i < 3; i++) {
            if (board[i * 3] != ' ' && board[i * 3] == board[i * 3 + 1] && board[i * 3 + 1] == board[i * 3 + 2]) {
                if (board[i * 3] == aiSymbol) return 100 - i;
                if (board[i * 3] == humanSymbol) return i - 100;
            }
        }
        // Check columns
        for (int i = 0; i < 3; i++) {
            if (board[i] != ' ' && board[i] == board[i + 3] && board[i + 3] == board[i + 6]) {
                if (board[i] == aiSymbol) return 100 - i;
                if (board[i] == humanSymbol) return i - 100;
            }
        }
        // Check diagonals
        if (board[0] != ' ' && board[0] == board[4] && board[4] == board[8]) {
            if (board[0] == aiSymbol) return 100;
            if (board[0] == humanSymbol) return -100;
        }
        if (board[2] != ' ' && board[2] == board[4] && board[4] == board[6]) {
            if (board[2] == aiSymbol) return 100;
            if (board[2] == humanSymbol) return -100;
        }
        return 0;
    }

    /**
     * Check if there's a winning move for the given symbol
     */
    private int findWinningMove(char[] board, char symbol) {
        // Check rows
        for (int i = 0; i < 3; i++) {
            if (isTwoInRow(board, symbol, i * 3, i * 3 + 1, i * 3 + 2)) {
                return getEmptyCell(board, i * 3, i * 3 + 1, i * 3 + 2);
            }
        }
        // Check columns
        for (int i = 0; i < 3; i++) {
            if (isTwoInRow(board, symbol, i, i + 3, i + 6)) {
                return getEmptyCell(board, i, i + 3, i + 6);
            }
        }
        // Check diagonals
        if (isTwoInRow(board, symbol, 0, 4, 8)) {
            return getEmptyCell(board, 0, 4, 8);
        }
        if (isTwoInRow(board, symbol, 2, 4, 6)) {
            return getEmptyCell(board, 2, 4, 6);
        }
        return -1;
    }

    /**
     * Check if two cells in a row have the same symbol and the third is empty
     */
    private boolean isTwoInRow(char[] board, char symbol, int a, int b, int c) {
        return (board[a] == symbol && board[b] == symbol && board[c] == ' ') ||
               (board[a] == symbol && board[c] == symbol && board[b] == ' ') ||
               (board[b] == symbol && board[c] == symbol && board[a] == ' ');
    }

    /**
     * Get the empty cell in a potential winning row
     */
    private int getEmptyCell(char[] board, int a, int b, int c) {
        if (board[a] == ' ') return a;
        if (board[b] == ' ') return b;
        if (board[c] == ' ') return c;
        return -1;
    }

    /**
     * Find the best available corner
     */
    private int findBestCorner(char[] board) {
        int[] corners = {0, 2, 6, 8};
        for (int corner : corners) {
            if (board[corner] == ' ') {
                return corner;
            }
        }
        return -1;
    }

    /**
     * Get a random valid move from specified options
     */
    private int getRandomValidMoveFromOptions(char[] board, int[] options) {
        List<Integer> valid = new ArrayList<>();
        for (int opt : options) {
            if (board[opt] == ' ') {
                valid.add(opt);
            }
        }
        if (valid.isEmpty()) {
            return getRandomValidMove(board);
        }
        return valid.get(random.nextInt(valid.size()));
    }

    /**
     * Check winner using GameService logic
     */
    private String checkWinner(char[] board) {
        int[][] wins = {
                {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
                {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
                {0, 4, 8}, {2, 4, 6}
        };

        for (int[] win : wins) {
            if (board[win[0]] != ' ' && board[win[0]] == board[win[1]] && board[win[1]] == board[win[2]]) {
                return "win";
            }
        }

        for (char c : board) {
            if (c == ' ') {
                return "ongoing";
            }
        }
        return "draw";
    }
}