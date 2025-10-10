package urb;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import comm.GroupCommunication;
import entities.Message;

public class UniformReliableBroadcast {

    private final String id;
    private final GroupCommunication gp;

    public record MessagePair(String authorId, String MessageId) { }

    private final Set<MessagePair> seen = ConcurrentHashMap.newKeySet();

    public UniformReliableBroadcast(String id, GroupCommunication gp) {
        this.id = id;
        this.gp = gp;

        gp.setListener(this::deliver);
    }

    public void urbBroadcast(Message msg) {
        var mp = new MessagePair(""+msg.sender, ""+msg.messageId);
        seen.add(mp);
        gp.sendToAll(msg);
    }

    public void deliver(Message msg) {
        var mp = new MessagePair(""+msg.sender, ""+msg.messageId);
        if (!seen.contains(new MessagePair(""+msg.sender, ""+msg.messageId))) {
            seen.add(mp);
            // TBD: wrap this in an echo type or not
            gp.sendToAll(msg);

            // TODO: need to deliver instead of printing
            System.out.println("[URB delivered] -> " + msg.toString());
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
}
