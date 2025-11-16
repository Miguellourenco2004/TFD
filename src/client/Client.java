package client;

import java.util.Scanner;

public class Client {

	private static Handler handler;

	public static void main(String[] args) {

		String hostname = "127.0.0.1";
		int port = 8000;
		
		if (args.length > 0) {
			String[] server = args[0].split(":");
			hostname = server[0];
			if (server.length > 1) {
				port = Integer.parseInt(server[1]);
			}
		}

		System.out.println("Servidor: " + hostname + ":" + port);
		handler = new Handler(hostname, port);
		Scanner scanner = new Scanner(System.in);

		System.out.println("streamlet > ");
		while (scanner.hasNextLine()) {
			String line = scanner.nextLine();
			call(line);
			System.out.println("streamlet > ");
		}

		scanner.close();
	}

	private static void call(String command) {
		if (command == null || command.isBlank()) return;

		String[] parts = command.trim().split("\\s+", 2);
		String cmd = parts[0].toLowerCase();
		String args = parts.length > 1 ? parts[1] : "";

		switch (cmd) {
			case "get":
				System.out.println(handler.get());
				break;
			case "put":
				if (args == "") {
					commands();
					break;
				}
				if (!handler.put(args)) {
					System.out.println("Transaction failed");
				}
				break;
			case "help":
				commands();
				break;
			case "exit":
				System.exit(0);
				break;
			default:
				System.out.println("Unknown command: " + cmd);
		}
	}

	private static void commands() {
		System.out.println("Commands: get, put <ammount>, help, exit");
	}
}
