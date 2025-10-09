package entities;

import java.util.Collections;
import java.util.List;

import util.HashUtils;

public class BlockFactory {

    // Because i am using SHA-1
    private static final int HASH_SIZE = 20;

    /**
     * Creates a genesis block with every parameter as 0
     * 
     * @return a genesis block with every parameter as 0
     */
    public static Block createGenesisBlock() {

        // TODO: Don't like this random value need a better way
        byte[] zeroHash = new byte[HASH_SIZE];

        return new Block(zeroHash, 0, 0, Collections.emptyList());
    }

    /**
     * Creates a Vote Block with the Transaction field empty
     * 
     * @param parent the parent block.
     * @param epoch  the epoch number at which the block was generated
     * @param length the number of the block in the proposer blockchain
     * @return the vote block
     */
    public static Block createVoteBlock(Block parent, int epoch, int length) {
        byte[] parentHash = HashUtils.computeHash(parent);

        if (parentHash != null) {
            return new Block(parentHash, epoch, length, Collections.emptyList());
        }

        return null;
    }

    /**
     * Creates a Propose Block
     * 
     * @param parent       the parent block.
     * @param epoch        the epoch number at which the block was generated
     * @param length       the number of the block in the proposer blockchain
     * @param transactions a list of transactions to be in the block
     * @return the propose block
     */
    public static Block createProposeBlock(Block parent, int epoch, int length, List<Transaction> transactions) {
        byte[] parentHash = HashUtils.computeHash(parent);

        if (parentHash != null) {
            return new Block(parentHash, epoch, length, transactions);
        }

        return null;
    }

}
