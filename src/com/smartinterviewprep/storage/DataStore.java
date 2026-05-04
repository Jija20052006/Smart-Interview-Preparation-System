package com.smartinterviewprep.storage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Plain-text persistence for registered users and quiz attempts.
 * <p>
 * Files are created in the JVM working directory ({@code user.dir}): {@code UserData.txt} and
 * {@code QuizScores.txt}. Run the app from the project root so data stays with the project.
 */
public final class DataStore {

    private static final String USER_FILE = "UserData.txt";
    /**
     * One line per quiz attempt. Current format (4 columns, comma-separated):
     * username,yyyy-MM-dd HH:mm,score,totalQuestions
     * Legacy format (3 columns, no username — excluded from per-user reports):
     * yyyy-MM-dd HH:mm,score,totalQuestions
     */
    private static final String SCORE_FILE = "QuizScores.txt";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private DataStore() {
    }

    public static boolean registerUser(String name, String username, String password) throws IOException {
        List<UserRecord> users = readUsers();
        for (UserRecord user : users) {
            if (user.username.equalsIgnoreCase(username.trim())) {
                return false;
            }
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USER_FILE, true))) {
            writer.write(sanitizeCsv(name) + "," + sanitizeCsv(username) + "," + sanitizeCsv(password));
            writer.newLine();
        }
        return true;
    }

    public static boolean authenticate(String username, String password) throws IOException {
        String normalizedUsername = username == null ? "" : username.trim();
        String normalizedPassword = password == null ? "" : password;
        File file = new File(USER_FILE);
        if (!file.exists()) {
            return false;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                UserRecord user = parseUserRecord(line);
                if (user == null) {
                    continue;
                }
                if (user.username.equalsIgnoreCase(normalizedUsername) && user.password.equals(normalizedPassword)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void saveQuizAttempt(String username, int score, int totalQuestions) throws IOException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required to save a quiz attempt.");
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SCORE_FILE, true))) {
            writer.write(sanitizeCsv(username) + "," + DATE_FORMAT.format(LocalDateTime.now()) + "," + score + "," + totalQuestions);
            writer.newLine();
        }
    }

    public static List<ScoreRecord> readScoreHistory() {
        return readScoreHistory(null);
    }

    /**
     * Returns score history for the given username only (case-insensitive match).
     * Pass {@code null} to read every stored row (legacy/admin use).
     */
    public static List<ScoreRecord> readScoreHistory(String username) {
        File file = new File(SCORE_FILE);
        if (!file.exists()) {
            return Collections.emptyList();
        }
        List<ScoreRecord> scores = new ArrayList<>();
        boolean filterByUser = username != null && !username.trim().isEmpty();
        String normalizedUser = filterByUser ? username.trim() : null;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                ScoreRecord record = parseScoreRecord(parts);
                if (record == null) {
                    continue;
                }
                if (filterByUser) {
                    String recordUser = record.getUsername();
                    if (recordUser == null || recordUser.trim().isEmpty()) {
                        continue;
                    }
                    if (!recordUser.equalsIgnoreCase(normalizedUser)) {
                        continue;
                    }
                }
                scores.add(record);
            }
        } catch (IOException ignored) {
            return Collections.emptyList();
        }
        return scores;
    }

    public static ScoreSummary getScoreSummary() {
        return getScoreSummary(null);
    }

    /**
     * Aggregates attempts for one user, or all users if {@code username} is null/blank.
     */
    public static ScoreSummary getScoreSummary(String username) {
        if (username != null && username.trim().isEmpty()) {
            return new ScoreSummary(0, 0.0, 0.0);
        }
        List<ScoreRecord> scores = readScoreHistory(username);
        if (scores.isEmpty()) {
            return new ScoreSummary(0, 0.0, 0.0);
        }
        int attempts = scores.size();
        double totalPercentage = 0.0;
        double best = 0.0;
        for (ScoreRecord score : scores) {
            double percentage = score.totalQuestions == 0 ? 0.0 : (score.score * 100.0) / score.totalQuestions;
            totalPercentage += percentage;
            best = Math.max(best, percentage);
        }
        return new ScoreSummary(attempts, totalPercentage / attempts, best);
    }

    private static ScoreRecord parseScoreRecord(String[] parts) {
        if (parts == null || parts.length < 3) {
            return null;
        }
        try {
            if (parts.length >= 4) {
                String user = parts[0].trim();
                String dateTime = parts[1].trim();
                int score = Integer.parseInt(parts[2].trim());
                int total = Integer.parseInt(parts[3].trim());
                return new ScoreRecord(user, dateTime, score, total);
            }
            String dateTime = parts[0].trim();
            int score = Integer.parseInt(parts[1].trim());
            int total = Integer.parseInt(parts[2].trim());
            return new ScoreRecord("", dateTime, score, total);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static List<UserRecord> readUsers() throws IOException {
        File file = new File(USER_FILE);
        if (!file.exists()) {
            return Collections.emptyList();
        }
        List<UserRecord> users = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                UserRecord user = parseUserRecord(line);
                if (user != null) {
                    users.add(user);
                }
            }
        }
        return users;
    }

    private static UserRecord parseUserRecord(String line) {
        String row = line == null ? "" : line.trim();
        if (row.isEmpty() || row.startsWith("#")) {
            return null;
        }

        String[] parts = row.split(",");
        if (parts.length >= 3) {
            return new UserRecord(parts[0].trim(), parts[1].trim(), parts[2].trim());
        }
        if (parts.length == 2) {
            String first = parts[0].trim();
            String second = parts[1].trim();
            if ("username".equalsIgnoreCase(first) && "password".equalsIgnoreCase(second)) {
                return null;
            }
            return new UserRecord("Unknown", first, second);
        }
        return null;
    }

    private static String sanitizeCsv(String text) {
        return text == null ? "" : text.replace(",", " ").trim();
    }

    private static class UserRecord {
        private final String name;
        private final String username;
        private final String password;

        private UserRecord(String name, String username, String password) {
            this.name = name;
            this.username = username;
            this.password = password;
        }
    }

    public static class ScoreRecord {
        private final String username;
        private final String dateTime;
        private final int score;
        private final int totalQuestions;

        public ScoreRecord(String username, String dateTime, int score, int totalQuestions) {
            this.username = username;
            this.dateTime = dateTime;
            this.score = score;
            this.totalQuestions = totalQuestions;
        }

        public String getUsername() {
            return username;
        }

        public String getDateTime() {
            return dateTime;
        }

        public int getScore() {
            return score;
        }

        public int getTotalQuestions() {
            return totalQuestions;
        }
    }

    public static class ScoreSummary {
        private final int attempts;
        private final double averagePercentage;
        private final double bestPercentage;

        public ScoreSummary(int attempts, double averagePercentage, double bestPercentage) {
            this.attempts = attempts;
            this.averagePercentage = averagePercentage;
            this.bestPercentage = bestPercentage;
        }

        public int getAttempts() {
            return attempts;
        }

        public double getAveragePercentage() {
            return averagePercentage;
        }

        public double getBestPercentage() {
            return bestPercentage;
        }
    }
}
