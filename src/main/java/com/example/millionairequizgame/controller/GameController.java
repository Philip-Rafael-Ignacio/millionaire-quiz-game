package com.example.millionairequizgame.controller;

import com.example.millionairequizgame.HelloApplication;
import com.example.millionairequizgame.model.GameState;
import com.example.millionairequizgame.model.Question;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GameController {

    @FXML private Label questionNumberLabel;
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
    private GameState gameState;

    @FXML
    public void initialize() {
        gameState = HelloApplication.getGameState();
        answerButtons = new Button[]{btnA, btnB, btnC, btnD};

        btnSoundToggle.setSelected(gameState.isSoundEnabled());
        btnSoundToggle.setText(gameState.isSoundEnabled() ? "SFX: ON" : "SFX: OFF");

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
            prizeLadderBox.getChildren().add(tierLabel);
            ladderLabels.add(0, tierLabel);
        }
    }

    private void loadCurrentQuestion() {
        Question q = gameState.getCurrentQuestion();
        int idx = gameState.getCurrentIndex();

        questionNumberLabel.setText(String.format("Question %d of %d (%s)",
                idx + 1, gameState.getTotalQuestions(), gameState.getCurrentDifficultyLabel()));
        questionLabel.setText(q.getPrompt());
        lifelineOutputLabel.setText("");

        char[] letters = {'A', 'B', 'C', 'D'};
        for (int i = 0; i < 4; i++) {
            answerButtons[i].setText(letters[i] + ": " + q.getChoice(i));
            answerButtons[i].setDisable(false);
            answerButtons[i].setStyle("");
        }

        btnFiftyFifty.setDisable(gameState.isFiftyFiftyUsed());
        btnPhone.setDisable(gameState.isPhoneUsed());
        btnAudience.setDisable(gameState.isAudienceUsed());
        btnDoubleDip.setDisable(gameState.isDoubleDipUsed());

        updatePrizeLadderHighlight();
    }

    private void updatePrizeLadderHighlight() {
        int current = gameState.getCurrentIndex();
        for (int i = 0; i < ladderLabels.size(); i++) {
            Label label = ladderLabels.get(i);
            if (i == current) {
                label.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: black; -fx-font-weight: bold; -fx-padding: 3 6;");
            } else if (gameState.isSafeLevel(i)) {
                label.setStyle("-fx-font-weight: bold; -fx-padding: 3 6;");
            } else {
                label.setStyle("-fx-padding: 3 6;");
            }
        }
    }

    @FXML private void handleAnswerA() { handleAnswerSelection(0); }
    @FXML private void handleAnswerB() { handleAnswerSelection(1); }
    @FXML private void handleAnswerC() { handleAnswerSelection(2); }
    @FXML private void handleAnswerD() { handleAnswerSelection(3); }

    private void handleAnswerSelection(int selectedIndex) {
        String chosenText = answerButtons[selectedIndex].getText();
        boolean confirmed = showConfirmation(
                "Final Answer",
                "Lock in \"" + chosenText + "\" as your final answer?"
        );

        if (!confirmed) {
            return;
        }

        evaluateAnswer(selectedIndex);
    }

    private void evaluateAnswer(int selectedIndex) {
        Question q = gameState.getCurrentQuestion();
        int correctIndex = q.getCorrectIndex();
        boolean isCorrect = q.isCorrect(selectedIndex);

        for (Button btn : answerButtons) {
            btn.setDisable(true);
        }

        answerButtons[correctIndex].setStyle("-fx-background-color: #22c55e; -fx-text-fill: white; -fx-font-weight: bold;");
        if (!isCorrect) {
            answerButtons[selectedIndex].setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");
        }

        PauseTransition pause = new PauseTransition(Duration.seconds(1.2));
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

    // --- Lifelines (Placeholders for Member 3; no confirmation popups) ---

    @FXML
    private void handleFiftyFifty() {
        gameState.markFiftyFiftyUsed();
        btnFiftyFifty.setDisable(true);
        lifelineOutputLabel.setText("Kevin ikaw na bahala");
    }

    @FXML
    private void handlePhone() {
        gameState.markPhoneUsed();
        btnPhone.setDisable(true);
        lifelineOutputLabel.setText("Kevin ikaw na bahala");
    }

    @FXML
    private void handleAudience() {
        gameState.markAudienceUsed();
        btnAudience.setDisable(true);
        lifelineOutputLabel.setText("Kevin ikaw na bahala");
    }

    @FXML
    private void handleDoubleDip() {
        gameState.markDoubleDipUsed();
        btnDoubleDip.setDisable(true);
        lifelineOutputLabel.setText("Kevin ikaw na bahala");
    }

    // --- Sound, Play Again, & Quit Controls ---

    @FXML
    private void handleToggleSound() {
        boolean enabled = btnSoundToggle.isSelected();
        gameState.setSoundEnabled(enabled);
        btnSoundToggle.setText(enabled ? "SFX: ON" : "SFX: OFF");
    }

    @FXML
    private void handlePlayAgain() throws IOException {
        boolean confirmed = showConfirmation(
                "Restart Game",
                "Are you sure you want to restart? You will lose your current progress and start a new game."
        );
        if (confirmed) {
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

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.YES;
    }
}