package com.example.millionairequizgame.controller;

import com.example.millionairequizgame.HelloApplication;
import com.example.millionairequizgame.model.GameState;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;

import java.io.IOException;

public class StartController {

    @FXML private VBox initialMenuBox;
    @FXML private VBox modeSelectBox;

    private AudioClip introClip;

    @FXML
    public void initialize() {
        introClip = new AudioClip(
                getClass().getResource("/com/example/millionairequizgame/intro.mp3").toExternalForm()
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
        startGameWithMode(GameState.GameMode.CLASSIC);
    }

    @FXML
    private void handleTimeTrialMode() throws IOException {
        startGameWithMode(GameState.GameMode.TIME_TRIAL);
    }

    @FXML
    private void handleRankedMode() {
        // Placeholder until Kevin integrates Ranked Mode
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Ranked Mode");
        alert.setHeaderText(null);
        alert.setContentText("Ranked Mode is coming soon!");
        alert.showAndWait();
    }

    @FXML
    private void handleLeaderboards() {
        // Placeholder until Kevin integrates Leaderboards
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