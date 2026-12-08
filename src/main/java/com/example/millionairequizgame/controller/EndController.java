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
        boolean timedOut = HelloApplication.isLastTimedOut();
        int prize = HelloApplication.getLastFinalPrize();

        if (won) {
            resultTitleLabel.setText("Congratulations! You Won!");
        } else if (timedOut) {
            resultTitleLabel.setText("Time's Up! Game Over");
        } else {
            resultTitleLabel.setText("Game Over");
        }

        finalPrizeLabel.setText(String.format("Final Prize: ₱%,d", prize));
    }

    @FXML
    private void handlePlayAgain() throws IOException {
        HelloApplication.getGameState().reset();
        HelloApplication.setRoot("start-view");
    }
}