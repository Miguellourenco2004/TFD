package comm;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;

public class GroupCommunication {

    private static final String CONFIG_DIVIDER = ":";

    private final String id;
    private final int listenPort;
    private final Map<String, InetSocketAddress> peers = new HashMap<>();

    public GroupCommunication(String id, String configFileName) throws IOException {
        this.id = id;
        try {
            loadConfig(configFileName);
        } catch (IOException e) {
            System.out.println("File not found: " + configFileName);
        }

        /* Checks if own ID is present in config file */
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
}