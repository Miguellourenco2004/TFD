package tests;

import streamlet.Node;
import streamlet.interfaces.LeaderSelectorStrategy;
import urb.UniformReliableBroadcast;
import comm.GroupCommunication;
import entities.Transaction;

public class Node2 {

    public static void main(String[] args) throws Exception {
        int numNodes = 3;
        int numRounds = 1;

        GroupCommunication gc = new GroupCommunication("2", "src/comm/config.txt");
        UniformReliableBroadcast urb = new UniformReliableBroadcast("2", gc);

        LeaderSelectorStrategy strategy = (round, n) ->0 ;

        Node node = new Node(2, numNodes, strategy, urb);

        node.addTransaction(new Transaction(2, 0, 1, "TX2-A"));
        node.addTransaction(new Transaction(2, 1, 2, "TX2-B"));

        System.out.println("[Node 2] Running...");

        Thread.sleep(3000);
        for (int r = 0; r < numRounds; r++) {
            node.startRound();
            Thread.sleep(500);
        }

        System.out.println("[Node 2] Head: " + node.getHeadHash());
    }
}
