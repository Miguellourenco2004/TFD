package streamlet;

public class Streamlet {
    private static int n;
    private static int delta;
    private static int id;

    public static void main(String[] args) {
        try {
            n = Integer.parseInt(args[0]);
            delta = Integer.parseInt(args[1]);
            id = Integer.parseInt(args[2]);
        } catch (ArrayIndexOutOfBoundsException e) {
            System.err.println("Usage.");
            System.exit(1);
        }

        // TODO: Create node according to the new constructor
        // Node node = new Node(id, n, new RoundRobinLeaderSelector());

        while (true) {
            long startTime = System.nanoTime();
            node.startRound();
            thread.sleep(2e3-(System.nanoTime()-startTime)*1e3);
        } 
    }

    
}
