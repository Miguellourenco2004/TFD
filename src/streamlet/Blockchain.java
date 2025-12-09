package streamlet;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import entities.Block;

public class Blockchain {

    public Blockchain(Block genesisBlock, int consensusThreshold) {
        this.finalizedHead = genesisBlock;
        this.consensusThreshold = consensusThreshold;
        addGenesis(genesisBlock);
    }

    private void addGenesis(Block genesisBlock) {
        BlockWrapper bw = new BlockWrapper(genesisBlock);
        bw.notarize();
        this.blocks.put(genesisBlock.hash(), bw);
    }

    private class BlockWrapper {
        final Block block;
        private int nVotes = 1;
        private boolean notarized = false;

        public BlockWrapper(Block block) {
            this.block = block;
        }

        // FIX: Add proper concurrency

        synchronized void vote() {
            if (++nVotes >= consensusThreshold) {
                notarize();
                tryFinalize(this);
            }
        }

        void notarize() {
            notarized = true;
        }

        boolean isNotarized() {
            return notarized;
        }

        BlockWrapper getParent() {
            return blocks.get(block.getParentHash());
        }

        @Override
        public String toString() {
            return "Block " + block.hash() + "| votes = " + nVotes;
        }
    }

    private final Map<String, BlockWrapper> blocks = new HashMap<>();
    private Block finalizedHead;
    private final int consensusThreshold;

    public void addBlock(Block block) {
        BlockWrapper bw = new BlockWrapper(block);
        blocks.put(block.hash(), bw);
    }

    public void addSyncedBlock(Block block) {
        if (blocks.containsKey(block.hash())) {
            return;
        }
        BlockWrapper bw = new BlockWrapper(block);
        bw.notarize();
        blocks.put(block.hash(), bw);
    }

    public synchronized void vote(Block block) {
        // TBD: Do we assume that if a block is notarized,
        // the whole chain is?
        String hash = block.hash();
        BlockWrapper parentBw = blocks.get(block.getParentHash());
        if (parentBw == null || !longestNotarized().contains(parentBw.block)) {
			return;
        }
		BlockWrapper bw = blocks.get(hash);
		if (bw != null) {
            blocks.get(hash).vote();
		}

    }

    public List<Block> longestNotarized() {
        return blocks.values().stream()
                .filter(bw -> bw.notarized)
                .map(bw -> bw.block)
                .collect(Collectors.groupingBy(Block::getLength))
                .entrySet().stream()
                .max(Map.Entry.comparingByKey())
                .map(Map.Entry::getValue)
                .orElse(Collections.emptyList());
    }

    public void tryFinalize(BlockWrapper b3) {
        BlockWrapper b2 = b3.getParent();
        if (b2 == null || !b2.isNotarized()) {
            return;
        }

        BlockWrapper b1 = b2.getParent();
        if (b1 == null || !b1.isNotarized()) {
            return;
        }

        finalizedHead = b1.block;
    }

    public Block getBlock(String id) {
        BlockWrapper bw = blocks.get(id);
        return bw == null ? null : bw.block;
    }

    public Block getFinalizedBlock() {
        return finalizedHead;
    }

    public void printBlockchain() {
        System.out.println("Blockchain:");
        printChain(finalizedHead);
    }

    private void printChain(Block block) {
        if (block.getParentHash() == null) {
            System.out.println("Genesis");
            return;
        }

        // TBD: We can switch these two lines depending on
        // what we want to be printed last.
        printChain(blocks.get(block.getParentHash()).block);
        System.out.println(block.toString());
    }

    public boolean isAncestor(Block ancestor, Block descendant) {
        Block current = descendant;
        while (current != null) {
            if (current.hash().equals(ancestor.hash()))
                return true;
            current = getBlock(current.getParentHash());
        }
        return false;
    }

    public boolean shouldVote(Block block) {

        String parentHash = block.getParentHash();
        Block parent = getBlock(parentHash);

        if (parent == null) {
            return false;
        }

        List<Block> longestBlocks = longestNotarized();
        if (longestBlocks.isEmpty()) {
            return false;
        }

        boolean extendsLongest = longestBlocks.stream()
                .anyMatch(top -> isAncestor(parent, top));

        return extendsLongest;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        Iterator<BlockWrapper> it = blocks.values().iterator();
        while (it.hasNext()) {
            BlockWrapper bw = it.next();
            sb.append(bw.toString()).append("\n");
        }

        return sb.toString();
    }

    public List<Block> getFinalizedChain() {
        List<Block> chain = new java.util.ArrayList<>();

        Block current = finalizedHead;

        while (current != null) {
            chain.add(current);
            current = getBlock(current.getParentHash());
        }

        Collections.reverse(chain);
        return chain;
    }

    public List<Block> toList() {
        return blocks.values()
                .stream()
                .map(bw -> bw.block)
                .collect(Collectors.toList());
    }
}
