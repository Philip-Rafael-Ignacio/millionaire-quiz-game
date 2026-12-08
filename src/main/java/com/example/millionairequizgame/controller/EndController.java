package com.example.millionairequizgame.controller;

import com.example.millionairequizgame.HelloApplication;
import com.example.millionairequizgame.ui.StudioBackdrop;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.TextAlignment;

import java.io.IOException;

/**
 * Controller for the End / Victory / Game Over Screen ({@code end-view.fxml}).
 * <p>
 * Displays the final outcome banner, safe-haven or grand-prize payout, Ranked Mode
 * clear duration when applicable, and routes the player back to {@code start-view.fxml}
 * via the Play Again button.
 */
public class EndController {

    public Button btnPlayAgain;
    @FXML private StackPane rootPane;
    @FXML private Canvas backdropCanvas;
    @FXML private VBox resultCard;
    @FXML private SVGPath resultIcon;
    @FXML private Label resultTitleLabel;
    @FXML private Label resultSubtitleLabel;
    @FXML private Label finalPrizeLabel;

    /**
     * Configures the victory or game-over backdrop theme, status messaging, and
     * formatted final prize / Ranked clear time readout.
     */
    @FXML
    public void initialize() {
        boolean won = HelloApplication.isLastGameWon();
        boolean timedOut = HelloApplication.isLastTimedOut();
        int prize = HelloApplication.getLastFinalPrize();
        int rankedSeconds = HelloApplication.getLastRankedClearSeconds();

        StudioBackdrop.attach(
                rootPane,
                backdropCanvas,
                won ? StudioBackdrop.Theme.END_VICTORY_GOLD : StudioBackdrop.Theme.GAME_BLUE_SPOTLIGHT
        );

        if (won) {
            resultTitleLabel.setText("Congratulations! You Won!");
        } else if (timedOut) {
            resultTitleLabel.setText("Time's Up! Game Over");
        } else {
            resultTitleLabel.setText("Game Over");
        }

        if (resultSubtitleLabel != null) {
            if (won && rankedSeconds >= 0) {
                resultSubtitleLabel.setText("Ranked run complete! Your clear time has been recorded on the leaderboard.");
            } else if (won) {
                resultSubtitleLabel.setText("You conquered all 15 questions on the Millionaire prize ladder!");
            } else if (timedOut) {
                resultSubtitleLabel.setText(prize > 0
                        ? "The clock hit zero, but you walked away with your guaranteed safe milestone prize."
                        : "The clock hit zero before you locked in an answer — step back onto the stage anytime.");
            } else {
                resultSubtitleLabel.setText(prize > 0
                        ? "You walked away with your guaranteed safe milestone prize."
                        : "Better luck next round — step back onto the stage anytime.");
            }
        }

        if (resultIcon != null) {
            if (won) {
                resultIcon.setFill(Color.web("#FDE047"));
            } else if (timedOut) {
                resultIcon.setFill(Color.web("#FCA5A5"));
            } else {
                resultIcon.setFill(Color.web("#93C5FD"));
            }
        }

        if (won && rankedSeconds >= 0) {
            finalPrizeLabel.setText(String.format("Final Prize: ₱%,d\nClear Time: %d seconds", prize, rankedSeconds));
            finalPrizeLabel.setTextAlignment(TextAlignment.CENTER);
            finalPrizeLabel.setMinHeight(Region.USE_PREF_SIZE);
        } else {
            finalPrizeLabel.setText(String.format("Final Prize: ₱%,d", prize));
        }

        if (resultCard != null) {
            resultCard.setOpacity(1.0);
            resultCard.setScaleX(1.0);
            resultCard.setScaleY(1.0);
        }
    }

    /** Resets the active game state and returns to the start screen for a new session. */
    @FXML
    private void handlePlayAgain() throws IOException {
        HelloApplication.getGameState().reset();
        HelloApplication.setRoot("start-view");
    }
}