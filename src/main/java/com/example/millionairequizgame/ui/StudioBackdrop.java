package com.example.millionairequizgame.ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

/**
 * Utility renderer that draws responsive, programmatic studio backgrounds onto a
 * JavaFX {@link Canvas}, including converging golden slatted walls, LED dot-matrix
 * light banks, and royal-blue overhead spotlight beams behind each screen.
 */
public final class StudioBackdrop {

    /** Visual lighting themes matched to each screen state in the quiz game. */
    public enum Theme {
        INTRO_GOLD_MATRIX,
        GAME_BLUE_SPOTLIGHT,
        END_VICTORY_GOLD
    }

    private StudioBackdrop() {
    }

    /**
     * Binds a non-interactive background {@link Canvas} to the dimensions of its parent
     * {@link StackPane} and redraws the specified studio {@link Theme} whenever the window resizes.
     *
     * @param container the root container whose width and height drive canvas sizing
     * @param canvas    the background canvas node declared in FXML
     * @param theme     the visual studio theme to render
     */
    public static void attach(StackPane container, Canvas canvas, Theme theme) {
        canvas.setManaged(false);
        canvas.setMouseTransparent(true);
        canvas.widthProperty().bind(container.widthProperty());
        canvas.heightProperty().bind(container.heightProperty());

        Runnable redraw = () -> draw(canvas, theme);
        canvas.widthProperty().addListener((obs, oldVal, newVal) -> redraw.run());
        canvas.heightProperty().addListener((obs, oldVal, newVal) -> redraw.run());
        redraw.run();
    }

    /** Clears the canvas and dispatches rendering to the selected {@link Theme} painter. */
    private static void draw(Canvas canvas, Theme theme) {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, w, h);

