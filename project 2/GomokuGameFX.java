package com.example.gomokuexample;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.*;
import java.util.EmptyStackException;
import java.util.Stack;

public class GomokuGameFX extends Application {
    private static final int CELL_SIZE = 40;
    private static final int BOARD_SIZE = 15;
    private GomokuGame game;
    private final int[][] save = new int[15][15];
    private final Stack<Integer> undosavex = new Stack<>();
    private final Stack<Integer> undosavey = new Stack<>();
    private final Stack<Integer> redosavex = new Stack<>();
    private final Stack<Integer> redosavey = new Stack<>();
    private Label timerLabel;
    private Timeline timer;

    private static final int TIME_LIMIT = 30; // 30 seconds per player
    private int remainingTime;
    private Label currentplayerlabel;

    @Override
    public void start(Stage primaryStage) {
        game = new GomokuGame(BOARD_SIZE);
        StackPane root = new StackPane();
        Canvas canvas = new Canvas(CELL_SIZE * BOARD_SIZE, CELL_SIZE * BOARD_SIZE);
        currentplayerlabel = new Label("Player1 starts first!");
        currentplayerlabel.setFont(new Font("Arial", 30));
        currentplayerlabel.setTranslateX(100);

        timerLabel = new Label("Time: " + TIME_LIMIT + "s");
        timerLabel.setFont(new Font("Arial", 20));
        timerLabel.setTranslateX(100);
        timerLabel.setTranslateY(50);

        // Initialize board and set mouse click handler
        drawBoard(canvas.getGraphicsContext2D(), currentplayerlabel);
        setupMouseClickHandler(canvas, currentplayerlabel);

        // Initialize buttons and actions
        Button start = createButton("Restart", 100, 120, e -> restartGame(canvas, currentplayerlabel));
        Button exit = createButton("Exit", 100, 70, e -> primaryStage.close());
        Button undo = createButton("◀", 100, 110, e -> undoMove(canvas, currentplayerlabel));
        Button redo = createButton("▶", 130, 133, e -> redoMove(canvas, currentplayerlabel));
        Button save = createButton("Save", 100, 160, e -> saveGame());
        Button load = createButton("Load", 130, 160, e -> loadGame());

        // Layout buttons
        VBox guibox = new VBox();
        guibox.setTranslateX(CELL_SIZE * BOARD_SIZE + 10);
        guibox.setTranslateY(0);
        guibox.getChildren().addAll(start, currentplayerlabel, timerLabel, save, load, exit, redo, undo);
        root.getChildren().add(canvas);
        root.getChildren().add(guibox);
        StackPane.setAlignment(canvas, Pos.TOP_LEFT);
        StackPane.setAlignment(guibox, Pos.TOP_RIGHT);

        Scene scene = new Scene(root, CELL_SIZE * BOARD_SIZE + 600, CELL_SIZE * BOARD_SIZE + 200);
        primaryStage.setTitle("Gomoku Game");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Create a button with a specific action
    private Button createButton(String text, double x, double y, EventHandler<ActionEvent> action) {
        Button button = new Button(text);
        button.setTranslateX(x);
        button.setTranslateY(y);
        button.setOnAction(action);
        return button;
    }

    // Draw the game board and update the player label
    private void drawBoard(GraphicsContext gc, Label currentplayerlabel) {
        gc.clearRect(0, 0, CELL_SIZE * BOARD_SIZE, CELL_SIZE * BOARD_SIZE);
        gc.setFill(Color.rgb(139, 69, 19)); // A wood-like color (brown)
        gc.fillRect(0, 0, CELL_SIZE * BOARD_SIZE, CELL_SIZE * BOARD_SIZE);
        gc.setStroke(Color.rgb(101, 67, 33)); // Darker brown for grid lines

        // Draw the grid
        for (int i = 1; i <= BOARD_SIZE; i++) {
            gc.strokeLine(i * CELL_SIZE - 20, 20, i * CELL_SIZE - 20, CELL_SIZE * BOARD_SIZE - 20);
            gc.strokeLine(20, i * CELL_SIZE - 20, CELL_SIZE * BOARD_SIZE - 20, i * CELL_SIZE - 20);
        }

        // Draw the stones (black and white)
        int[][] board = game.getBoard();
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                double x = (i + 0.1) * CELL_SIZE;
                double y = (j + 0.1) * CELL_SIZE;
                double w = CELL_SIZE * 0.8;
                double h = CELL_SIZE * 0.8;

                if (board[i][j] == 1) {
                    gc.setFill(Color.BLACK);
                    gc.fillOval(x, y, w, h);
                    gc.strokeOval(x, y, w, h);
                } else if (board[i][j] == 2) {
                    gc.setFill(Color.WHITE);
                    gc.fillOval(x, y, w, h);
                    gc.strokeOval(x, y, w, h);
                }
            }
        }

