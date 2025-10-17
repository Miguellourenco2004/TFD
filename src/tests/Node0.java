package tests;

import streamlet.Node;
import streamlet.interfaces.LeaderSelectorStrategy;
import urb.UniformReliableBroadcast;
import comm.GroupCommunication;
import entities.Transaction;

public class Node0 {

    public static void main(String[] args) throws Exception {
        int numNodes = 3;
        int numRounds = 1;

        GroupCommunication gc = new GroupCommunication("0", "src/comm/config.txt");
        UniformReliableBroadcast urb = new UniformReliableBroadcast("0", gc);

        // Leader strategy round-robin
        LeaderSelectorStrategy strategy = (round, n) -> 0;

        Node node = new Node(0, numNodes, strategy, urb);

        // Add some transactions
        node.addTransaction(new Transaction(0, 1, 1, "TX0-A"));
        node.addTransaction(new Transaction(0, 2, 2, "TX0-B"));

        System.out.println("[Node 0] Running...");

        Thread.sleep(3000);
        for (int r = 0; r < numRounds; r++) {
            node.startRound();
            Thread.sleep(500); // small delay to simulate message delivery
        }

        System.out.println("[Node 0] Head: " + node.getHeadHash());
    }
}
