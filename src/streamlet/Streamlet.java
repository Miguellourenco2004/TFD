package streamlet;

import java.io.IOException;
import java.util.Date;

import comm.GroupCommunication;
import streamlet.interfaces.LeaderSelectorStrategy;
import urb.UniformReliableBroadcast;

public class Streamlet {

    private static int n;
    private static int delta;
    private static int id;

    public static void main(String[] args) {
        if (args.length < 4) {
            System.err.println("Usage: java Streamlet <numNodes> <delta> <nodeId> <startTime>");
            System.exit(1);
        }

        n = Integer.parseInt(args[0]);
        delta = Integer.parseInt(args[1]);
        id = Integer.parseInt(args[2]);
        long startTime = Long.parseLong(args[3]);

        System.out.printf("Starting node %d of %d with delta %d%n", id, n, delta);

        LeaderSelectorStrategy strategy = new EpochHashLeaderSelector();
        GroupCommunication gp = null;

        try {
            gp = new GroupCommunication(String.valueOf(id), "src/comm/config.txt");
        } catch (IOException e) {
            System.err.println("GroupCommunication config file not found: src/comm/config.txt");
            System.exit(1);
        }

        UniformReliableBroadcast urb = new UniformReliableBroadcast(String.valueOf(id), gp);
        Node node = new Node(id, n, strategy, urb, delta);

        // long startTime = System.currentTimeMillis() + 10000; // start in 10 seconds
        System.out.println("Node " + id + " waiting to start at: " + new Date(startTime));

        while (System.currentTimeMillis() < startTime) {
            try {
                Thread.sleep(200); // avoid busy-wait
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Node " + id + " interrupted before start");
                return;
            }
        }

        System.out.println("Node " + id + " starting now at: " + new Date());

        Thread nodeThread = new Thread(() -> {
            while (true) {
                try {
                    node.generateRandomTransactions(10);
                    node.startRound();
                    Thread.sleep(2 * delta * 1000);
                } catch (InterruptedException e) {
                    System.out.println("Node " + id + " interrupted, shutting down.");
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, "Node-" + id);

        nodeThread.start();

        try {
            nodeThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void countdownStartup(int countdownSeconds) {
        System.out.println("System starting in:");
        for (int i = countdownSeconds; i > 0; i--) {
            System.out.println(i);
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Startup interrupted");
                return;
            }
        }
        System.out.println("System started");
    }
}
