package com.example.millionairequizgame.controller;

import com.example.millionairequizgame.HelloApplication;
import com.example.millionairequizgame.model.GameState;
import com.example.millionairequizgame.model.Question;
import com.example.millionairequizgame.service.LifelineService;
import com.example.millionairequizgame.ui.StudioBackdrop;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Primary gameplay controller for the Quiz Screen ({@code game-view.fxml}).
 * <p>
 * Coordinates question presentation, answer confirmation and evaluation, safe-haven
 * prize ladder highlighting, all four single-use lifelines (50:50, Phone a Friend,
 * Ask the Audience, Double Dip), Time Trial countdowns with pre-question intros and
 * +5s lifeline bonuses, Ranked Mode stopwatch tracking, and crossfaded studio audio.
 */

public class GameController {

    private static final int LIFELINE_TIME_BONUS_SECONDS = 5;
    private static final double FIRST_QUESTION_INTRO_SECONDS = 4.0;
    private static final double REGULAR_QUESTION_INTRO_SECONDS = 3.0;
    private static final double FADE_DURATION_SECONDS = 0.4;

    private static final String[] ANSWER_STATE_CLASSES = {
            "answer-correct", "answer-wrong", "answer-eliminated"
    };
    private static final String[] LADDER_STATE_CLASSES = {
            "ladder-tier-current", "ladder-tier-safe", "ladder-tier-passed", "ladder-tier-upcoming"
    };

    @FXML private StackPane rootPane;
    @FXML private Canvas backdropCanvas;

    @FXML private Label questionNumberLabel;
    @FXML private Label targetPrizeLabel;
    @FXML private Label questionLabel;
    @FXML private Label lifelineOutputLabel;
    @FXML private Label timerLabel;

    @FXML private Button btnSkipIntro;
    @FXML private GridPane answerGrid;

    @FXML private Button btnA;
    @FXML private Button btnB;
    @FXML private Button btnC;
    @FXML private Button btnD;

    @FXML private Button btnFiftyFifty;
    @FXML private Button btnPhone;
    @FXML private Button btnAudience;
    @FXML private Button btnDoubleDip;
    @FXML private Button btnPlayAgain;

    @FXML private ToggleButton btnSoundToggle;
    @FXML private Button btnQuit;

    @FXML private VBox prizeLadderBox;

    private Button[] answerButtons;
    private final List<Label> ladderLabels = new ArrayList<>();
    private final LifelineService lifelineService = new LifelineService();

    // Short one-shot stingers (correct, wrong, win)
    private final Map<String, AudioClip> sfxCache = new HashMap<>();
    // Continuous/looping beds (play, lifeline, tick) that support smooth volume fades
    private final Map<String, Media> mediaCache = new HashMap<>();
    private final Map<String, MediaPlayer> activePlayers = new HashMap<>();
    private final Map<String, Timeline> fadeTimelines = new HashMap<>();

    private GameState gameState;
    private PauseTransition playSoundDelay;
    private PauseTransition introTransition;

    // Time Trial state
    private Timeline questionTimer;
    private int timeRemaining;
    private boolean introActive = false;
    private boolean roundEnded = false;
    private Alert activeConfirmationAlert;

    // Ranked Mode stopwatch state
    private Timeline rankedTimer;
    private int rankedElapsedSeconds = 0;

    // Per-question lifeline state
    private boolean[] eliminatedChoices = new boolean[4];
    private boolean doubleDipActive = false;
    private boolean doubleDipFirstMissUsed = false;

