package com.example.millionairequizgame.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameState {

    public enum GameMode {
        CLASSIC,
        TIME_TRIAL,
        RANKED
    }

    public static class LeaderboardEntry implements Comparable<LeaderboardEntry> {
        private final String runLabel;
        private final int elapsedSeconds;

        public LeaderboardEntry(String runLabel, int elapsedSeconds) {
            this.runLabel = runLabel;
            this.elapsedSeconds = elapsedSeconds;
        }

        public String getRunLabel() {
            return runLabel;
        }

        public int getElapsedSeconds() {
            return elapsedSeconds;
        }

        @Override
        public int compareTo(LeaderboardEntry other) {
            return Integer.compare(this.elapsedSeconds, other.elapsedSeconds);
        }
    }

    public static final int[] PRIZE_LADDER = {
            100, 200, 300, 500, 1_000,                    // Q1 - Q5 (Safe Level 1 at index 4 -> ₱1,000)
            2_000, 4_000, 8_000, 16_000, 32_000,          // Q6 - Q10 (Safe Level 2 at index 9 -> ₱32,000)
            64_000, 125_000, 250_000, 500_000, 1_000_000  // Q11 - Q15 (₱1,000,000)
    };

    private List<Question> questions;
    private int currentIndex;
    private GameMode gameMode = GameMode.CLASSIC;

    // 4 Lifelines
    private boolean fiftyFiftyUsed;
    private boolean phoneUsed;
    private boolean audienceUsed;
    private boolean doubleDipUsed;

    // Sound preference (persists across Play Again)
    private boolean soundEnabled = true;

    // In-memory Ranked Mode leaderboard (sorted fastest -> slowest)
    private final List<LeaderboardEntry> leaderboard = new ArrayList<>();
    private int rankedRunCount = 0;

    public GameState() {
        reset();
    }

    public void reset() {
        this.questions = QuestionBank.getRandomizedGameQuestions();
        this.currentIndex = 0;
        this.fiftyFiftyUsed = false;
        this.phoneUsed = false;
        this.audienceUsed = false;
        this.doubleDipUsed = false;
    }

    public GameMode getGameMode() {
        return gameMode;
    }

    public void setGameMode(GameMode gameMode) {
        this.gameMode = gameMode;
    }

    public boolean isTimeTrialMode() {
        return gameMode == GameMode.TIME_TRIAL;
    }

    public boolean isRankedMode() {
        return gameMode == GameMode.RANKED;
    }

    public int getTimeLimitForCurrentQuestion() {
        if (currentIndex < 5) return 30;   // Easy: 30s
        if (currentIndex < 10) return 45;  // Intermediate: 45s
        return 60;                         // Hard: 60s
    }

    // Ranked Leaderboard operations
    public void addLeaderboardEntry(int elapsedSeconds) {
        rankedRunCount++;
        leaderboard.add(new LeaderboardEntry("Player " + rankedRunCount, elapsedSeconds));
        Collections.sort(leaderboard); // #1 = fastest (fewest seconds), last = slowest
    }

    public List<LeaderboardEntry> getLeaderboard() {
        return Collections.unmodifiableList(leaderboard);
    }

    public Question getCurrentQuestion() {
        return questions.get(currentIndex);
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    public int getTotalQuestions() {
        return questions.size();
    }

    public boolean hasNextQuestion() {
        return currentIndex < questions.size() - 1;
    }

    public void advanceQuestion() {
        if (hasNextQuestion()) {
            currentIndex++;
        }
    }

    public int getCurrentPrize() {
        return PRIZE_LADDER[currentIndex];
    }

    public int getSafePrize() {
        if (currentIndex >= 10) {
            return PRIZE_LADDER[9]; // ₱32,000
        } else if (currentIndex >= 5) {
            return PRIZE_LADDER[4]; // ₱1,000
        }
        return 0;
    }

    public boolean isSafeLevel(int index) {
        return index == 4 || index == 9 || index == 14;
    }

    public String getCurrentDifficultyLabel() {
        if (currentIndex < 5) return "Easy";
        if (currentIndex < 10) return "Intermediate";
        return "Hard";
    }

    // Lifeline usage flags
    public boolean isFiftyFiftyUsed() { return fiftyFiftyUsed; }
    public void markFiftyFiftyUsed() { this.fiftyFiftyUsed = true; }

    public boolean isPhoneUsed() { return phoneUsed; }
    public void markPhoneUsed() { this.phoneUsed = true; }

    public boolean isAudienceUsed() { return audienceUsed; }
    public void markAudienceUsed() { this.audienceUsed = true; }

    public boolean isDoubleDipUsed() { return doubleDipUsed; }
    public void markDoubleDipUsed() { this.doubleDipUsed = true; }

    // Sound toggle
    public boolean isSoundEnabled() { return soundEnabled; }
    public void setSoundEnabled(boolean soundEnabled) { this.soundEnabled = soundEnabled; }
}