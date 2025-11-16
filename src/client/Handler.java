package client;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;

import entities.Block;

/**
 * Handler
 */
public class Handler {
	InetSocketAddress server;

	public Handler(String hostname, int port) {
		this.server = new InetSocketAddress(hostname, port);

	}

	public boolean put(String ammount) {
		// TODO: Send request to server
		return true;
	}

	public List<Block> get() {
		// TODO: Send request to server
		return new ArrayList<Block>();
	}
}