    @FXML
    public void initialize() {
        if (rootPane != null && backdropCanvas != null) {
            StudioBackdrop.attach(rootPane, backdropCanvas, StudioBackdrop.Theme.GAME_BLUE_SPOTLIGHT);
        }

        gameState = HelloApplication.getGameState();
        answerButtons = new Button[]{btnA, btnB, btnC, btnD};

        lifelineOutputLabel.setWrapText(true);

        boolean showTimer = gameState.isTimeTrialMode() || gameState.isRankedMode();
        if (timerLabel != null) {
            timerLabel.setVisible(showTimer);
            timerLabel.setManaged(showTimer);
        }

        btnSoundToggle.setSelected(gameState.isSoundEnabled());
        btnSoundToggle.setText(gameState.isSoundEnabled() ? "SFX: ON" : "SFX: OFF");

        preloadSounds();
        buildPrizeLadder();

        if (gameState.isRankedMode()) {
            startRankedTimer();
        }

        loadCurrentQuestion();
    }

    private void buildPrizeLadder() {
        prizeLadderBox.getChildren().clear();
        ladderLabels.clear();

        for (int i = GameState.PRIZE_LADDER.length - 1; i >= 0; i--) {
            String safeTag = gameState.isSafeLevel(i) ? " ★" : "";
            String text = String.format("Q%d: ₱%,d%s", i + 1, GameState.PRIZE_LADDER[i], safeTag);
            Label tierLabel = new Label(text);
            tierLabel.setMaxWidth(Double.MAX_VALUE);
            tierLabel.getStyleClass().add("ladder-tier");
            prizeLadderBox.getChildren().add(tierLabel);
            ladderLabels.add(0, tierLabel);
        }
    }

    private void loadCurrentQuestion() {
        roundEnded = false;
        eliminatedChoices = new boolean[4];
        doubleDipActive = false;
        doubleDipFirstMissUsed = false;

        stopIntroTransition();
        stopPlayDelay();
        fadeOutAllTracks();
        updatePrizeLadderHighlight();

        if (targetPrizeLabel != null) {
            targetPrizeLabel.setText(String.format("PLAYING FOR ₱%,d", gameState.getCurrentPrize()));
        }

        if (gameState.isTimeTrialMode()) {
            showPreQuestionIntro();
        } else {
            revealActiveQuestion();
        }
    }

    // --- Ranked Mode Stopwatch Logic ---

