package com.example.millionairequizgame.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * In-memory state container for an active quiz session and Ranked Mode leaderboard.
 * <p>
 * Tracks the 15-question randomized ladder, current question index, safe-haven
 * milestone payouts, single-use lifeline flags, sound preferences, and sorted
 * Ranked Mode completion records without external file or database storage.
 */
public class GameState {

    /** Supported gameplay modes selectable from the home screen. */
    public enum GameMode {
        CLASSIC,
        TIME_TRIAL,
        RANKED
    }

    /**
     * Represents a completed 15-question Ranked Mode run sorted by fastest clear time.
     */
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

    /** 15-tier Philippine Peso prize ladder with guaranteed safe levels at Q5 (₱1,000) and Q10 (₱32,000). */
    public static final int[] PRIZE_LADDER = {
            100, 200, 300, 500, 1_000,                    // Q1 - Q5 (Safe Level 1 at index 4 -> ₱1,000)
            2_000, 4_000, 8_000, 16_000, 32_000,          // Q6 - Q10 (Safe Level 2 at index 9 -> ₱32,000)
            64_000, 125_000, 250_000, 500_000, 1_000_000  // Q11 - Q15 (₱1,000,000)
    };

    private List<Question> questions;
    private int currentIndex;
    private GameMode gameMode = GameMode.CLASSIC;

    // Single-use lifeline flags (reset at the start of each run)
    private boolean fiftyFiftyUsed;
    private boolean phoneUsed;
    private boolean audienceUsed;
    private boolean doubleDipUsed;

    // Sound preference (persists across Play Again restarts)
    private boolean soundEnabled = true;

    // In-memory Ranked Mode leaderboard (sorted fastest -> slowest)
    private final List<LeaderboardEntry> leaderboard = new ArrayList<>();
    private int rankedRunCount = 0;

    public GameState() {
        reset();
    }

    /**
     * Draws a fresh randomized 15-question set and resets progression and lifeline flags.
     */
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

    /**
     * Returns the per-question countdown limit in seconds for Time Trial mode
     * based on the current difficulty tier (30s Easy, 45s Intermediate, 60s Hard).
     */
    public int getTimeLimitForCurrentQuestion() {
        if (currentIndex < 5) return 30;   // Easy: 30s
        if (currentIndex < 10) return 45;  // Intermediate: 45s
        return 60;                         // Hard: 60s
    }

    /**
     * Records a completed Ranked Mode run and re-sorts the leaderboard from fastest to slowest.
     *
     * @param elapsedSeconds total clear duration in seconds
     */
    public void addLeaderboardEntry(int elapsedSeconds) {
        rankedRunCount++;
        leaderboard.add(new LeaderboardEntry("Player " + rankedRunCount, elapsedSeconds));
        Collections.sort(leaderboard);
    }

    /** Returns an unmodifiable view of Ranked Mode clear entries ordered by rank. */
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

    /**
     * Calculates the guaranteed fallback prize if the player loses or runs out of time
     * on the current question (₱0 before Q6, ₱1,000 from Q6–Q10, ₱32,000 from Q11–Q15).
     */
    public int getSafePrize() {
        if (currentIndex >= 10) {
            return PRIZE_LADDER[9]; // ₱32,000
        } else if (currentIndex >= 5) {
            return PRIZE_LADDER[4]; // ₱1,000
        }
        return 0;
    }

    /** Returns {@code true} if the zero-based tier index represents a safe milestone (Q5, Q10, or Q15). */
    public boolean isSafeLevel(int index) {
        return index == 4 || index == 9 || index == 14;
    }

    /** Returns the difficulty tier label ("Easy", "Intermediate", or "Hard") for the active question. */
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