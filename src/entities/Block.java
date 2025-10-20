package entities;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import streamlet.Blockchain;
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

    public String getParentHash() {
        return parentHash;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public int getEpoch() {
        return epoch;
    }

    public int getLength() {
        return length;
    }

    @Override
    public String toString() {
        // TODO: This is missing attributes
        return String.format("Block{parentHash=%s, epoch=%d}", parentHash, epoch);
    }
}
