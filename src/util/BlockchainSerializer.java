package util;

import java.io.FileWriter;
import java.io.IOException;
import entities.Block;
import streamlet.Blockchain;

public class BlockchainSerializer {

    public static void save(Blockchain blockchain, String filename) {
        try (FileWriter fw = new FileWriter(filename)) {
            fw.write(toJson(blockchain));
            // TODO: Debug
            // System.out.println("Saved blockchain to " + filename);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String toJson(Blockchain blockchain) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"blocks\": [\n");

        int i = 0;
        for (Block block : blockchain.toList()) {
            sb.append("    {\n");
            sb.append("      \"hash\": \"").append(block.hash()).append("\",\n");
            sb.append("      \"parent\": \"").append(block.getParentHash()).append("\",\n");
            sb.append("      \"epoch\": ").append(block.getEpoch()).append(",\n");
            sb.append("      \"length\": ").append(block.getLength()).append("\n");
            sb.append("    }");

            if (i < blockchain.toList().size() - 1)
                sb.append(",");

            sb.append("\n");
            i++;
        }

        sb.append("  ]\n");
        sb.append("}\n");
        return sb.toString();
    }
}
