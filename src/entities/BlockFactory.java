package entities;

import java.util.Collections;
import java.util.List;

public class BlockFactory {

    /**
     * Creates a genesis block with every parameter as 0
     * 
     * @return a genesis block with every parameter as 0
     */
    public static Block createGenesisBlock() {

        return new Block(null, Collections.emptyList(), 0, 0);
    }

    /**
     * Creates a Vote Block with the Transaction field empty
     * 
     * @param parent the parent block.
     * @param epoch  the epoch number at which the block was generated
     * @param length the number of the block in the proposer blockchain
     * @return the vote block
     */
    public static Block createVoteBlock(String parent, int epoch, int length) {

        if (parent != null) {
            return new Block(parent, Collections.emptyList(), epoch, length);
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
    public static Block createProposeBlock(String parent, List<Transaction> transactions, int epoch, int length) {
        if (parent != null) {
            return new Block(parent, transactions, epoch, length);
        }
        return null;
    }

}
