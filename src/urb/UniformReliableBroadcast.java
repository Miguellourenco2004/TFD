package urb;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import comm.GroupCommunication;
import entities.Message;

/**
 * This class implements an URB protocol on top of a Best Effort Broadcast
 */
public class UniformReliableBroadcast {

    public record MessagePair(String authorId, String messageId) {
    }

    private final String id;
    private final GroupCommunication gp;
    private final Set<MessagePair> seen = ConcurrentHashMap.newKeySet();
    private UrbListener listener;

    /**
     * Constructor
     * 
     * @param id the id of the node using this protocol
     * @param gp
     */
    public UniformReliableBroadcast(String id, GroupCommunication gp) {
        this.id = id;
        this.gp = gp;

        // URB will receive messages from GroupCommunication
        gp.setListener(this::deliver);

    }

    /**
     * Sets listener for this class
     * 
     * @param listener the listener
     */
    public void setListener(UrbListener listener) {
        this.listener = listener;
    }

    /**
     * URB_Broadcasts a given message
     * 
     * @param msg the message to be broadcasted
     */
    public void urbBroadcast(Message msg) {
        var mp = new MessagePair("" + msg.sender, "" + msg.messageId);
        seen.add(mp);
        gp.sendToAll(msg);
    }

    /**
     * URB_Delivers a given message
     * 
     * @param msg the message to be delivered
     */
    public void deliver(Message msg) {
        var mp = new MessagePair("" + msg.sender, "" + msg.messageId);

        if (!seen.contains(mp)) {
            seen.add(mp);

            gp.sendToAll(msg);

            if (listener != null) {
                listener.onDeliver(msg);
            }

            // System.out.println("[URB delivered] -> " + msg.toString());
        }
    }

    public void runConsole() throws IOException {
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
        String line;
        System.out.println("Type messages to send to all peers:");
        while ((line = console.readLine()) != null) {
            Message msg = Message.test(line, 1, 2);
            urbBroadcast(msg);
        }
    }

    public GroupCommunication getGroup() {
        return gp;
    }


}
