package com.example.millionairequizgame;

import com.example.millionairequizgame.model.GameState;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/**
 * Main JavaFX application class for "Who Wants to Be a Millionaire?".
 * <p>
 * Manages the primary {@link Scene}, handles FXML view transitions across the
 * Start, Game, and End screens, and holds shared session state and end-of-round
 * outcome flags in memory.
 */
public class HelloApplication extends Application {

    private static Scene scene;
    private static final GameState gameState = new GameState();
    private static boolean lastGameWon = false;
    private static int lastFinalPrize = 0;
    private static boolean lastTimedOut = false;
    private static int lastRankedClearSeconds = -1;

    /**
     * Initializes the primary stage with the studio stylesheet and loads the start screen.
     */
    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("start-view"), 1060, 700);
        scene.getStylesheets().add(
                Objects.requireNonNull(HelloApplication.class.getResource("styles.css")).toExternalForm()
        );
        stage.setTitle("Who Wants to Be a Millionaire?");
        stage.setMinWidth(960);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Swaps the active root node of the primary scene to the specified FXML view.
     *
     * @param fxml base filename (without {@code .fxml}) inside the application resource package
     */
    public static void setRoot(String fxml) throws IOException {
        Parent nextRoot = loadFXML(fxml);
        scene.setRoot(nextRoot);
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    /** Returns the singleton in-memory {@link GameState} shared across controllers. */
    public static GameState getGameState() {
        return gameState;
    }

    /** Records standard win/loss outcome details before transitioning to the end screen. */
    public static void setEndResult(boolean won, int finalPrize) {
        setEndResult(won, finalPrize, false, -1);
    }

    /** Records end-of-game outcome details including whether a Time Trial clock expired. */
    public static void setEndResult(boolean won, int finalPrize, boolean timedOut) {
        setEndResult(won, finalPrize, timedOut, -1);
    }

    /**
     * Stores full end-of-round results for display on {@code end-view.fxml}.
     *
     * @param won                {@code true} if all 15 questions were answered correctly
     * @param finalPrize         total prize won (full prize on win, or last safe-haven milestone on loss)
     * @param timedOut           {@code true} if the round ended because a Time Trial timer reached zero
     * @param rankedClearSeconds total clear duration in seconds for Ranked wins, or {@code -1} otherwise
     */
    public static void setEndResult(boolean won, int finalPrize, boolean timedOut, int rankedClearSeconds) {
        lastGameWon = won;
        lastFinalPrize = finalPrize;
        lastTimedOut = timedOut;
        lastRankedClearSeconds = rankedClearSeconds;
    }

    public static boolean isLastGameWon() {
        return lastGameWon;
    }

    public static int getLastFinalPrize() {
        return lastFinalPrize;
    }

    public static boolean isLastTimedOut() {
        return lastTimedOut;
    }

    public static int getLastRankedClearSeconds() {
        return lastRankedClearSeconds;
    }
}