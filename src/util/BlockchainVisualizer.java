package util;

import java.io.FileWriter;
import java.io.IOException;
import entities.Block;
import streamlet.Blockchain;

public class BlockchainVisualizer {

    public static void exportDot(Blockchain blockchain, String filename) {
        try (FileWriter fw = new FileWriter(filename)) {
            fw.write("digraph Blockchain {\n");
            fw.write("  rankdir=LR;\n");
            fw.write("  node [shape=box fontname=\"Courier\"];\n\n");

            for (Block block : blockchain.toList()) {
                String id = block.hash().substring(0, 6);
                fw.write("  \"" + id + "\" [label=\""
                        + "Hash: " + id + "\\n"
                        + "Length: " + block.getLength() + "\\n"
                        + "Epoch: " + block.getEpoch()
                        + "\"];\n");

                if (block.getParentHash() != null) {
                    String parent = block.getParentHash().substring(0, 6);
                    fw.write("  \"" + parent + "\" -> \"" + id + "\";\n");
                }
            }

            fw.write("}\n");
            // TODO: DEBUG
            // System.out.println("Exported blockchain graph to " + filename);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
