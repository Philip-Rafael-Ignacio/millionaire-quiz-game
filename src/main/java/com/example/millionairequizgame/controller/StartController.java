package com.example.millionairequizgame.controller;

import com.example.millionairequizgame.HelloApplication;
import com.example.millionairequizgame.ui.StudioBackdrop;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.media.AudioClip;

import java.io.IOException;
import java.util.Objects;

public class StartController {

    @FXML private StackPane rootPane;
    @FXML private Canvas backdropCanvas;
    @FXML private Button btnStart;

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
    private void handleStartGame() throws IOException {
        if (btnStart != null) {
            btnStart.setDisable(true);
        }
        if (introClip != null) {
            introClip.stop();
        }
        HelloApplication.getGameState().reset();
        HelloApplication.setRoot("game-view");
    }
}
