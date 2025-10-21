package streamlet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import entities.Block;
import entities.BlockFactory;
import entities.Message;
import entities.Transaction;
import streamlet.interfaces.LeaderSelectorStrategy;
import urb.UniformReliableBroadcast;

public class Node {

    private final int id;
    private int messageCount = 0;
    private final int numNodes;

    // private static final int EPOCH_LEN =Delta*ROUnd*2;
    private final int delta;
    private int epoch;
    private final LeaderSelectorStrategy strategy;
    private final List<Transaction> pendingTransactions = Collections.synchronizedList(new ArrayList<>());
    private final UniformReliableBroadcast urb;

    // Mapping of Hashed Block has a Key and the Block
    private Blockchain blockchain;

    private final Queue<Block> proposeQueue = new ConcurrentLinkedQueue<>();

    public Node(int id, int numNodes, LeaderSelectorStrategy strategy, UniformReliableBroadcast urb, int delta) {
        this.id = id;
        this.epoch = 1;
        this.numNodes = numNodes;
        this.strategy = strategy;
        this.urb = urb;
        this.delta = delta;

        Block genesisBlock = BlockFactory.createGenesisBlock();

        this.blockchain = new Blockchain(genesisBlock, (numNodes / 2) + 1);
        urb.setListener(this::onDeliver);
    }

    /**
     * Checks the ID of the leader in the current round
     * 
     * @return the ID of the leader in the current round
     */
    private int checkLeader() {

        return strategy.showLeaderId(epoch, numNodes);

    }

    /**
     * 
     * Starts a new round by proposing a block if it is leader or voting otherwise
     */
    public void startRound() {
        System.out.println("Blockchain: " + blockchain.toString() + "\n\n");
        int leaderID = checkLeader();
        if (id == leaderID) {
            proposeBlock();
        } else {
            voteBlock();
        }
        epoch++;
    }

    private void proposeBlock() {
        List<Block> possibleParents = blockchain.longestNotarized();
        Block parent = possibleParents.get(0);
        String parentHash = parent.hash(); // hash do bloco finalizado Parenthash or hash ?

        Block block = BlockFactory.createProposeBlock(parentHash, collectTransactions(), epoch, parent.getLength() + 1);

        Message message = Message.propose(block, id, messageCount++);
        urb.urbBroadcast(message);
        blockchain.addBlock(block);
    }

    private List<Transaction> collectTransactions() {
        List<Transaction> transactions;
        synchronized (pendingTransactions) {
            transactions = new ArrayList<Transaction>(pendingTransactions);
            pendingTransactions.clear();
        }
        return transactions;
    }

    private void voteBlock() {
        Block newBlock = getPropose();
        if (newBlock == null)
            return;

        //
        if (blockchain.shouldVote(newBlock)) {
            Message msg = Message.vote(newBlock, id, messageCount++);
            urb.urbBroadcast(msg);
            blockchain.vote(newBlock);
        }
    }

    private void voteBlock(Block block) {
        if (block == null)
            return;

        if (blockchain.shouldVote(block)) {
            // TODO: testing
            System.out.println("Voting on block: " + block.hash());
            Message msg = Message.vote(block, id, messageCount++);
            urb.urbBroadcast(msg);
            blockchain.vote(block);
        }
    }

    /*
     * private Block getPropose() {
     * if (! lastPropose.check()) {
     * conditionalVariable.awaitNanos(1e9*EPOCH_LEN);
     * if (!lastPropose.check()) return null;
     * }
     * 
     * 
     * return
     * }
     * 
     * 
     * 
     */

    private Block getPropose() {
        return proposeQueue.poll(); // acho qeu fica mais simples
    }

    private void onDeliver(Message msg) {
        // TODO: Debug
        System.out.printf("Node %d received %s\n", this.id, msg.toString());
        switch (msg.type) {
            case Propose -> {
                // TODO: Send to propose queue
                Block b = msg.getBlock();
                if (b != null) {
                    blockchain.addBlock(b); // i dont now if is that
                    // proposeQueue.add(b);
                    voteBlock(b);
                }

            }
            case Vote -> {
                Block b = msg.getBlock();
                if (b != null) {
                    blockchain.vote(b);
                }
            }
            case Echo -> {
                System.out.println("MessageType.Echo not implemented");
            }
            // FIX: case Echo -> {}
        }
    }

    public void generateRandomTransactions(int n) {
        for (int i = 0; i < n; i++) {
            int sender = (int) (Math.random() * 1000);
            int receiver = (int) (Math.random() * 1000);
            int id = i;
            String amount = String.valueOf(1 + (int) (Math.random() * 1000));
            Transaction tx = new Transaction(sender, receiver, id, amount);
            pendingTransactions.add(tx);
        }
    }

}
