package com.example.millionairequizgame.controller;

import com.example.millionairequizgame.HelloApplication;
import com.example.millionairequizgame.ui.StudioBackdrop;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

import java.io.IOException;

public class EndController {

    public Button btnPlayAgain;
    @FXML private StackPane rootPane;
    @FXML private Canvas backdropCanvas;
    @FXML private VBox resultCard;
    @FXML private SVGPath resultIcon;
    @FXML private Label resultTitleLabel;
    @FXML private Label resultSubtitleLabel;
    @FXML private Label finalPrizeLabel;

    @FXML
    public void initialize() {
        boolean won = HelloApplication.isLastGameWon();
        int prize = HelloApplication.getLastFinalPrize();

        StudioBackdrop.attach(
                rootPane,
                backdropCanvas,
                won ? StudioBackdrop.Theme.END_VICTORY_GOLD : StudioBackdrop.Theme.GAME_BLUE_SPOTLIGHT
        );

        resultTitleLabel.setText(won ? "Congratulations! You Won!" : "Game Over");
        if (resultSubtitleLabel != null) {
            resultSubtitleLabel.setText(won
                    ? "You conquered all 15 questions on the Millionaire prize ladder!"
                    : (prize > 0
                        ? "You walked away with your guaranteed safe milestone prize."
                        : "Better luck next round — step back onto the stage anytime."));
        }
        if (resultIcon != null) {
            resultIcon.setFill(won ? Color.web("#FDE047") : Color.web("#93C5FD"));
        }
        finalPrizeLabel.setText(String.format("Final Prize: ₱%,d", prize));

        if (resultCard != null) {
            resultCard.setOpacity(1.0);
            resultCard.setScaleX(1.0);
            resultCard.setScaleY(1.0);
        }
    }

    @FXML
    private void handlePlayAgain() throws IOException {
        HelloApplication.getGameState().reset();
        HelloApplication.setRoot("start-view");
    }
}