        switch (theme) {
            case INTRO_GOLD_MATRIX -> drawGoldMatrixStage(gc, w, h, 1.0);
            case END_VICTORY_GOLD -> drawGoldMatrixStage(gc, w, h, 0.90);
            case GAME_BLUE_SPOTLIGHT -> drawBlueSpotlightStage(gc, w, h);
        }
    }

    /**
     * Renders the warm gold-and-obsidian studio stage used on the start and victory screens,
     * layering radial center bloom, perspective slats, a 4x4 LED matrix grid, and an edge vignette.
     */
    private static void drawGoldMatrixStage(GraphicsContext gc, double w, double h, double intensity) {
        // Obsidian base + warm radiant center studio bloom (Image 1 & Image 3)
        gc.setFill(Color.rgb(6, 4, 2));
        gc.fillRect(0, 0, w, h);

        RadialGradient centerFlare = new RadialGradient(
                0, 0,
                0.5, 0.46,
                0.66,
                true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(254, 240, 138, 0.48 * intensity)),
                new Stop(0.24, Color.rgb(245, 158, 11, 0.36 * intensity)),
                new Stop(0.58, Color.rgb(120, 53, 15, 0.42 * intensity)),
                new Stop(1.0, Color.rgb(6, 4, 2, 0.98))
        );
        gc.setFill(centerFlare);
        gc.fillRect(0, 0, w, h);

        // Converging angled golden studio slats (Image 1 perspective wall)
        int slats = 18;
        double vanishX = w * 0.5;
        double vanishY = h * 0.46;
        for (int i = 0; i < slats; i++) {
            double t = (double) i / (slats - 1);
            double edgeY = h * (0.04 + t * 0.92);
            double innerY = vanishY + (edgeY - vanishY) * 0.48;
            double distCenter = Math.abs(t - 0.5) * 2.0;
            double alpha = (0.28 - distCenter * 0.16) * intensity;
            if (alpha > 0.03) {
                gc.setStroke(Color.rgb(251, 191, 36, alpha));
                gc.setLineWidth(Math.max(1.2, h * 0.004));
                gc.strokeLine(0, edgeY, vanishX - w * 0.02, innerY);
                gc.strokeLine(w, edgeY, vanishX + w * 0.02, innerY);
            }
        }

        // Curved glowing amber LED light-bank panels (4 x 4 grid)
        int cols = 4;
        int rows = 4;
        double padX = w * 0.04;
        double padY = h * 0.04;
        double gridW = w - padX * 2;
        double gridH = h - padY * 2;
        double cellW = gridW / cols;
        double cellH = gridH / rows;
        double gap = Math.min(w, h) * 0.016;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                double px = padX + c * cellW + gap * 0.5;
                double py = padY + r * cellH + gap * 0.5;
                double pw = cellW - gap;
                double ph = cellH - gap;

                double cx = (px + pw * 0.5) / w - 0.5;
                double cy = (py + ph * 0.5) / h - 0.46;
                double dist = Math.sqrt(cx * cx + cy * cy);
                double panelFalloff = Math.max(0.10, 1.0 - dist * 1.38) * intensity;

                gc.setFill(Color.rgb(38, 20, 4, 0.34 * panelFalloff));
                gc.fillRoundRect(px, py, pw, ph, 8, 8);
                gc.setStroke(Color.rgb(217, 119, 6, 0.26 * panelFalloff));
                gc.setLineWidth(1.1);
                gc.strokeRoundRect(px, py, pw, ph, 8, 8);

                int dotCols = 11;
                int dotRows = 6;
                double innerPadX = pw * 0.08;
                double innerPadY = ph * 0.12;
                double stepX = (pw - innerPadX * 2) / (dotCols - 1);
                double stepY = (ph - innerPadY * 2) / (dotRows - 1);
                double dotR = Math.max(1.7, Math.min(pw, ph) * 0.024);

                for (int dr = 0; dr < dotRows; dr++) {
                    for (int dc = 0; dc < dotCols; dc++) {
                        double dx = px + innerPadX + dc * stepX;
                        double dy = py + innerPadY + dr * stepY;

                        double dcx = dx / w - 0.5;
                        double dcy = dy / h - 0.46;
                        double dotDist = Math.sqrt(dcx * dcx * 1.1 + dcy * dcy * 1.3);
                        double glow = Math.max(0.04, 1.0 - dotDist * 1.55) * intensity;

                        if (glow > 0.46) {
                            gc.setFill(Color.rgb(254, 240, 138, 0.78 * glow));
                        } else if (glow > 0.24) {
                            gc.setFill(Color.rgb(245, 158, 11, 0.68 * glow));
                        } else {
                            gc.setFill(Color.rgb(180, 83, 9, 0.50 * glow));
                        }
                        gc.fillOval(dx - dotR, dy - dotR, dotR * 2, dotR * 2);
                    }
                }
            }
        }

        // Dark outer stage vignette for crisp foreground legibility
        RadialGradient edgeVignette = new RadialGradient(
                0, 0, 0.5, 0.46, 0.78, true, CycleMethod.NO_CYCLE,
                new Stop(0.55, Color.TRANSPARENT),
                new Stop(1.0, Color.rgb(3, 3, 5, 0.78))
        );
        gc.setFill(edgeVignette);
        gc.fillRect(0, 0, w, h);
    }

    /**
     * Renders the royal-blue gameplay stage backdrop featuring overhead cyan-blue bloom,
     * diagonal spotlight beams, floating bokeh particles, and a framing vignette.
     */
    private static void drawBlueSpotlightStage(GraphicsContext gc, double w, double h) {
        // Deep royal-blue studio backdrop (Image 2)
        LinearGradient base = new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(3, 14, 48)),
                new Stop(0.45, Color.rgb(6, 32, 98)),
                new Stop(1.0, Color.rgb(2, 9, 28))
        );
        gc.setFill(base);
        gc.fillRect(0, 0, w, h);

        // Overhead cyan-blue spotlight radial bloom
        RadialGradient overheadBloom = new RadialGradient(
                0, 0,
                0.48, 0.10,
                0.70,
                true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(56, 189, 248, 0.42)),
                new Stop(0.32, Color.rgb(37, 99, 235, 0.34)),
                new Stop(0.75, Color.rgb(8, 30, 84, 0.16)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(overheadBloom);
        gc.fillRect(0, 0, w, h);

        // Diagonal stage spotlight beams radiating from top-center
        double originX = w * 0.48;
        double originY = -h * 0.08;
        double[] beamAngles = {-0.66, -0.42, -0.20, 0.00, 0.20, 0.42, 0.66};
        double[] beamWidths = {0.10, 0.12, 0.14, 0.16, 0.14, 0.12, 0.10};

        for (int i = 0; i < beamAngles.length; i++) {
            double angle = beamAngles[i];
            double spread = beamWidths[i];
            double len = Math.max(w, h) * 1.48;
            double x1 = originX + Math.sin(angle - spread * 0.5) * len;
            double y1 = originY + Math.cos(angle - spread * 0.5) * len;
            double x2 = originX + Math.sin(angle + spread * 0.5) * len;
            double y2 = originY + Math.cos(angle + spread * 0.5) * len;

            LinearGradient beamGrad = new LinearGradient(
                    originX, 0, originX, h, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.rgb(125, 211, 252, 0.22)),
                    new Stop(0.55, Color.rgb(56, 189, 248, 0.09)),
                    new Stop(1.0, Color.TRANSPARENT)
            );
            gc.setFill(beamGrad);
            gc.fillPolygon(new double[]{originX, x1, x2}, new double[]{originY, y1, y2}, 3);
        }

        // Luminous blue/cyan/white studio bokeh particles (Image 2)
        double[][] particles = {
                {0.07, 0.18, 4.5, 0.42}, {0.12, 0.58, 6.2, 0.34}, {0.18, 0.34, 3.6, 0.50},
                {0.24, 0.80, 5.2, 0.32}, {0.31, 0.14, 4.2, 0.46}, {0.38, 0.70, 3.2, 0.38},
                {0.44, 0.28, 5.8, 0.44}, {0.52, 0.20, 5.5, 0.48}, {0.58, 0.64, 4.2, 0.38},
                {0.64, 0.28, 6.6, 0.36}, {0.72, 0.82, 4.6, 0.32}, {0.80, 0.16, 5.0, 0.40},
                {0.87, 0.54, 3.8, 0.34}, {0.93, 0.24, 6.0, 0.28}, {0.16, 0.88, 3.5, 0.30},
                {0.61, 0.89, 4.4, 0.28}, {0.48, 0.48, 3.0, 0.42}, {0.76, 0.42, 4.0, 0.36}
        };
        for (int i = 0; i < particles.length; i++) {
            double px = particles[i][0] * w;
            double py = particles[i][1] * h;
            double radius = particles[i][2];
            double alpha = particles[i][3];
            gc.setFill(i % 5 == 0
                    ? Color.rgb(224, 242, 254, alpha)
                    : Color.rgb(56, 189, 248, alpha));
            gc.fillOval(px - radius, py - radius, radius * 2, radius * 2);
        }

        // Subtle outer studio vignette
        RadialGradient vignette = new RadialGradient(
                0, 0, 0.5, 0.5, 0.80, true, CycleMethod.NO_CYCLE,
                new Stop(0.60, Color.TRANSPARENT),
                new Stop(1.0, Color.rgb(2, 6, 20, 0.74))
        );
        gc.setFill(vignette);
        gc.fillRect(0, 0, w, h);
    }
}