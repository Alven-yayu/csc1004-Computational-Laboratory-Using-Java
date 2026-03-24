package org.example;

import java.io.*;
import java.net.*;
import java.util.Date;
import java.util.Scanner;

public class Client {
    final static int ServerPort = 1234;
    private static boolean running = true;
    public static void main(String[] args) throws IOException {

        String name;
        Scanner scn = new Scanner(System.in);
        // Connect to the server
        InetAddress ip = InetAddress.getByName("localhost");
        Socket socket = new Socket(ip, ServerPort);
        DataInputStream dis = new DataInputStream(socket.getInputStream());
        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());

        // create a file to store
        File file = new File("Store.txt");
        if (!file.exists()) {
            file.createNewFile(); // Create the file if it doesn't exist
        }

        // Get id
        do {
            name = scn.nextLine();
            //create a random id
            if (name.equals("random")) {
                int randomNumber = (int)(Math.random() * 90000) + 10000;
                String randomString = String.valueOf(randomNumber);
                name = randomString;
                dos.writeUTF(randomString);  // Send username to server
            } else {
                //manually enter id
                dos.writeUTF(name);
            }

        } while (name.equals("random"));

        // Thread to send messages
        Thread sendMessage = new Thread(() -> {
            while (running) {
                String msg = scn.nextLine();
                try {
                    if (msg.equalsIgnoreCase("logout")) {
                        // Send logout command to server
                        dos.writeUTF("logout");
                        System.out.println("You have logged out");
                        dis.close();
                        dos.close();
                        socket.close();
                        running = false;
                        break;
                    }

                    // Other command options like #check, #search, #searchname
                    switch (msg) {
                        case "#check" -> {
                            // check all chat history
                            BufferedReader check = new BufferedReader(new FileReader("Store.txt"));
                            String messages;
                            while ((messages = check.readLine()) != null) {
                                System.out.println(messages);
                            }
                        }
                        case "#search" -> {
                            // search chat logs with keywords
                            System.out.println("Enter keyword to search:");
                            String keyword = scn.nextLine();
                            BufferedReader check = new BufferedReader(new FileReader("Store.txt"));
                            String Line;
                            while ((Line = check.readLine()) != null) {
                                if (Line.contains(keyword)) {
                                    System.out.println(Line);
                                }
                            }
                            check.close();
                        }
                        case "#searchname" -> {
                            // search chat logs from one user
                            System.out.println("Enter username to search:");
                            String username = scn.nextLine();

                            BufferedReader check = new BufferedReader(new FileReader("Store.txt"));
                            String Line;

                            while ((Line = check.readLine()) != null) {
                                int end1 = Line.indexOf(":");
                                String Name = Line.substring(0, end1);
                                if (Name.equals(username)) {
                                    System.out.println(Line);
                                }
                            }
                            check.close();
                        }
                    }

                    // Write the message to the server
                    dos.writeUTF(msg);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });

        // Thread to receive messages
        Thread readMessage = new Thread(() -> {
            while (running) {
                try {
                    // Read the message sent to this client
                    String msg = dis.readUTF();

                    // Get the current time
                    Date date = new Date();

                    // Display message with timestamp
                    System.out.println("[" + date + "] " + msg);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });

        sendMessage.start();
        readMessage.start();
    }
}
