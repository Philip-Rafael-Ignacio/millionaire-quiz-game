package com.example.millionairequizgame;

import com.example.millionairequizgame.model.GameState;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class HelloApplication extends Application {

    private static Scene scene;
    private static final GameState gameState = new GameState();
    private static boolean lastGameWon = false;
    private static int lastFinalPrize = 0;
    private static boolean lastTimedOut = false;
    private static int lastRankedClearSeconds = -1;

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

    public static void setRoot(String fxml) throws IOException {
        Parent nextRoot = loadFXML(fxml);
        scene.setRoot(nextRoot);
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static GameState getGameState() {
        return gameState;
    }

    public static void setEndResult(boolean won, int finalPrize) {
        setEndResult(won, finalPrize, false, -1);
    }

    public static void setEndResult(boolean won, int finalPrize, boolean timedOut) {
        setEndResult(won, finalPrize, timedOut, -1);
    }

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