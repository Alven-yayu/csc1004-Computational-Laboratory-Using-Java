package com.example.gomokuexample;

import java.io.*;

class GomokuGame implements Serializable {  // 实现Serializable接口
    @Serial
    private static final long serialVersionUID = 1L; // 保证反序列化时的版本兼容

    private final int[][] board;          // 0: empty, 1: player1's stone, 2: player2's stone
    private int currentPlayer;      // 1: player1, 2: player2
    private boolean gameOver;       // true: game over, false: game not over
    private int winner;             // 0: no winner, 1: player 1 wins, 2: player 2 wins

    private final int boardSize;              // size of the board
    // scanner for human input

    public GomokuGame(int boardSize) {
        if (boardSize < 5 || boardSize > 20) {
            throw new IllegalArgumentException("Board size should be between 5 and 20.");
        }
        this.boardSize = boardSize;
        board = new int[boardSize][boardSize];            // init to be all zeros
        currentPlayer = 1;
        gameOver = false;
        winner = 0;
    }

    public GomokuGame() {
        this(15);
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public boolean checkDraw() {
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                if (board[i][j] == 0) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean checkWin(int x, int y) {
        int[][][] directionLines = {
                {{0, 1}, {0, -1}},  // vertical
                {{1, 0}, {-1, 0}},  // horizontal
                {{1, 1}, {-1, -1}}, // diagonal
                {{1, -1}, {-1, 1}}  // anti-diagonal
        };
        for (int[][] oppositeDirs : directionLines) {
            int count = 1;
            for (int[] direction : oppositeDirs) {
                int dx = direction[0];
                int dy = direction[1];
                for (int i = 1; i < 5; i++) {
                    int newX = x + i * dx;
                    int newY = y + i * dy;
                    if (isValidPosition(newX, newY) || board[newX][newY] != board[x][y]) {
                        break;
                    }
                    count++;
                    if (count >= 5) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean move(int x, int y) {
        // place a piece at (x, y) for the current player, and then switch to the other player
        if (gameOver) {
            return false;
        }

        if (isValidPosition(x, y)) {
            return false;
        }

        if (board[x][y] != 0) {
            return false;
        }
        board[x][y] = currentPlayer;
        if (checkWin(x, y)) {
            gameOver = true;
            winner = currentPlayer;
        }
        if (checkDraw()) {
            gameOver = true;
            winner = 0;
        }
        currentPlayer = currentPlayer == 1 ? 2 : 1;  // switch player
        return true;
    }

    public boolean isValidPosition(int x, int y) {
        return x < 0 || x >= boardSize || y < 0 || y >= boardSize;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public int getWinner() {
        return winner;
    }

    // Reset the board
    public void resetBoard() {
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                board[i][j] = 0;
            }
        }
        currentPlayer = 1;
        gameOver = false;
        winner = 0;
    }

    // To undo the stone and switch the player
    public void undoBoard(int x, int y) {
        board[x][y] = 0;
        currentPlayer = currentPlayer == 1 ? 2 : 1;
    }

    // To redo the operation and switch the player
    public void redoBoard(int x, int y, int player) {
        board[x][y] = player;
        currentPlayer = currentPlayer == 1 ? 2 : 1;
    }

    public int[][] getBoard() {
        return board;
    }

    // Save the game to a file
    public void saveGame(String filename) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filename))) {
            out.writeObject(this);  // Write the current game state to a file
            System.out.println("Game saved successfully!");
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error saving game.");
        }
    }

    // Load the game from a file
    public static GomokuGame loadGame(String filename) {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filename))) {
            return (GomokuGame) in.readObject();  // Read the game state from the file
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            System.out.println("Error loading game.");
            return null;
        }
    }

    public void play() {
    }
}
