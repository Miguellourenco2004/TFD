package streamlet;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import entities.Block;

public class Blockchain {

    public Blockchain(Block genesisBlock, int consensusThreshold) {
        this.finalizedHead = genesisBlock;
        this.consensusThreshold = consensusThreshold;
        // TBD: Do we need to put the genesis? We never search for it either way
        // this.blocks.put(genesis.getId(), genesis);
    }

    private class BlockWrapper {
        final Block block;
        private int nVotes = 1;
        private boolean notarized = false;

        public BlockWrapper(Block block) {
            this.block = block;
        }

        synchronized void vote() {
            if (++nVotes == consensusThreshold) {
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

        Optional<BlockWrapper> getParent() {
            return Optional.ofNullable(blocks.get(block.getParentHash()));
        }
    }

    private final Map<String, BlockWrapper> blocks = new HashMap<>();
    private Block finalizedHead;
    private final int consensusThreshold;


    public void addBlock(Block block) {
        BlockWrapper bw = new BlockWrapper(block);
        blocks.put(block.hash(), bw);
    }

    public synchronized void vote(Block block) {
        // TBD: Do we assume that if a block is notarized,
        //      the whole chain is?
        String hash = block.hash();
        if (longestNotarized().contains(hash)) {
            blocks.get(hash).vote();
        }
    }

    private List<Block> longestNotarized() {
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
        Optional<BlockWrapper> b2 = b3.getParent();
        if (b2.isEmpty() || !b2.get().isNotarized()) {
            return;
        }

        Optional<BlockWrapper> b1 = b2.get().getParent();
        if (b1.isEmpty() || !b1.get().isNotarized()) {
            return;
        }
        
        finalizedHead = b1.get().block;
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
            if (current.hash().equals(ancestor.hash())) return true;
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



        Block finalized = getFinalizedBlock();
        if (finalized.hash().equals(block.hash())) {
            return false;
        }


        List<Block> longestBlocks =longestNotarized();
        if (longestBlocks.isEmpty()) {
            return false;
        }


        boolean extendsLongest = longestBlocks.stream()
                .anyMatch(top -> isAncestor(parent, top));


        return extendsLongest;
    }



}
