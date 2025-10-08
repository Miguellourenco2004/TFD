package comm;

import comm.GroupCommunication;
import java.io.IOException;

public class Node0 {
    public static void main(String[] args) throws IOException {
        GroupCommunication node = new GroupCommunication("0", "src/comm/config.txt");
        System.out.println("Node 0 running. Type messages to send:");

        // Lê do console e envia para todos os peers
        node.sendToAll("messages");
    }
}
