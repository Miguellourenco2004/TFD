package comm;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GroupCommunication {

    private static final String CONFIG_DIVIDER = ":";

    private final String id;
    private final int listenPort;
    private final Map<String, InetSocketAddress> peers = new HashMap<>();
    private final ExecutorService receiverThreads = Executors.newCachedThreadPool();
    private MessageListener listener;

    public interface MessageListener {
        void onMessageReceived(String message);
    }

    /**
     * Initializes the node with its ID and configuration file,
     * loads peers, and starts the server to listen for incoming messages.
     *
     * @param id             the identifier of this node
     * @param configFileName the path to the configuration file
     * @throws IOException if the configuration file cannot be read
     */
    public GroupCommunication(String id, String configFileName) throws IOException {
        this.id = id;
        try {
            loadConfig(configFileName);
        } catch (IOException e) {
            System.out.println("File not found: " + configFileName);
        }

        // Check if own ID is present in the config
        InetSocketAddress addr = peers.get(id);
        if (addr == null)
            throw new IllegalArgumentException("ID not found in config: " + id);
        this.listenPort = addr.getPort();

        startServer();
    }

    /**
     * Reads the configuration file and stores the IDs, IPs, and ports of all peers.
     *
     * @param configFileName the name of the configuration file
     * @throws IOException when the file does not exist
     */
    private void loadConfig(String configFileName) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(configFileName))) {
            String line;
            int idCounter = 0;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(CONFIG_DIVIDER);
                if (parts.length != 2)
                    throw new IllegalArgumentException("Bad config line: " + line);
                String ip = parts[0];
                int port = Integer.parseInt(parts[1]);
                peers.put(String.valueOf(idCounter), new InetSocketAddress(ip, port));
                idCounter++;
            }
        }
    }

    /**
     * Starts the server socket to listen for incoming connections from peers.
     * Each connection spawns a ReceiverHandler thread to process incoming messages.
     */
    private void startServer() {
        new Thread(() -> {
            try {
                ServerSocket serverSocket = new ServerSocket(listenPort);
                System.out.println("Listening on port " + listenPort);

                while (true) {
                    Socket clientSocket = serverSocket.accept();
                    receiverThreads.execute(new ReceiverHandler(clientSocket));
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    /**
     * Runnable that handles receiving messages from a single peer socket.
     * Reads lines continuously and prints them to the console.
     */
    private class ReceiverHandler implements Runnable {

        private final Socket socket;

        public ReceiverHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                String message;
                while ((message = in.readLine()) != null) {
                    System.out.println("[GroupCommunication received] -> " + message);
                    if (listener != null) {
                        listener.onMessageReceived(message);
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Sends the given message to all peers in the configuration except itself.
     * All messages are sent sequentially in the same thread.
     *
     * @param message the message to broadcast to all peers
     */
    public void sendToAll(String message) {
        for (Map.Entry<String, InetSocketAddress> entry : peers.entrySet()) {
            if (!entry.getKey().equals(id)) { // skip self
                sendMessage(entry.getValue(), message);
            }
        }
    }

    /**
     * Sends a message to a single peer via a socket connection.
     * Opens a temporary connection, sends the message, and closes the socket.
     *
     * @param address the InetSocketAddress of the peer
     * @param message the message to send
     */
    private void sendMessage(InetSocketAddress address, String message) {
        try (Socket socket = new Socket(address.getAddress(), address.getPort());
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            out.println(message);
        } catch (IOException e) {
            System.out.println("Failed to send to " + address);
        }
    }

    /**
     * Reads user input from the console and broadcasts it to all peers.
     * This method blocks until the user closes the console.
     *
     * @throws IOException if there is an error reading from the console
     */
    public void runConsole() throws IOException {
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
        String line;
        System.out.println("Type messages to send to all peers:");
        while ((line = console.readLine()) != null) {
            sendToAll(line);
        }
    }

    public void setListener(MessageListener listener) {
        this.listener = listener;
        System.out.println("Listener Set" + listener);
    }
}
