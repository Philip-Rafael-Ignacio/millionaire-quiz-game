package com.example.millionairequizgame.controller;

import com.example.millionairequizgame.HelloApplication;
import com.example.millionairequizgame.model.GameState;
import com.example.millionairequizgame.model.Question;
import com.example.millionairequizgame.service.LifelineService;
import com.example.millionairequizgame.ui.StudioBackdrop;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;
import javafx.util.Duration;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class GameController {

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
    private final Map<String, AudioClip> soundCache = new HashMap<>();

    private GameState gameState;
    private PauseTransition playSoundDelay;

    // Per-question lifeline state
    private boolean[] eliminatedChoices = new boolean[4];
    private boolean doubleDipActive = false;
    private boolean doubleDipFirstMissUsed = false;

    @FXML
    public void initialize() {
        StudioBackdrop.attach(rootPane, backdropCanvas, StudioBackdrop.Theme.GAME_BLUE_SPOTLIGHT);

        gameState = HelloApplication.getGameState();
        answerButtons = new Button[]{btnA, btnB, btnC, btnD};

        lifelineOutputLabel.setWrapText(true);

        btnSoundToggle.setSelected(gameState.isSoundEnabled());
        btnSoundToggle.setText(gameState.isSoundEnabled() ? "SFX: ON" : "SFX: OFF");

        preloadSounds();
        buildPrizeLadder();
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
        Question q = gameState.getCurrentQuestion();
        int idx = gameState.getCurrentIndex();

        eliminatedChoices = new boolean[4];
        doubleDipActive = false;
        doubleDipFirstMissUsed = false;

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

        updatePrizeLadderHighlight();

        // Delay before starting play.mp3 so there is breathing room after correct.mp3
        stopPlayDelay();
        stopSound("play");
        stopSound("lifeline");

        playSoundDelay = new PauseTransition(Duration.seconds(1.0));
        playSoundDelay.setOnFinished(e -> playSound("play"));
        playSoundDelay.play();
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
        if (eliminatedChoices[selectedIndex]) {
            return;
        }

        String chosenText = answerButtons[selectedIndex].getText();
        String message = (doubleDipActive && !doubleDipFirstMissUsed)
                ? "Lock in \"" + chosenText + "\" as your FIRST Double Dip attempt?"
                : "Lock in \"" + chosenText + "\" as your final answer?";

        boolean confirmed = showConfirmation("Final Answer", message);
        if (!confirmed) {
            return;
        }

        evaluateAnswer(selectedIndex);
    }

    private void evaluateAnswer(int selectedIndex) {
        Question q = gameState.getCurrentQuestion();
        int correctIndex = q.getCorrectIndex();
        boolean isCorrect = q.isCorrect(selectedIndex);

        // Double Dip: keeps lifeline.mp3 active
        if (!isCorrect && doubleDipActive && !doubleDipFirstMissUsed) {
            doubleDipFirstMissUsed = true;
            eliminatedChoices[selectedIndex] = true;

            answerButtons[selectedIndex].setDisable(true);
            answerButtons[selectedIndex].getStyleClass().add("answer-wrong");

            playSound("wrong");
            char wrongLetter = lifelineService.getChoiceLetter(selectedIndex);
            lifelineOutputLabel.setText("Wrong! First guess (" + wrongLetter + ") eliminated. Pick your second answer!");
            return;
        }

        // Question is now finished -> stop play.mp3 and lifeline.mp3 immediately
        doubleDipActive = false;
        stopPlayDelay();
        stopSound("play");
        stopSound("lifeline");

        for (Button btn : answerButtons) {
            btn.setDisable(true);
        }
        btnFiftyFifty.setDisable(true);
        btnPhone.setDisable(true);
        btnAudience.setDisable(true);
        btnDoubleDip.setDisable(true);

        answerButtons[correctIndex].getStyleClass().add("answer-correct");
        if (!isCorrect) {
            answerButtons[selectedIndex].getStyleClass().add("answer-wrong");
            playSound("wrong");
        } else if (!gameState.hasNextQuestion()) {
            playSound("win");
        } else {
            playSound("correct");
        }

        // Let correct.mp3 / wrong.mp3 play out before loading the next question or End screen
        PauseTransition pause = new PauseTransition(Duration.seconds(3.5));
        pause.setOnFinished(event -> {
            try {
                if (isCorrect) {
                    if (gameState.hasNextQuestion()) {
                        gameState.advanceQuestion();
                        loadCurrentQuestion();
                    } else {
                        HelloApplication.setEndResult(true, gameState.getCurrentPrize());
                        HelloApplication.setRoot("end-view");
                    }
                } else {
                    HelloApplication.setEndResult(false, gameState.getSafePrize());
                    HelloApplication.setRoot("end-view");
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        pause.play();
    }

    // Lifelines

    private void startLifelineAudio() {
        stopPlayDelay();
        stopSound("play");
        stopSound("lifeline");
        playSound("lifeline");
    }

    @FXML
    private void handleFiftyFifty() {
        if (gameState.isFiftyFiftyUsed()) return;

        gameState.markFiftyFiftyUsed();
        btnFiftyFifty.setDisable(true);
        startLifelineAudio();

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

        lifelineOutputLabel.setText("50:50 used! Removed options " + removedLetters + ".");
    }

    @FXML
    private void handlePhone() {
        if (gameState.isPhoneUsed()) return;

        gameState.markPhoneUsed();
        btnPhone.setDisable(true);
        startLifelineAudio();

        Question q = gameState.getCurrentQuestion();
        String hint = lifelineService.getPhoneAFriendHint(q, gameState.getCurrentIndex(), eliminatedChoices);
        lifelineOutputLabel.setText(hint);
    }

    @FXML
    private void handleAudience() {
        if (gameState.isAudienceUsed()) return;

        gameState.markAudienceUsed();
        btnAudience.setDisable(true);
        startLifelineAudio();

        Question q = gameState.getCurrentQuestion();
        int[] percentages = lifelineService.getAudiencePercentages(q, gameState.getCurrentIndex(), eliminatedChoices);
        lifelineOutputLabel.setText(lifelineService.formatAudiencePoll(percentages));
    }

    @FXML
    private void handleDoubleDip() {
        if (gameState.isDoubleDipUsed()) return;

        gameState.markDoubleDipUsed();
        btnDoubleDip.setDisable(true);
        doubleDipActive = true;
        doubleDipFirstMissUsed = false;
        startLifelineAudio();

        lifelineOutputLabel.setText("Double Dip active! You get 2 attempts on this question.");
    }

    // Sound Effects

    private void preloadSounds() {
        String[] keys = {"play", "correct", "wrong", "lifeline", "win"};
        for (String key : keys) {
            String path = "/com/example/millionairequizgame/" + key + ".mp3";
            soundCache.put(key, new AudioClip(Objects.requireNonNull(getClass().getResource(path)).toExternalForm()));
        }
    }

    private void playSound(String key) {
        if (gameState.isSoundEnabled()) {
            soundCache.get(key).play();
        }
    }

    private void stopSound(String key) {
        soundCache.get(key).stop();
    }

    private void stopPlayDelay() {
        if (playSoundDelay != null) {
            playSoundDelay.stop();
        }
    }

    private void stopAllSounds() {
        stopPlayDelay();
        for (AudioClip clip : soundCache.values()) {
            clip.stop();
        }
    }

    // --- Sound, Play Again, & Quit Controls ---

    @FXML
    private void handleToggleSound() {
        boolean enabled = btnSoundToggle.isSelected();
        gameState.setSoundEnabled(enabled);
        btnSoundToggle.setText(enabled ? "SFX: ON" : "SFX: OFF");

        if (!enabled) {
            stopAllSounds();
        }
    }

    @FXML
    private void handlePlayAgain() throws IOException {
        boolean confirmed = showConfirmation(
                "Restart Game",
                "Are you sure you want to restart? You will lose your current progress and start a new game."
        );
        if (confirmed) {
            stopAllSounds();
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
        if (confirmed) {
            stopAllSounds();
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

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.YES;
    }
}
