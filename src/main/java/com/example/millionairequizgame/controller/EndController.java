package com.example.millionairequizgame.controller;

import com.example.millionairequizgame.HelloApplication;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.io.IOException;

public class EndController {

    public Button btnPlayAgain;
    @FXML private Label resultTitleLabel;
    @FXML private Label finalPrizeLabel;

    @FXML
    public void initialize() {
        boolean won = HelloApplication.isLastGameWon();
        int prize = HelloApplication.getLastFinalPrize();

        resultTitleLabel.setText(won ? "Congratulations! You Won!" : "Game Over");
        finalPrizeLabel.setText(String.format("Final Prize: ₱%,d", prize));
    }

    @FXML
    private void handlePlayAgain() throws IOException {
        HelloApplication.getGameState().reset();
        HelloApplication.setRoot("start-view");
    }
}