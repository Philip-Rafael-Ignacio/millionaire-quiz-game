package com.example.millionairequizgame.controller;

import com.example.millionairequizgame.HelloApplication;
import com.example.millionairequizgame.model.GameState;
import com.example.millionairequizgame.ui.StudioBackdrop;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;

import java.io.IOException;
import java.util.Objects;

public class StartController {

    @FXML private StackPane rootPane;
    @FXML private Canvas backdropCanvas;
    @FXML private VBox initialMenuBox;
    @FXML private VBox modeSelectBox;
    @FXML private Button btnStart;
    @FXML private Button btnClassic;
    @FXML private Button btnTimeTrial;

    private AudioClip introClip;

    @FXML
    public void initialize() {
        StudioBackdrop.attach(rootPane, backdropCanvas, StudioBackdrop.Theme.INTRO_GOLD_MATRIX);

        introClip = new AudioClip(
                Objects.requireNonNull(getClass().getResource("/com/example/millionairequizgame/intro.mp3")).toExternalForm()
        );
        if (HelloApplication.getGameState().isSoundEnabled()) {
            introClip.play();
        }
    }

    @FXML
    private void handleShowModeSelect() {
        initialMenuBox.setVisible(false);
        initialMenuBox.setManaged(false);
        modeSelectBox.setVisible(true);
        modeSelectBox.setManaged(true);
    }

    @FXML
    private void handleBackToMenu() {
        modeSelectBox.setVisible(false);
        modeSelectBox.setManaged(false);
        initialMenuBox.setVisible(true);
        initialMenuBox.setManaged(true);
    }

    @FXML
    private void handleClassicMode() throws IOException {
        if (btnClassic != null) {
            btnClassic.setDisable(true);
        }
        startGameWithMode(GameState.GameMode.CLASSIC);
    }

    @FXML
    private void handleTimeTrialMode() throws IOException {
        if (btnTimeTrial != null) {
            btnTimeTrial.setDisable(true);
        }
        startGameWithMode(GameState.GameMode.TIME_TRIAL);
    }

    @FXML
    private void handleRankedMode() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Ranked Mode");
        alert.setHeaderText(null);
        alert.setContentText("Ranked Mode is coming soon!");
        alert.showAndWait();
    }

    @FXML
    private void handleLeaderboards() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Leaderboards");
        alert.setHeaderText(null);
        alert.setContentText("Leaderboards are coming soon!");
        alert.showAndWait();
    }

    private void startGameWithMode(GameState.GameMode mode) throws IOException {
        if (introClip != null) {
            introClip.stop();
        }
        GameState state = HelloApplication.getGameState();
        state.setGameMode(mode);
        state.reset();
        HelloApplication.setRoot("game-view");
    }
}