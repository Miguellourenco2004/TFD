package streamlet;

import client.Request;
import client.Request.RequestType;
import entities.Block;
import streamlet.Node;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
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
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println(" Client API server running on port " + port);

            while (true) {
                Socket client = server.accept();
                new Thread(() -> handleClient(client)).start();
            }

        } catch (Exception e) {
            System.err.println(" Error in ClientApiServer: " + e.getMessage());
        }
    }

    private void handleClient(Socket socket) {
        try (socket;
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream())) {

            Object obj = in.readObject();
            if (!(obj instanceof Request req)) {
                System.err.println("Received unknown object.");
                return;
            }

            switch (req.type) {

                case Get -> {
                    List<Block> chain = node.blockchain.getFinalizedChain();
                    out.writeObject(chain);
                }

                case Put -> {
                    String amount = req.payload.orElse("0");


                    boolean ok = node.addTransaction(amount);

                    out.writeObject(ok);
                }

                default -> {
                    System.err.println(" Unknown request type.");
                }
            }

        } catch (Exception e) {
            System.err.println(" Error handling client: " + e.getMessage());
        }
    }
}
