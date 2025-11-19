package client;

import java.util.List;
import java.util.Scanner;

import entities.Block;

public class Client {

    private static Handler handler;

    public static void main(String[] args) {

        String hostname = "127.0.0.1";
        int port = 7001;

        if (args.length > 0) {
            String[] server = args[0].split(":");
            hostname = server[0];
            port = Integer.parseInt(server[1]);
        }

        handler = new Handler(hostname, port);

        System.out.println("Connected to server " + hostname + ":" + port);

        Scanner scanner = new Scanner(System.in);

        commands();

        while (true) {

            System.out.print("> ");
            String line = scanner.nextLine().trim();

            if (line.isEmpty())
                continue;

            String[] parts = line.split(" ");
            String cmd = parts[0].toLowerCase();

            switch (cmd) {

                case "put":
                    if (parts.length < 2) {
                        System.out.println("Usage: put <amount>");
                        break;
                    }
                    String amount = parts[1];
                    boolean ok = handler.put(amount);

                    if (ok)
                        System.out.println("[OK] Transaction submitted!");
                    else
                        System.out.println("[ERROR] Failed to submit transaction.");

                    break;

                case "get":
                    List<Block> blocks = handler.get();

                    if (blocks.isEmpty()) {
                        System.out.println("No blocks received.");
                    } else {
                        System.out.println("=== BLOCK(S) RECEIVED ===");
                        for (Block b : blocks) {
                            System.out.println(b);
                        }
                        System.out.println("=========================");
                    }
                    break;

                case "help":
                    commands();
                    break;

                case "exit":
                    System.out.println("Exiting...");
                    System.exit(0);
                    break;

                default:
                    System.out.println("Unknown command: " + cmd);
            }
        }
    }

    private static void commands() {
        System.out.println("Available commands:");
        System.out.println("  get                 -> fetch the blockchain");
        System.out.println("  put <amount>        -> submit a transaction");
        System.out.println("  help                -> show available commands");
        System.out.println("  exit                -> exit the client");
    }
}
