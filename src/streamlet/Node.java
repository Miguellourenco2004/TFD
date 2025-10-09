package streamlet;

import java.util.HashMap;

import entities.Block;
import entities.BlockFactory;
import streamlet.interfaces.LeaderSelectorStrategy;

public class Node {

    private final String id;
    private final int numNodes;
    private int round;
    private final LeaderSelectorStrategy strategy;
    private HashMap<String, Block> blockchain;

    public Node(String id, int numNodes, LeaderSelectorStrategy strategy) {
        this.id = id;
        this.round = 0;
        this.numNodes = numNodes;
        this.strategy = strategy;

        blockchain = new HashMap<>();
        blockchain.put("genesis", BlockFactory.createGenesisBlock());
    }

    /**
     * Checks the ID of the leader in the current round
     * 
     * @return the ID of the leader in the current round
     */
    private String checkLeader() {
        return strategy.showLeaderId(round, numNodes);
    }

    /**
     * Starts a new round by proposing a block if it is leader or voting otherwise
     */
    public void startRound() {
        String leaderID = checkLeader();
        if (id.equals(leaderID)) {
            proposeBlock();
        } else {
            voteBlock();
        }
        round++;
    }

    // TODO: Mechanism for block proposing
    private void proposeBlock() {
        throw new UnsupportedOperationException("Unimplemented method 'Node.java -> proposeBlock'");
    }

    // TODO: Mechanism for block voting
    private void voteBlock() {
        throw new UnsupportedOperationException("Unimplemented method 'Node.java -> voteBlock'");
    }

}
