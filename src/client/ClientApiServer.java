package client;

import entities.Block;
import streamlet.Node;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

public class ClientApiServer implements Runnable {

    private final Node node;
    private final int port;

    public ClientApiServer(Node node, int port) {
        this.node = node;
        this.port = port;
    }

    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println("Client API server running on port " + port);

            while (true) {
                Socket socket = serverSocket.accept();
                new Thread(() -> handleClient(socket)).start();
            }

        } catch (IOException e) {
            System.err.println("ClientApiServer error: " + e.getMessage());
        }
    }

    private void handleClient(Socket socket) {
        try (ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream())) {

            Object obj = in.readObject();
            if (!(obj instanceof Request req)) {
                out.writeObject(false);
                return;
            }

            switch (req.type) {

                case Put -> {
                    boolean ok = req.payload != null && node.addTransaction(req.payload);
                    out.writeObject(ok);
                }

                case Get -> {
                    List<Block> blocks = node.blockchain.toList();
                    out.writeObject(blocks);
                }
            }

        } catch (Exception e) {
            System.err.println("Client handler error: " + e.getMessage());
        }
    }
}
