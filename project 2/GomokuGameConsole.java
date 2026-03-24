package com.example.gomokuexample;

import java.util.Scanner;

public class GomokuGameConsole {
    public static void main(String[] args) {
        GomokuGame game = new GomokuGame(18);
        Scanner scanner = new Scanner(System.in);
        String command;

        System.out.println("Welcome to Gomoku! Type 'save' to save the game, 'load' to load a game, or 'exit' to quit.");

        while (true) {
            System.out.println("Enter a command: ");
            command = scanner.nextLine();

            if (command.equalsIgnoreCase("exit")) {
                System.out.println("Exiting the game.");
                break;
            } else if (command.equalsIgnoreCase("save")) {
                System.out.print("Enter file name to save the game: ");
                String fileName = scanner.nextLine();
                game.saveGame(fileName);  // Save the game to a file
            } else if (command.equalsIgnoreCase("load")) {
                System.out.print("Enter file name to load the game: ");
                String fileName = scanner.nextLine();
                game = GomokuGame.loadGame(fileName);  // Load the game from a file
                if (game != null) {
                    System.out.println("Game loaded successfully!");
                    game.play();  // Continue playing after loading the game
                } else {
                    System.out.println("Failed to load the game.");
                }
            } else {
                // Handle other commands or game play
                game.play();
            }
        }

        scanner.close();
    }
}
