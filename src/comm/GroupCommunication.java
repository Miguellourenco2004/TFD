import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import entities.Message;

public class GroupCommunication implements AutoCloseable {

    private static final String CONFIG_DIVIDER = ":";

    private final String id;
    private final Consumer<Message> deliverCallback;
    private final int listenPort;
    private final Map<String, InetSocketAddress> peers = new HashMap<>();
    private final Map<String, Socket> peerSockets = new HashMap<>();
    private final Map<String, ObjectOutputStream> peerOutputs = new HashMap<>();
    private Thread listenerThread;
    private Thread senderThread;
    private volatile boolean running = true;

    public GroupCommunication(String id, String configFileName, Consumer<Message> deliverCallback) {
        this.id = id;
        this.deliverCallback = deliverCallback;
        loadConfig(configFileName);

        InetSocketAddress addr = peers.get(id);
        if (addr == null)
            throw new IllegalArgumentException("ID not found in config: " + id);
        this.listenPort = addr.getPort();
    }

    /**
     * Reads configuration file and stores the IDs, IPs and ports in memory
     * 
     * @param configFileName the name of the file where the IPs and ports are
     * @throws IOException when the file does not exist
     */
    private void loadConfig(String configFileName) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(configFileName))) {
            String line;
            int id = 0;
            while ((line = reader.readLine()) != null) {
                String parts[] = line.split(CONFIG_DIVIDER);
                if (parts.length != 2)
                    throw new IllegalArgumentException("Bad config line: " + line);
                String ip = parts[0];
                int port = Integer.parseInt(parts[1]);
                peers.put(String.valueOf(id), new InetSocketAddress(ip, port));
                id++;
            }
        }
    }

    private void startListener() {
        listenerThread = new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(listenPort)) {
                System.out.println("[" + id + "] listening to port: " + listenPort);
                while (running) {
                    Socket socket = serverSocket.accept();
                    String peerId = identifyPeer(socket);
                    peerSockets.put(peerId, socket);
                    ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                    // Each peer gets its own reader thread
                    new Thread(() -> readMessages(peerId, in)).start();
                }
            } catch (IOException e) {
                if (running)
                    e.printStackTrace();
            }
        });
        listenerThread.start();
    }

    private String identifyPeer(Socket socket) {
        InetSocketAddress remoteAddr = (InetSocketAddress) socket.getRemoteSocketAddress();
        for (Map.Entry<String, InetSocketAddress> entry : peers.entrySet()) {
            if (entry.getValue().getAddress().equals(remoteAddr.getAddress())
                    && entry.getValue().getPort() == remoteAddr.getPort()) {
                return entry.getKey();
            }
        }
        throw new IllegalStateException("Unknown peer connected: " + remoteAddr);
    }

    private void handleIncoming(Socket socket) {
        try (ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {
            Object obj = in.readObject();
            if (obj instanceof Message msg) {
                deliverCallback.accept(msg);
            }
        } catch (Exception e) {
            System.err.println("[" + id + "] Error receiving: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }

    /**
     * Unicast message to one peer.
     */
    public void send(String toNodeId, Message msg) {
        InetSocketAddress dest = peers.get(toNodeId);
        if (dest == null)
            throw new IllegalArgumentException("Unknown peer: " + toNodeId);

        senderPool.submit(() -> {
            try (Socket socket = new Socket(dest.getAddress(), dest.getPort());
                    ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream())) {
                out.writeObject(msg);
                out.flush();
            } catch (IOException e) {
                System.err.println("[" + id + "] Error sending to " + toNodeId + ": " + e.getMessage());
            }
        });
    }

    /**
     * Broadcast to all peers except self.
     */
    public void broadcast(Message msg) {
        for (String peerId : peers.keySet()) {
            if (peerId.equals(id))
                continue;
            send(peerId, msg);
        }
    }

    @Override
    public void close() {
        running = false;
        listenerPool.shutdownNow();
        senderPool.shutdownNow();
    }
}