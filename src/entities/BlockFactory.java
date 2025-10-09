package entities;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.List;

public class BlockFactory {

    private static final String HASH_ALGORITHM = "SHA-1";
    private static final int HASH_SIZE = 20;

    /**
     * Creates a genesis block with every parameter as 0
     * 
     * @return a genesis block with every parameter as 0
     */
    public static Block createGenesisBlock() {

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
    public Block createVoteBlock(Block parent, int epoch, int length) {
        byte[] parentHash = computeHash(parent);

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
    public Block createProposeBlock(Block parent, int epoch, int length, List<Transaction> transactions) {
        byte[] parentHash = computeHash(parent);

        if (parentHash != null) {
            return new Block(parentHash, epoch, length, transactions);
        }

        return null;
    }

    /**
     * Computes the hash of a block for the chosen algorithm
     * 
     * @param parent the parent block
     * @return the byte[] of the hash based on specified algorithm
     *         returns null if there was an error
     */
    private byte[] computeHash(Block parent) {

        try {
            MessageDigest md = MessageDigest.getInstance(HASH_ALGORITHM);
            return md.digest(parent.hash());
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            System.out.println("\n!!! ALGORITHM " + HASH_ALGORITHM + " NOT FOUND !!!");
        }

        return null;
    }

}
