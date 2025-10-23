package entities;

import java.io.Serializable;
import java.util.List;

import util.HashUtils;

public class Block implements Serializable {
    private final String parentHash;
    private final List<Transaction> transactions;
    private final int epoch;
    private int length;

    public Block(String parentHash, List<Transaction> transactions, int epoch, int length) {
        this.parentHash = parentHash;
        this.transactions = transactions;
        this.epoch = epoch;
        this.length = length;
    }

    /**
     * Hashes the block with SHA-1 and returns it
     * 
     * @return the SHA-1 hash of the block
     */
    public String hash() {
        StringBuilder sb = new StringBuilder();
        sb.append(parentHash == null ? "null" : parentHash);
        sb.append(epoch);
        sb.append(length);
        for (Transaction tx : transactions) {
            sb.append(tx.toString());
        }
        return HashUtils.sha1(sb.toString());
    }

    /**
     * The hash of the parent block
     * 
     * @return the hash of the parent block
     */
    public String getParentHash() {
        return parentHash;
    }

    /**
     * The transactions in the block
     * 
     * @return the transactions in the block
     */
    public List<Transaction> getTransactions() {
        return transactions;
    }

    /**
     * The epoch of the block
     * 
     * @return the epoch of the block
     */
    public int getEpoch() {
        return epoch;
    }

    /**
     * The length of the block
     * 
     * @return the length of the block
     */
    public int getLength() {
        return length;
    }

    @Override
    public String toString() {
        // TODO: This is missing attributes
        return String.format("Block{parentHash=%s, epoch=%d}", parentHash, epoch);
    }
}
