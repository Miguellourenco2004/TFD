package urb;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import comm.GroupCommunication;

public class UniformReliableBroadcast {

    private final String id;
    private final GroupCommunication gp;

    // TODO: both need to be changed to Message
    private final Set<String> delivered = ConcurrentHashMap.newKeySet();
    private final Set<String> seen = ConcurrentHashMap.newKeySet();

    public UniformReliableBroadcast(String id, GroupCommunication gp) {
        this.id = id;
        this.gp = gp;

        gp.setListener(this::deliver);
    }

    public void urbBroadcast(String content) {
        seen.add(content);
        gp.sendToAll(content);
    }

    public void deliver(String content) {
        if (!seen.contains(content)) {
            seen.add(content);
            gp.sendToAll(content);
        }

        if (!delivered.contains(content)) {
            delivered.add(content);
            // TODO: need to deliver instead of printing
            System.out.println("[URB delivered] -> " + content);
        }
    }

    public void runConsole() throws IOException {
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
        String line;
        System.out.println("Type messages to send to all peers:");
        while ((line = console.readLine()) != null) {
            urbBroadcast(line);
        }
    }

}