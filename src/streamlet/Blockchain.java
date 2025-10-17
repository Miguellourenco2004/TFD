package streamlet;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import entities.Block;

public class Blockchain {

    private class BlockWrapper {
        Block block;
        int nVotes;
        boolean notarized;
    }

    private final Map<String, Block> blocks;
    private Block head;

    public Blockchain(Block genesis) {
        this.genesis = genesis;
        this.blocks = new HashMap<>();
        this.blocks.put(genesis.getId(), genesis);
        this.heads = new HashSet<>();
        this.heads.add(genesis.getId());
    }

    public boolean addBlock(Block block) {
        Block parent = blocks.get(block.getParentId());
        if (parent == null) {
            System.out.println("Parent not found for block " + block.getId());
            return false;
        }
        parent.addChild(block);
        blocks.put(block.getId(), block);

        heads.remove(parent.getId());
        heads.add(block.getId());
        return true;
    }

    public void markNotarized(String blockId) {
        Block block = blocks.get(blockId);
        if (block != null) {
            block.setNotarized(true);
            tryFinalize(block);
        }
    }

    public void tryFinalize(Block b3) {
        Block b2 = blocks.get(b3.getParentId());
        if (b2 == null || !b2.isNotarized()) {
            return;
        }

        Block b1 = blocks.get(b2.getParentId());
        if (b1 == null || !b1.isNotarized()) {
            return;
        }

        b1.setFinalized(true);
        finalizedBlock = b1;
    }

    public Block getBlock(String id) {
        return blocks.get(id);
    }

    public Block getFinalizedBlock() {
        return finalizedBlock;
    }

    public void printBlockchain() {
        System.out.println("Blockchain:");
        for (Block b : blocks.values()) {
            System.out.println(" " + b);
        }
    }

    public Block getLongestNotarizedChainHead() {
        Block root = finalizedBlock != null ? finalizedBlock : genesis;
        Block best = root;
        int bestLength = 0;

        for (Block b : blocks.values()) {
            if (!b.isNotarized())
                continue;

            if (!isDescendantOf(b, root))
                continue;

            int length = getChainLengthSince(b, root);
            // Returns the first longest notarized branch
            if (length > bestLength) {
                best = b;
                bestLength = length;
            }
        }

        return best;
    }

    private boolean isDescendantOf(Block block, Block ancestor) {
        Block current = block;
        while (current != null) {
            if (current.getId().equals(ancestor.getId()))
                return true;
            current = blocks.get(current.getParentId());
        }
        return false;
    }

    private int getChainLengthSince(Block block, Block ancestor) {
        int length = 0;
        Block current = block;
        while (current != null && !current.getId().equals(ancestor.getId())) {
            length++;
            current = blocks.get(current.getParentId());
        }
        return length;
    }
}
