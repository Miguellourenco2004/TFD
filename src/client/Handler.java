package client;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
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

        try (Socket socket = new Socket(server.getHostName(), server.getPort())) {
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            // send request put
            Request req = Request.put(ammount);
            out.writeObject(req);

            Object response = in.readObject();
            if (response instanceof Boolean b) {
                return b;
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }

        // TODO: Send request to server
        return false;
    }

    public List<Block> get() {
        try (Socket socket = new Socket(server.getHostName(), server.getPort())) {

            socket.setSoTimeout(2000);

            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            // send Get
            out.writeObject(Request.get());

            out.flush();

            Object response = in.readObject();
            if (response instanceof List<?> list) {
                List<Block> blocks = new ArrayList<>();
                for (Object o : list) {
                    if (o instanceof Block) {
                        blocks.add((Block) o);
                    }
                }
                return blocks;
            }

        } catch (Exception e) {
            System.err.println("ERROR on send GET: " + e.getMessage());
        }
        // TODO: Send request to server
        return new ArrayList<Block>();
    }
}
