package entities;

import java.util.ArrayList;
import java.util.List;

import util.HashUtils;

public class Block {

    private final String id;
    private final String parentId;
    private final List<Transaction> transactions;
    private final List<Block> children;
    private final int epoch;
    private final int length;
    private boolean notarized;
    private boolean finalized;

    public Block(String parentId, List<Transaction> transactions, int epoch, int length) {
        this.parentId = parentId;
        this.transactions = transactions;
        this.epoch = epoch;
        this.length = length;
        this.children = new ArrayList<>();
        this.notarized = false;
        this.finalized = false;

        // This is for making the ID (based on Hashed Block)
        StringBuilder sb = new StringBuilder();
        sb.append(parentId == null ? "null" : parentId);
        sb.append(epoch);
        for (Transaction tx : transactions) {
            sb.append(tx.toString());
        }
        this.id = HashUtils.sha1(sb.toString());
    }

    public String getId() {
        return id;
    }

    public String getParentId() {
        return parentId;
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

    public List<Block> getChildren() {
        return children;
    }

    public boolean isNotarized() {
        return notarized;
    }

    public void setNotarized(boolean notarized) {
        this.notarized = notarized;
    }

    public boolean isFinalized() {
        return finalized;
    }

    public void setFinalized(boolean finalized) {
        this.finalized = finalized;
    }

    public void addChild(Block child) {
        children.add(child);
    }

    @Override
    public String toString() {
        return String.format("Block{id=%s, epoch=%d, notarized=%b, finalized=%b}", id, epoch, notarized, finalized);
    }
}