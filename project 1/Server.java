package org.example;

import java.io.*;
import java.util.*;
import java.net.*;

public class Server {
    static Vector<ClientHandler> ar = new Vector<>();
    static int i = 0;

    public static void main(String[] args) throws IOException {
        ServerSocket ss = new ServerSocket(1234);
        Socket s;

        // create a file to store
        File file = new File("Store.txt");
        if (!file.exists()) {
            file.createNewFile();
        }

        while (true) {
            s = ss.accept();
            System.out.println("New client request received : " + s);
            DataInputStream dis = new DataInputStream(s.getInputStream());
            DataOutputStream dos = new DataOutputStream(s.getOutputStream());
            System.out.println("Creating a new handler for this client...");
            String clientUsername = dis.readUTF();

            // create a new clienthandler
            ClientHandler mtch = new ClientHandler(s, clientUsername, dis, dos);
            Thread t = new Thread(mtch);
            System.out.println("Adding this client to active client list");
            ar.add(mtch);

            // send userlist to new client
            tonew(dos, clientUsername);

            t.start();
            i++;
        }
    }


    private static void tonew(DataOutputStream dos, String clientUsername) throws IOException {
        StringBuilder usersList = new StringBuilder("other users in the chatroom:\n");
        for (ClientHandler mc : ar) {
            if (!mc.name.equals(clientUsername)) {
                usersList.append(mc.name).append(" (ID: ").append(mc.s.getPort()).append(")\n");
            }
        }
        if (!usersList.isEmpty()) {
            dos.writeUTF(usersList.toString());
        }
    }
}

class ClientHandler implements Runnable {
    public String name;
    final DataInputStream dis;
    final DataOutputStream dos;
    Socket s;
    boolean isloggedin;

    public ClientHandler(Socket s, String name, DataInputStream dis, DataOutputStream dos) {
        this.dis = dis;
        this.dos = dos;
        this.name = name;
        this.s = s;
        this.isloggedin = true;
    }

    @Override
    public void run() {
        String received;
        while (true) {
            try {
                received = dis.readUTF();
                if (received.equals("logout")) {
                    this.isloggedin = false;
                    // Broadcast the user's departure message
                    toleft();
                    this.s.close();
                    break;
                }

                for (ClientHandler mc : Server.ar) {
                    if (mc.isloggedin) {
                        mc.dos.writeUTF(this.name + " : " + received);  // Broadcast to all active clients
                    }
                }
                // store the chat record
                try (BufferedWriter writer = new BufferedWriter(new FileWriter("Store.txt", true))) {
                    writer.write(this.name + ": " + received);
                    writer.newLine();
                } catch (IOException e) {
                    e.printStackTrace();
                }

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        try {
            this.dis.close();
            this.dos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // send leave message
    private void toleft() {
        for (ClientHandler mc : Server.ar) {
            if (mc.isloggedin) {
                try {
                    mc.dos.writeUTF(this.name + " (ID: " + this.s.getPort() + ") quit");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