        updatePlayerLabel(currentplayerlabel);
    }

    // Update the current player label
    private void updatePlayerLabel(Label currentplayerlabel) {
        if (game.getCurrentPlayer() == 1) {
            currentplayerlabel.setText("Currentplayer is Player1");
        } else if (game.getCurrentPlayer() == 2) {
            currentplayerlabel.setText("Currentplayer is Player2");
        } else {
            currentplayerlabel.setText("Game hasn't started yet");
        }
    }

    // Handle mouse click for placing stones
    private void setupMouseClickHandler(Canvas canvas, Label currentplayerlabel) {
        canvas.setOnMouseClicked(e -> {
            int x = (int) (e.getX() / CELL_SIZE);
            int y = (int) (e.getY() / CELL_SIZE);
            undosavex.add(x);
            undosavey.add(y);
            redosavex.clear();
            redosavey.clear();
            save[x][y] = game.getCurrentPlayer();

            if (game.move(x, y)) {
                drawBoard(canvas.getGraphicsContext2D(), currentplayerlabel);
                checkGameOver(currentplayerlabel);
                stopTimer();
                startTimer();
            } else {
                System.out.println("Invalid move!");
            }
        });
    }

    // Start the countdown timer for the current player
    private void startTimer() {
        remainingTime = TIME_LIMIT;
        timerLabel.setText("Time: " + remainingTime + "s");
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            remainingTime--;
            timerLabel.setText("Time: " + remainingTime + "s");
            if (remainingTime <= 0) {
                stopTimer();
                game.move(-1, -1); // Skip move
                checkGameOver(timerLabel);
                drawBoard(timerLabel.getGraphicTextGap());
                switchPlayer(timerLabel);
            }
        }));
        timer.setCycleCount(TIME_LIMIT);
        timer.play();
    }

    private void drawBoard(double graphicTextGap) {
    }

    // Stop the timer
    private void stopTimer() {
        if (timer != null) {
            timer.stop();
        }
    }

    // Switch to the other player without making a move
    private void switchPlayer(Label currentplayerlabel) {
        game.move(-1, -1); // Switch to the other player without making a move
        updatePlayerLabel(currentplayerlabel);
        startTimer(); // Start the new player's timer
    }

    // Check if the game is over and display the winner
    private void checkGameOver(Label currentplayerlabel) {
        if (game.isGameOver()) {
            Stage winnerStage = new Stage();
            winnerStage.setWidth(500);
            winnerStage.setHeight(100);
            Label winner = new Label();
            winner.setFont(new Font("Arial", 30));
            winner.setText(game.getWinner() != 0 ?
                    "Game over! The winner is player " + game.getWinner() + "!" :
                    "Draw!");
            winnerStage.setScene(new Scene(winner));
            winnerStage.show();
        }
    }

    // Restart the game
    private void restartGame(Canvas canvas, Label currentplayerlabel) {
        game.resetBoard();
        drawBoard(canvas.getGraphicsContext2D(), currentplayerlabel);
        currentplayerlabel.setText("Player1 starts first!");
        undosavex.clear();
        undosavey.clear();
        stopTimer();
        startTimer();
    }

    // Undo the last move
    private void undoMove(Canvas canvas, Label currentplayerlabel) {
        if (!game.isGameOver()) {
            try {
                int x = undosavex.pop();
                int y = undosavey.pop();
                redosavex.add(x);
                redosavey.add(y);
                game.undoBoard(x, y);
                drawBoard(canvas.getGraphicsContext2D(), currentplayerlabel);
            } catch (EmptyStackException e) {
                System.out.println("No stone to undo!");
            }
        }
    }

    // Redo the last undone move
    private void redoMove(Canvas canvas, Label currentplayerlabel) {
        if (!game.isGameOver()) {
            try {
                int x = redosavex.pop();
                int y = redosavey.pop();
                undosavex.add(x);
                undosavey.add(y);
                int player = save[x][y];
                game.redoBoard(x, y, player);
                drawBoard(canvas.getGraphicsContext2D(), currentplayerlabel);
            } catch (EmptyStackException e) {
                System.out.println("No move to redo!");
            }
        }
    }

    // Save the current game state to a file
    private void saveGame() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Game Files", "*.game"));
        File file = fileChooser.showSaveDialog(null);

        if (file != null) {
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
                out.writeObject(game);
                System.out.println("Game saved successfully!");
            } catch (IOException e) {
                e.printStackTrace();
                System.out.println("Error saving game.");
            }
        }
    }

    // Load a game state from a file
    private void loadGame() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Game Files", "*.game"));
        File file = fileChooser.showOpenDialog(null);

        if (file != null) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
                game = (GomokuGame) in.readObject();
                drawBoard(new Canvas(CELL_SIZE * BOARD_SIZE, CELL_SIZE * BOARD_SIZE).getGraphicsContext2D(), new Label());
                System.out.println("Game loaded successfully!");
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
                System.out.println("Error loading game.");
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
