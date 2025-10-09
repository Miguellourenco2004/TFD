package urb;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import comm.GroupCommunication;
import entities.Message;

public class UniformReliableBroadcast {

    private final String id;
    private final GroupCommunication gp;

    // TODO: both need to be changed to Message
    private final Set<String> delivered = ConcurrentHashMap.newKeySet();
    private final Set<String> seen = ConcurrentHashMap.newKeySet();

    public UniformReliableBroadcast(String id, GroupCommunication gp) {
        this.id = id;
        this.gp = gp;
    }

    public void urbBroadcast(String content) {
        gp.sendToAll(content);
        seen.add(content);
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

}