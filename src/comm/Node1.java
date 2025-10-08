package comm;

import comm.GroupCommunication;
import java.io.IOException;

public class Node1 {
    public static void main(String[] args) throws IOException {
        GroupCommunication node = new GroupCommunication("1", "src/comm/config.txt");
        System.out.println("Node 1 running. Type messages to send:");

        // Lê do console e envia para todos os peers
        node.runConsole();
    }
}
