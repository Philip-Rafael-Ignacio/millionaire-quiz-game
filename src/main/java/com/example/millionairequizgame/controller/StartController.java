package com.example.millionairequizgame.controller;

import com.example.millionairequizgame.HelloApplication;
import javafx.fxml.FXML;

import java.io.IOException;

public class StartController {

    @FXML
    private void handleStartGame() throws IOException {
        HelloApplication.getGameState().reset();
        HelloApplication.setRoot("game-view");
    }
}