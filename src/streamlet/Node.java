package streamlet;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

import entities.Block;
import urb.UniformReliableBroadcast;
import entities.Message;
import entities.Transaction;
import entities.BlockFactory;
import streamlet.interfaces.LeaderSelectorStrategy;

public class Node {

    private final int id;
    private int messageCount = 0;
    private final int numNodes;
    private static final EPOCH_LEN = DELTA*ROUND*2
    private int epoch;
    private final LeaderSelectorStrategy strategy;
    private final List<Transaction> pendingTransactions = Collections.synchronizedList(new ArrayList<>());
    private final UniformReliableBroadcast urb;

    // Mapping of Hashed Block has a Key and the Block
    private Blockchain blockchain;

    public Node(int id, int numNodes, LeaderSelectorStrategy strategy, UniformReliableBroadcast urb) {
        this.id = id;
        this.epoch = 1;
        this.numNodes = numNodes;
        this.strategy = strategy;
        this.urb = urb;

        Block genesisBlock = BlockFactory.createGenesisBlock();
        this.blockchain = new Blockchain(genesisBlock);
    }


    /**
     * Checks the ID of the leader in the current round
     * 
     * @return the ID of the leader in the current round
     */
    private int checkLeader() {
        // TODO: Change to a hash function 
        return strategy.showLeaderId(round, numNodes);
    }

    /**
     * Starts a new round by proposing a block if it is leader or voting otherwise
     */
    public void startRound() {
        int leaderID = checkLeader();
        if (id == leaderID) {
            proposeBlock();
        } else {
            voteBlock();
        }
        epoch++;
    }

    private void proposeBlock() {
        Block parent = blockchain.getLongestNotarizedChainHead();
        String parentHash = parent.getHash();
        Block block = BlockFactory.createProposeBlock(parentHash, collectTransactions(), epoch);

        Message message = Message.propose(block, id, messageCount++);
        urb.urbBroadcast(message);
        
        // blockchain.addBlock(block);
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
        if (newBlock == null) return;
        
        if (shouldVote()) {
            Message msg = Message.vote(newBlock, id, messageCount++);
            urb.urbBroadcast(msg);
            vote(newBlock);
        }
    }

    private Block getPropose() {
        if (!lastPropose.check()) {
            conditional.variable.awaitNanos(1e9*EPOCH_LEN);
            if (!lastPropose.check()) return null;
        }
    }

    private boolean shouldVote() {
        // TODO: Implement
        return false;
    }


    private void onDeliver(Message msg) {
        switch msg.type {
                case MessageType.Propose -> {
                    // TODO: Send to propose queue
                }
                case MessageType.Vote -> {
                    // TODO: Store vote
                }
                // FIX: case MessageType.Echo -> {}
            }
    }
}
