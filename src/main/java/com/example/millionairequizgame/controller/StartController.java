package com.example.millionairequizgame.controller;

import com.example.millionairequizgame.HelloApplication;
import com.example.millionairequizgame.model.GameState;
import com.example.millionairequizgame.ui.StudioBackdrop;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;
import javafx.scene.text.Font;

import java.io.IOException;
import java.net.URL;
import java.util.List;

/**
 * Controller for the Start Screen ({@code start-view.fxml}).
 * <p>
 * Manages transitions between the initial home menu, the game-mode selector
 * (Classic, Time Trial, Ranked), and the in-memory Ranked Leaderboards panel,
 * while coordinating intro/lobby background audio and the animated studio backdrop.
 */
public class StartController {

    @FXML private StackPane rootPane;
    @FXML private Canvas backdropCanvas;
    @FXML private VBox initialMenuBox;
    @FXML private VBox modeSelectBox;
    @FXML private VBox leaderboardBox;

    @FXML private Button btnStart;
    @FXML private Button btnClassic;
    @FXML private Button btnTimeTrial;
    @FXML private Button btnRanked;

    @FXML private Label emptyLeaderboardLabel;
    @FXML private ScrollPane leaderboardScrollPane;
    @FXML private VBox leaderboardEntriesBox;

    private AudioClip introClip;
    private AudioClip lobbyClip;

    /**
     * Attaches the gold-matrix studio backdrop and starts the intro theme if sound is enabled.
     */
    @FXML
    public void initialize() {
        StudioBackdrop.attach(rootPane, backdropCanvas, StudioBackdrop.Theme.INTRO_GOLD_MATRIX);

        URL introUrl = getClass().getResource("/com/example/millionairequizgame/intro.mp3");
        if (introUrl != null) {
            introClip = new AudioClip(introUrl.toExternalForm());
        }

        URL lobbyUrl = getClass().getResource("/com/example/millionairequizgame/lobby.mp3");
        if (lobbyUrl != null) {
            lobbyClip = new AudioClip(lobbyUrl.toExternalForm());
        }

        if (HelloApplication.getGameState().isSoundEnabled() && introClip != null) {
            introClip.play();
        }
    }

    /** Switches from the home menu to the mode selection panel and transitions to lobby audio. */
    @FXML
    private void handleShowModeSelect() {
        initialMenuBox.setVisible(false);
        initialMenuBox.setManaged(false);
        if (leaderboardBox != null) {
            leaderboardBox.setVisible(false);
            leaderboardBox.setManaged(false);
        }

        modeSelectBox.setVisible(true);
        modeSelectBox.setManaged(true);

        if (introClip != null) {
            introClip.stop();
        }
        if (HelloApplication.getGameState().isSoundEnabled() && lobbyClip != null) {
            lobbyClip.play();
        }
    }

    /** Returns from either the mode selector or leaderboards panel back to the initial home menu. */
    @FXML
    private void handleBackToMenu() {
        modeSelectBox.setVisible(false);
        modeSelectBox.setManaged(false);
        if (leaderboardBox != null) {
            leaderboardBox.setVisible(false);
            leaderboardBox.setManaged(false);
        }

        initialMenuBox.setVisible(true);
        initialMenuBox.setManaged(true);

        if (lobbyClip != null && lobbyClip.isPlaying()) {
            lobbyClip.stop();
            if (HelloApplication.getGameState().isSoundEnabled() && introClip != null) {
                introClip.play();
            }
        }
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
    private void handleRankedMode() throws IOException {
        if (btnRanked != null) {
            btnRanked.setDisable(true);
        }
        startGameWithMode(GameState.GameMode.RANKED);
    }

    /**
     * Populates and displays the Ranked Mode leaderboard sorted from fastest to slowest clear time,
     * or displays an empty-state prompt when no Ranked runs have been completed yet.
     */
    @FXML
    private void handleLeaderboards() {
        List<GameState.LeaderboardEntry> entries = HelloApplication.getGameState().getLeaderboard();

        if (entries.isEmpty()) {
            emptyLeaderboardLabel.setVisible(true);
            emptyLeaderboardLabel.setManaged(true);
            leaderboardScrollPane.setVisible(false);
            leaderboardScrollPane.setManaged(false);
        } else {
            emptyLeaderboardLabel.setVisible(false);
            emptyLeaderboardLabel.setManaged(false);
            leaderboardScrollPane.setVisible(true);
            leaderboardScrollPane.setManaged(true);

            leaderboardEntriesBox.getChildren().clear();
            for (int i = 0; i < entries.size(); i++) {
                GameState.LeaderboardEntry entry = entries.get(i);
                Label row = new Label(String.format("#%-3d %s = %d seconds",
                        i + 1,
                        entry.getRunLabel(),
                        entry.getElapsedSeconds()));
                row.setFont(Font.font("Monospaced", 15));
                row.setStyle("-fx-text-fill: #FDE047; -fx-font-weight: bold;");
                row.getStyleClass().add("leaderboard-row");
                leaderboardEntriesBox.getChildren().add(row);
            }
        }

        initialMenuBox.setVisible(false);
        initialMenuBox.setManaged(false);
        modeSelectBox.setVisible(false);
        modeSelectBox.setManaged(false);

        leaderboardBox.setVisible(true);
        leaderboardBox.setManaged(true);
    }

    /**
     * Stops menu audio, configures the chosen {@link GameState.GameMode}, resets session state,
     * and transitions to {@code game-view.fxml}.
     */
    private void startGameWithMode(GameState.GameMode mode) throws IOException {
        if (introClip != null) {
            introClip.stop();
        }
        if (lobbyClip != null) {
            lobbyClip.stop();
        }

        GameState state = HelloApplication.getGameState();
        state.setGameMode(mode);
        state.reset();
        HelloApplication.setRoot("game-view");
    }
}