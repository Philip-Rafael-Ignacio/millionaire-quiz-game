package com.example.millionairequizgame.controller;

import com.example.millionairequizgame.HelloApplication;
import javafx.fxml.FXML;
import javafx.scene.media.AudioClip;

import java.io.IOException;

public class StartController {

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
    private void handleStartGame() throws IOException {
        introClip.stop();
        HelloApplication.getGameState().reset();
        HelloApplication.setRoot("game-view");
    }
}