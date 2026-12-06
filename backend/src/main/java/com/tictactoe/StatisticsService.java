package com.tictactoe;

import com.google.gson.JsonObject;
import org.sqlite.JDBC;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for managing game statistics using SQLite
 */
public class StatisticsService {

    private static final String DB_URL = "jdbc:sqlite:database/game.db";
    private Connection connection;

    public StatisticsService() {
        initDatabase();
    }

    /**
     * Initialize the database and create table if not exists
     */
    private void initDatabase() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            Statement stmt = connection.createStatement();
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS statistics (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    total_games INTEGER DEFAULT 0,
                    wins INTEGER DEFAULT 0,
                    losses INTEGER DEFAULT 0,
                    draws INTEGER DEFAULT 0,
                    difficulty TEXT DEFAULT 'medium',
                    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """);

            // Create separate tables for each difficulty if they don't exist
            stmt.execute("CREATE TABLE IF NOT EXISTS stats_easy (id INTEGER PRIMARY KEY, total_games INTEGER, wins INTEGER, losses INTEGER, draws INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS stats_medium (id INTEGER PRIMARY KEY, total_games INTEGER, wins INTEGER, losses INTEGER, draws INTEGER)");
            stmt.execute("CREATE TABLE IF NOT EXISTS stats_hard (id INTEGER PRIMARY KEY, total_games INTEGER, wins INTEGER, losses INTEGER, draws INTEGER)");

            stmt.close();

            // Ensure row exists for each difficulty
            ensureStatsRow("easy");
            ensureStatsRow("medium");
            ensureStatsRow("hard");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Ensure a stats row exists for the given difficulty
     */
    private void ensureStatsRow(String difficulty) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(
            "SELECT COUNT(*) FROM stats_" + difficulty + " WHERE id = 1");
        ResultSet rs = ps.executeQuery();
        if (rs.next() && rs.getInt(1) == 0) {
            ps.close();
            ps = connection.prepareStatement(
                "INSERT INTO stats_" + difficulty + " (id, total_games, wins, losses, draws) VALUES (1, 0, 0, 0, 0)");
            ps.executeUpdate();
            ps.close();
        }
        rs.close();
    }

    /**
     * Record a game result
     * @param result "win", "loss", or "draw"
     * @param difficulty The AI difficulty level
     */
    public void recordGame(String result, String difficulty) {
        try {
            // Record to main table (for AI games, wins count as player wins)
            PreparedStatement ps = connection.prepareStatement(
                "UPDATE statistics SET total_games = total_games + 1, " +
                (result.equals("win") ? "wins = wins + 1" :
                 result.equals("loss") ? "losses = losses + 1" :
                 "draws = draws + 1") +
                ", difficulty = ? WHERE id = 1");
            ps.setString(1, difficulty);
            ps.executeUpdate();
            ps.close();

            // Record to difficulty-specific table
            PreparedStatement ps2 = connection.prepareStatement(
                "UPDATE stats_" + difficulty + " SET total_games = total_games + 1, " +
                (result.equals("win") ? "wins = wins + 1" :
                 result.equals("loss") ? "losses = losses + 1" :
                 "draws = draws + 1") +
                " WHERE id = 1");
            ps2.executeUpdate();
            ps2.close();

            connection.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Get statistics for a specific difficulty
     */
    public Statistics getStatsForDifficulty(String difficulty) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                "SELECT total_games, wins, losses, draws FROM stats_" + difficulty + " WHERE id = 1");
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int totalGames = rs.getInt("total_games");
                int wins = rs.getInt("wins");
                int losses = rs.getInt("losses");
                int draws = rs.getInt("draws");
                ps.close();

                double winPercentage = totalGames > 0 ? ((double) wins / totalGames) * 100 : 0.0;

                return new Statistics(totalGames, wins, losses, draws, difficulty, winPercentage);
            }
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new Statistics(0, 0, 0, 0, difficulty, 0.0);
    }

    /**
     * Get all statistics as JSON
     */
    public JsonObject getAllStatistics() {
        JsonObject root = new JsonObject();
        JsonObject overall = new JsonObject();

        Statistics easy = getStatsForDifficulty("easy");
        Statistics medium = getStatsForDifficulty("medium");
        Statistics hard = getStatsForDifficulty("hard");

        overall.addProperty("totalGames", easy.getTotalGames() + medium.getTotalGames() + hard.getTotalGames());
        overall.addProperty("wins", easy.getWins() + medium.getWins() + hard.getWins());
        overall.addProperty("losses", easy.getLosses() + medium.getLosses() + hard.getLosses());
        overall.addProperty("draws", easy.getDraws() + medium.getDraws() + hard.getDraws());

        JsonObject byDifficulty = new JsonObject();
        byDifficulty.add("easy", easy.toJson());
        byDifficulty.add("medium", medium.toJson());
        byDifficulty.add("hard", hard.toJson());

        root.add("overall", overall);
        root.add("byDifficulty", byDifficulty);

        return root;
    }

    /**
     * Reset all statistics
     */
    public void resetAllStatistics() {
        try {
            Statement stmt = connection.createStatement();
            stmt.executeUpdate("UPDATE stats_easy SET total_games = 0, wins = 0, losses = 0, draws = 0 WHERE id = 1");
            stmt.executeUpdate("UPDATE stats_medium SET total_games = 0, wins = 0, losses = 0, draws = 0 WHERE id = 1");
            stmt.executeUpdate("UPDATE stats_hard SET total_games = 0, wins = 0, losses = 0, draws = 0 WHERE id = 1");
            stmt.executeUpdate("UPDATE statistics SET total_games = 0, wins = 0, losses = 0, draws = 0 WHERE id = 1");
            stmt.close();
            connection.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Statistics data class
     */
    public static class Statistics {
        private final int totalGames;
        private final int wins;
        private final int losses;
        private final int draws;
        private final String difficulty;
        private final double winPercentage;

        public Statistics(int totalGames, int wins, int losses, int draws,
                         String difficulty, double winPercentage) {
            this.totalGames = totalGames;
            this.wins = wins;
            this.losses = losses;
            this.draws = draws;
            this.difficulty = difficulty;
            this.winPercentage = winPercentage;
        }

        public int getTotalGames() { return totalGames; }
        public int getWins() { return wins; }
        public int getLosses() { return losses; }
        public int getDraws() { return draws; }
        public String getDifficulty() { return difficulty; }
        public double getWinPercentage() { return winPercentage; }

        public JsonObject toJson() {
            JsonObject obj = new JsonObject();
            obj.addProperty("totalGames", totalGames);
            obj.addProperty("wins", wins);
            obj.addProperty("losses", losses);
            obj.addProperty("draws", draws);
            obj.addProperty("difficulty", difficulty);
            obj.addProperty("winPercentage", String.format("%.1f", winPercentage));
            return obj;
        }
    }
}