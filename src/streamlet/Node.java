package streamlet;

import java.util.HashMap;
import java.util.HexFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

import entities.Block;
import urb.UniformReliableBroadcast;
import entities.Message;
import entities.Transaction;
import entities.BlockFactory;
import streamlet.interfaces.LeaderSelectorStrategy;
import util.HashUtils;

public class Node {

    private final int id;
    private int messageCount = 0;
    private final int numNodes;
    private int round;
    private final LeaderSelectorStrategy strategy;
    private final List<Transaction> pendingTransactions = Collections.synchronizedList(new ArrayList<>());
    private final UniformReliableBroadcast urb;

    // Mapping of Hashed Block has a Key and the Block
    private HashMap<String, Block> blockchain;

    // Head of the blockchain
    private Block head;

    public Node(int id, int numNodes, LeaderSelectorStrategy strategy, UniformReliableBroadcast urb) {
        this.id = id;
        this.round = 0;
        this.numNodes = numNodes;
        this.strategy = strategy;

        this.urb = urb;

        Block genesisBlock = BlockFactory.createGenesisBlock();

        blockchain = new HashMap<>();
        byte[] genesisBlockHash = HashUtils.computeHash(genesisBlock);
        blockchain.put(HexFormat.of().formatHex(genesisBlockHash), genesisBlock);

        this.head = genesisBlock;
    }

    /**
     * Checks the ID of the leader in the current round
     * 
     * @return the ID of the leader in the current round
     */
    private int checkLeader() {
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
        round++;
    }

    private void proposeBlock() {
        Block block = BlockFactory.createProposeBlock(null, round, numNodes, collectTransactions());

        Message message = Message.propose(block, id, messageCount++);
        urb.urbBroadcast(message);

        // TODO: Wait for votes
    }

    private List<Transaction> collectTransactions() {
        List<Transaction> transactions;
        synchronized(pendingTransactions) {
            transactions = new ArrayList<Transaction>(pendingTransactions);
            pendingTransactions.clear();
        }
        return transactions;
    }

    private void voteBlock() {
        // TODO: Wait for propose block to vote on.
        
        if (shouldVote()) {
            Message msg = Message.vote(null, id, messageCount++);
            urb.urbBroadcast(msg);
        }

        // TODO: Wait for votes.
    }

    private boolean shouldVote() {
        // TODO: Implement
        return false;
    }
}