    private void startRankedTimer() {
        stopRankedTimer();
        rankedElapsedSeconds = 0;
        updateRankedTimerLabel();

        rankedTimer = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            rankedElapsedSeconds++;
            updateRankedTimerLabel();
        }));
        rankedTimer.setCycleCount(Timeline.INDEFINITE);
        rankedTimer.play();
    }

    private void stopRankedTimer() {
        if (rankedTimer != null) {
            rankedTimer.stop();
            rankedTimer = null;
        }
    }

    private void updateRankedTimerLabel() {
        if (timerLabel == null) {
            return;
        }
        int mins = rankedElapsedSeconds / 60;
        int secs = rankedElapsedSeconds % 60;
        timerLabel.setText(String.format("Time: %02d:%02d", mins, secs));
        timerLabel.setStyle("-fx-text-fill: #fde047; -fx-font-weight: bold;");
    }

    // --- Time Trial Pre-Question Intro Screen ---

    private void showPreQuestionIntro() {
        introActive = true;
        int idx = gameState.getCurrentIndex();
        int total = gameState.getTotalQuestions();
        int prize = gameState.getCurrentPrize();
        int seconds = gameState.getTimeLimitForCurrentQuestion();

        timeRemaining = seconds;
        updateTimerLabel();

        questionNumberLabel.setText(String.format("Get Ready — Question %d of %d", idx + 1, total));
        questionLabel.setText(buildIntroBannerText(idx, total, prize, seconds));
        lifelineOutputLabel.setText("");

        btnSkipIntro.setVisible(true);
        btnSkipIntro.setManaged(true);

        answerGrid.setVisible(false);
        answerGrid.setManaged(false);
        lifelineOutputLabel.setVisible(false);
        lifelineOutputLabel.setManaged(false);

        btnFiftyFifty.setDisable(true);
        btnPhone.setDisable(true);
        btnAudience.setDisable(true);
        btnDoubleDip.setDisable(true);

        playTrack("play", false, true);

        double introSeconds = (idx == 0) ? FIRST_QUESTION_INTRO_SECONDS : REGULAR_QUESTION_INTRO_SECONDS;
        introTransition = new PauseTransition(Duration.seconds(introSeconds));
        introTransition.setOnFinished(event -> revealActiveQuestion());
        introTransition.play();
    }

    private String buildIntroBannerText(int idx, int total, int prize, int seconds) {
        String tierTag;
        if (idx == total - 1) {
            tierTag = "Million Peso Question";
        } else if (gameState.isSafeLevel(idx)) {
            tierTag = gameState.getCurrentDifficultyLabel() + " — Safe Haven";
        } else {
            tierTag = gameState.getCurrentDifficultyLabel();
        }

        String closing = (idx == total - 1) ? "Good luck!" : "Get ready!";
        return String.format(
                "QUESTION %d OF %d (%s)\nPlaying for ₱%,d\nYou have %d seconds on the clock. %s",
                idx + 1, total, tierTag, prize, seconds, closing
        );
    }

    @FXML
    private void handleSkipIntro() {
        if (!introActive) {
            return;
        }
        stopIntroTransition();
        revealActiveQuestion();
    }

    private void stopIntroTransition() {
        introActive = false;
        if (introTransition != null) {
            introTransition.stop();
            introTransition = null;
        }
    }

    private void revealActiveQuestion() {
        introActive = false;

        btnSkipIntro.setVisible(false);
        btnSkipIntro.setManaged(false);

        answerGrid.setVisible(true);
        answerGrid.setManaged(true);
        lifelineOutputLabel.setVisible(true);
        lifelineOutputLabel.setManaged(true);

        Question q = gameState.getCurrentQuestion();
        int idx = gameState.getCurrentIndex();

        questionNumberLabel.setText(String.format("Question %d of %d (%s)",
                idx + 1, gameState.getTotalQuestions(), gameState.getCurrentDifficultyLabel()));
        if (targetPrizeLabel != null) {
            targetPrizeLabel.setText(String.format("PLAYING FOR ₱%,d", gameState.getCurrentPrize()));
        }
        questionLabel.setText(q.getPrompt());
        lifelineOutputLabel.setText("");

        char[] letters = {'A', 'B', 'C', 'D'};
        for (int i = 0; i < 4; i++) {
            answerButtons[i].setText(letters[i] + ": " + q.getChoice(i));
            answerButtons[i].setDisable(false);
            answerButtons[i].setStyle("");
            answerButtons[i].getStyleClass().removeAll(ANSWER_STATE_CLASSES);
        }

        btnFiftyFifty.setDisable(gameState.isFiftyFiftyUsed());
        btnPhone.setDisable(gameState.isPhoneUsed());
        btnAudience.setDisable(gameState.isAudienceUsed());
        btnDoubleDip.setDisable(gameState.isDoubleDipUsed());

        stopPlayDelay();
        fadeOutTrack("lifeline");

        if (gameState.isTimeTrialMode()) {
            fadeOutTrack("play");
            startQuestionTimer();
        } else {
            fadeOutTrack("play");
            playSoundDelay = new PauseTransition(Duration.seconds(1.0));
            playSoundDelay.setOnFinished(e -> playTrack("play", false, true));
            playSoundDelay.play();
        }
    }

    // --- Time Trial Countdown Logic ---

    private void startQuestionTimer() {
        stopQuestionTimer();
        if (!gameState.isTimeTrialMode()) {
            return;
        }

        timeRemaining = gameState.getTimeLimitForCurrentQuestion();
        updateTimerLabel();
        playTrack("tick", true, false);

        questionTimer = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            timeRemaining--;
            updateTimerLabel();

            if (timeRemaining <= 0) {
                stopQuestionTimer();
                handleTimeOut();
            }
        }));
        questionTimer.setCycleCount(Timeline.INDEFINITE);
        questionTimer.play();
    }

    private void stopQuestionTimer() {
        if (questionTimer != null) {
            questionTimer.stop();
            questionTimer = null;
        }
        fadeOutTrack("tick");
    }

    private void addLifelineTimeBonus() {
        if (!gameState.isTimeTrialMode() || roundEnded || introActive) {
            return;
        }
        timeRemaining += LIFELINE_TIME_BONUS_SECONDS;
        updateTimerLabel();
    }

    private String formatBonusTag() {
        return gameState.isTimeTrialMode() ? " (+" + LIFELINE_TIME_BONUS_SECONDS + "s!)" : "";
    }

    private void updateTimerLabel() {
        if (timerLabel == null) {
            return;
        }
        timerLabel.setText(String.format("Time: %02ds", Math.max(0, timeRemaining)));
        if (timeRemaining <= 10) {
            timerLabel.setStyle("-fx-text-fill: #ef4444; -fx-font-weight: bold;");
        } else {
            timerLabel.setStyle("-fx-text-fill: #fde047; -fx-font-weight: bold;");
        }
    }

    /**
     * Handles Time Trial clock expiration by closing any open confirmation dialog,
     * revealing the correct answer, and ending the run with the player's safe-haven prize.
     */
    private void handleTimeOut() {
        if (roundEnded) {
            return;
        }
        roundEnded = true;
        doubleDipActive = false;

        if (activeConfirmationAlert != null && activeConfirmationAlert.isShowing()) {
            activeConfirmationAlert.setResult(ButtonType.NO);
            activeConfirmationAlert.close();
        }

        stopPlayDelay();
        fadeOutAllTracks();
        disableAllQuestionControls();

        int correctIndex = gameState.getCurrentQuestion().getCorrectIndex();
        answerButtons[correctIndex].getStyleClass().add("answer-correct");
        lifelineOutputLabel.setText("Time's up! You ran out of time.");
        playSfx("wrong");

        PauseTransition pause = new PauseTransition(Duration.seconds(3.5));
        pause.setOnFinished(event -> {
            try {
                HelloApplication.setEndResult(false, gameState.getSafePrize(), true, -1);
                HelloApplication.setRoot("end-view");
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        pause.play();
    }

    private void disableAllQuestionControls() {
        for (Button btn : answerButtons) {
            btn.setDisable(true);
        }
        btnFiftyFifty.setDisable(true);
        btnPhone.setDisable(true);
        btnAudience.setDisable(true);
        btnDoubleDip.setDisable(true);
    }

    private void updatePrizeLadderHighlight() {
        int current = gameState.getCurrentIndex();
        for (int i = 0; i < ladderLabels.size(); i++) {
            Label label = ladderLabels.get(i);
            label.setStyle("");
            label.getStyleClass().removeAll(LADDER_STATE_CLASSES);

            if (i == current) {
                label.getStyleClass().add("ladder-tier-current");
            } else if (i < current) {
                label.getStyleClass().add("ladder-tier-passed");
            } else if (gameState.isSafeLevel(i)) {
                label.getStyleClass().add("ladder-tier-safe");
            } else {
                label.getStyleClass().add("ladder-tier-upcoming");
            }
        }
    }

    @FXML private void handleAnswerA() { handleAnswerSelection(0); }
    @FXML private void handleAnswerB() { handleAnswerSelection(1); }
    @FXML private void handleAnswerC() { handleAnswerSelection(2); }
    @FXML private void handleAnswerD() { handleAnswerSelection(3); }

    private void handleAnswerSelection(int selectedIndex) {
        if (introActive || roundEnded || eliminatedChoices[selectedIndex]) {
            return;
        }

        String chosenText = answerButtons[selectedIndex].getText();
        String message = (doubleDipActive && !doubleDipFirstMissUsed)
                ? "Lock in \"" + chosenText + "\" as your FIRST Double Dip attempt?"
                : "Lock in \"" + chosenText + "\" as your final answer?";

        boolean confirmed = showConfirmation("Final Answer", message);
        if (!confirmed || roundEnded) {
            return;
        }

        evaluateAnswer(selectedIndex);
    }

    /**
     * Evaluates the player's locked-in choice, handling Double Dip second-chance state,
     * highlighting correct/wrong buttons, playing outcome stingers, and advancing to
     * either the next question or {@code end-view.fxml} after a short reveal pause.
     */
    private void evaluateAnswer(int selectedIndex) {
        if (roundEnded) {
            return;
        }

        Question q = gameState.getCurrentQuestion();
        int correctIndex = q.getCorrectIndex();
        boolean isCorrect = q.isCorrect(selectedIndex);

        if (!isCorrect && doubleDipActive && !doubleDipFirstMissUsed) {
            doubleDipFirstMissUsed = true;
            eliminatedChoices[selectedIndex] = true;

            answerButtons[selectedIndex].setDisable(true);
            answerButtons[selectedIndex].getStyleClass().add("answer-wrong");

            playSfx("wrong");
            char wrongLetter = lifelineService.getChoiceLetter(selectedIndex);
            lifelineOutputLabel.setText("Wrong! First guess (" + wrongLetter + ") eliminated. Pick your second answer!");
            return;
        }

        roundEnded = true;
        doubleDipActive = false;
        stopQuestionTimer();
        stopPlayDelay();
        fadeOutAllTracks();

        if (!isCorrect || !gameState.hasNextQuestion()) {
            stopRankedTimer();
        }

        disableAllQuestionControls();

        answerButtons[correctIndex].getStyleClass().add("answer-correct");
        if (!isCorrect) {
            answerButtons[selectedIndex].getStyleClass().add("answer-wrong");
            playSfx("wrong");
        } else if (!gameState.hasNextQuestion()) {
            playSfx("win");
        } else {
            playSfx("correct");
        }

        PauseTransition pause = new PauseTransition(Duration.seconds(3.5));
        pause.setOnFinished(event -> {
            try {
                if (isCorrect) {
                    if (gameState.hasNextQuestion()) {
                        gameState.advanceQuestion();
                        loadCurrentQuestion();
                    } else if (gameState.isRankedMode()) {
                        int finalClearSeconds = rankedElapsedSeconds;
                        gameState.addLeaderboardEntry(finalClearSeconds);
                        HelloApplication.setEndResult(true, gameState.getCurrentPrize(), false, finalClearSeconds);
                        HelloApplication.setRoot("end-view");
                    } else {
                        HelloApplication.setEndResult(true, gameState.getCurrentPrize(), false, -1);
                        HelloApplication.setRoot("end-view");
                    }
                } else {
                    HelloApplication.setEndResult(false, gameState.getSafePrize(), false, -1);
                    HelloApplication.setRoot("end-view");
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        pause.play();
    }

    // --- Lifelines ---

    private void startLifelineAudio() {
        stopPlayDelay();
        fadeOutTrack("play");
        fadeOutTrack("tick");
        playTrack("lifeline", false, true);
    }


    @FXML
    /** Eliminates two wrong choices via {@link LifelineService}, disables the button, and grants +5s in Time Trial. */
    private void handleFiftyFifty() {
        if (introActive || roundEnded || gameState.isFiftyFiftyUsed()) return;

        gameState.markFiftyFiftyUsed();
        btnFiftyFifty.setDisable(true);
        startLifelineAudio();
        addLifelineTimeBonus();

        Question q = gameState.getCurrentQuestion();
        List<Integer> eliminated = lifelineService.getFiftyFiftyEliminations(q, eliminatedChoices);

        StringBuilder removedLetters = new StringBuilder();
        for (int i = 0; i < eliminated.size(); i++) {
            int idx = eliminated.get(i);
            eliminatedChoices[idx] = true;
            answerButtons[idx].setDisable(true);
            answerButtons[idx].getStyleClass().add("answer-eliminated");

            removedLetters.append(lifelineService.getChoiceLetter(idx));
            if (i < eliminated.size() - 1) {
                removedLetters.append(" and ");
            }
        }

        lifelineOutputLabel.setText("50:50 used! Removed options " + removedLetters + "." + formatBonusTag());
    }

    @FXML
    /** Simulates a call conversation, with suggested correct answer with confidence level (This is not always correct) via {@link LifelineService}, disables the button, and grants +5s in Time Trial. */
    private void handlePhone() {
        if (introActive || roundEnded || gameState.isPhoneUsed()) return;

        gameState.markPhoneUsed();
        btnPhone.setDisable(true);
        startLifelineAudio();
        addLifelineTimeBonus();

        Question q = gameState.getCurrentQuestion();
        String hint = lifelineService.getPhoneAFriendHint(q, gameState.getCurrentIndex(), eliminatedChoices);
        lifelineOutputLabel.setText(hint + formatBonusTag());
    }

    @FXML
    /** Shows the audience answer suggestion percentages via {@link LifelineService}, disables the button, and grants +5s in Time Trial. */
    private void handleAudience() {
        if (introActive || roundEnded || gameState.isAudienceUsed()) return;

        gameState.markAudienceUsed();
        btnAudience.setDisable(true);
        startLifelineAudio();
        addLifelineTimeBonus();

        Question q = gameState.getCurrentQuestion();
        int[] percentages = lifelineService.getAudiencePercentages(q, gameState.getCurrentIndex(), eliminatedChoices);
        lifelineOutputLabel.setText(lifelineService.formatAudiencePoll(percentages) + formatBonusTag());
    }

    @FXML
    /**
     * Activates Double Dip for the current question, granting two answer attempts
     * before ending the round, disabling the button, and adding +5s in Time Trial.
     */
    private void handleDoubleDip() {
        if (introActive || roundEnded || gameState.isDoubleDipUsed()) return;

        gameState.markDoubleDipUsed();
        btnDoubleDip.setDisable(true);
        doubleDipActive = true;
        doubleDipFirstMissUsed = false;
        startLifelineAudio();
        addLifelineTimeBonus();

        lifelineOutputLabel.setText("Double Dip active! You get 2 attempts on this question." + formatBonusTag());
    }

    // --- Smooth Audio Engine (AudioClip for stingers + MediaPlayer fades for tracks) ---

    private void preloadSounds() {
        String[] sfxKeys = {"correct", "wrong", "win"};
        for (String key : sfxKeys) {
            URL resource = getClass().getResource("/com/example/millionairequizgame/" + key + ".mp3");
            if (resource != null) {
                sfxCache.put(key, new AudioClip(resource.toExternalForm()));
            }
        }

        String[] trackKeys = {"play", "lifeline", "tick"};
        for (String key : trackKeys) {
            URL resource = getClass().getResource("/com/example/millionairequizgame/" + key + ".mp3");
            if (resource != null) {
                mediaCache.put(key, new Media(resource.toExternalForm()));
            }
        }
    }

    private void playSfx(String key) {
        AudioClip clip = sfxCache.get(key);
        if (gameState.isSoundEnabled() && clip != null) {
            clip.play();
        }
    }

    private void playTrack(String key, boolean loop, boolean fadeIn) {
        if (!gameState.isSoundEnabled()) {
            return;
        }
        Media media = mediaCache.get(key);
        if (media == null) {
            return;
        }

        cancelFade(key);
        disposePlayer(key);

        MediaPlayer player = new MediaPlayer(media);
        player.setCycleCount(loop ? MediaPlayer.INDEFINITE : 1);
        activePlayers.put(key, player);

        if (fadeIn) {
            player.setVolume(0.0);
            player.play();
            Timeline fade = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(player.volumeProperty(), 0.0)),
                    new KeyFrame(Duration.seconds(FADE_DURATION_SECONDS), new KeyValue(player.volumeProperty(), 1.0))
            );
            fadeTimelines.put(key, fade);
            fade.play();
        } else {
            player.setVolume(1.0);
            player.play();
        }
    }

    private void fadeOutTrack(String key) {
        MediaPlayer player = activePlayers.get(key);
        if (player == null) {
            return;
        }

        cancelFade(key);
        double startVolume = player.getVolume();
        if (startVolume <= 0.01) {
            disposePlayer(key);
            return;
        }

        Timeline fade = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(player.volumeProperty(), startVolume)),
                new KeyFrame(Duration.seconds(FADE_DURATION_SECONDS), new KeyValue(player.volumeProperty(), 0.0))
        );
        fade.setOnFinished(e -> disposePlayer(key));
        fadeTimelines.put(key, fade);
        fade.play();
    }

    private void fadeOutAllTracks() {
        for (String key : new ArrayList<>(activePlayers.keySet())) {
            fadeOutTrack(key);
        }
    }

    private void stopAllSoundsImmediately() {
        stopPlayDelay();
        for (AudioClip clip : sfxCache.values()) {
            clip.stop();
        }
        for (String key : new ArrayList<>(activePlayers.keySet())) {
            cancelFade(key);
            disposePlayer(key);
        }
    }

    private void cancelFade(String key) {
        Timeline existing = fadeTimelines.remove(key);
        if (existing != null) {
            existing.stop();
        }
    }

    private void disposePlayer(String key) {
        MediaPlayer player = activePlayers.remove(key);
        if (player != null) {
            player.stop();
            player.dispose();
        }
    }

    private void stopPlayDelay() {
        if (playSoundDelay != null) {
            playSoundDelay.stop();
        }
    }

    // --- Sound, Play Again, & Quit Controls ---

    @FXML
    private void handleToggleSound() {
        boolean enabled = btnSoundToggle.isSelected();
        gameState.setSoundEnabled(enabled);
        btnSoundToggle.setText(enabled ? "SFX: ON" : "SFX: OFF");

        if (!enabled) {
            stopAllSoundsImmediately();
        } else if (introActive) {
            playTrack("play", false, true);
        } else if (gameState.isTimeTrialMode() && !roundEnded) {
            playTrack("tick", true, true);
        } else if (!roundEnded) {
            playTrack("play", false, true);
        }
    }

    @FXML
    private void handlePlayAgain() throws IOException {
        boolean confirmed = showConfirmation(
                "Restart Game",
                "Are you sure you want to restart? You will lose your current progress and start a new game."
        );
        if (confirmed && !roundEnded) {
            stopIntroTransition();
            stopQuestionTimer();
            stopRankedTimer();
            stopAllSoundsImmediately();
            gameState.reset();
            HelloApplication.setRoot("game-view");
        }
    }

    @FXML
    private void handleQuit() throws IOException {
        boolean confirmed = showConfirmation(
                "Quit Game",
                "Are you sure you want to quit? You will lose your current progress and return to the home screen."
        );
        if (confirmed && !roundEnded) {
            stopIntroTransition();
            stopQuestionTimer();
            stopRankedTimer();
            stopAllSoundsImmediately();
            gameState.reset();
            HelloApplication.setRoot("start-view");
        }
    }

    private boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);

        if (rootPane != null && rootPane.getScene() != null) {
            alert.initOwner(rootPane.getScene().getWindow());
            alert.getDialogPane().getStylesheets().addAll(rootPane.getScene().getStylesheets());
            alert.getDialogPane().getStyleClass().add("studio-dialog");
        }

        activeConfirmationAlert = alert;
        Optional<ButtonType> result = alert.showAndWait();
        activeConfirmationAlert = null;

        return result.isPresent() && result.get() == ButtonType.YES;
    }
}