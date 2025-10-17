package tests;

import streamlet.Node;
import streamlet.interfaces.LeaderSelectorStrategy;
import urb.UniformReliableBroadcast;
import comm.GroupCommunication;
import entities.Transaction;

public class Node1 {

    public static void main(String[] args) throws Exception {
        int numNodes = 3;
        int numRounds = 1;

        GroupCommunication gc = new GroupCommunication("1", "src/comm/config.txt");
        UniformReliableBroadcast urb = new UniformReliableBroadcast("1", gc);

        LeaderSelectorStrategy strategy = (round, n) -> 0;

        Node node = new Node(1, numNodes, strategy, urb);

        node.addTransaction(new Transaction(1, 0, 1, "TX1-A"));
        node.addTransaction(new Transaction(1, 2, 2, "TX1-B"));

        System.out.println("[Node 1] Running...");

        Thread.sleep(3000);
        for (int r = 0; r < numRounds; r++) {
            node.startRound();
            Thread.sleep(500);
        }

        System.out.println("[Node 1] Head: " + node.getHeadHash());
    }
}
