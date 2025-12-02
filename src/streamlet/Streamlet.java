package streamlet;

import java.io.IOException;
import java.util.Date;

import comm.GroupCommunication;
import streamlet.interfaces.LeaderSelectorStrategy;
import urb.UniformReliableBroadcast;

/**
 * Main function of the Streamlet protocol
 */
public class Streamlet {

    private static int n;
    private static int delta;
    private static int id;

    public static void main(String[] args) {
        if (args.length < 6) {
            System.err.println("Usage: java Streamlet <numNodes> <delta> <nodeId> <startTime> <confusionStart> <confusionDuration>");
            System.exit(1);
        }

        n = Integer.parseInt(args[0]);
        delta = Integer.parseInt(args[1]);
        id = Integer.parseInt(args[2]);
        long startTime = Long.parseLong(args[3]);
        int confusionStart = Integer.parseInt(args[4]);
        int confusionDuration = Integer.parseInt(args[5]);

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


        Node node = new Node(id, n, strategy, urb, delta, confusionStart, confusionDuration,startTime);

        System.out.println("Node " + id + " waiting to start at: " + new Date(startTime));


        while (System.currentTimeMillis() < startTime) {
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Node " + id + " interrupted before start");
                return;
            }
        }

        System.out.println("Node " + id + " starting/resuming now at: " + new Date());

        // Recovery de Épocas


        long epochDuration = 2L * delta * 1000;
        long now = System.currentTimeMillis();
        long timeSinceStart = now - startTime;

        if (timeSinceStart > 0) {
            // ACalcular a época atual baseada no tempo decorrido

            int expectedEpoch = (int) (timeSinceStart / epochDuration) + 1;

            // Se a época temporal for maior que a época recuperada da blockchain, avançamos

            if (expectedEpoch > node.getEpoch()) {
                System.out.printf("Time Sync: Node epoch %d is behind time. Jumping to epoch %d%n",
                        node.getEpoch(), expectedEpoch);
                node.setEpoch(expectedEpoch);
            }


            // Calculamos quanto tempo já passou na época atual e quanto falta para a próxima
            long timeIntoCurrentEpoch = timeSinceStart % epochDuration;
            long timeToWait = epochDuration - timeIntoCurrentEpoch;

            System.out.printf("Clock Sync: Waiting %d ms to align with next epoch boundary...%n", timeToWait);

            try {
                Thread.sleep(timeToWait);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Interrupted during clock sync");
                return;
            }
        }


        System.out.println("Node " + id + " entering main loop at epoch " + node.getEpoch());

        // Creates a Thread for the node
        Thread nodeThread = new Thread(() -> {
            while (true) {
                try {

                    node.generateRandomTransactions(10);
                    node.startRound();

                    // Espera pela duração da época agora já estamos alinhados
                    Thread.sleep(epochDuration);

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

    /**
     * Prints a countdown of a given amount of seconds in the console
     * * @param countdownSeconds amount of seconds to be printed
     */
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