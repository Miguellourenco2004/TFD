package streamlet;

import java.util.HashMap;
import java.util.HexFormat;

import entities.Block;
import entities.BlockFactory;
import streamlet.interfaces.LeaderSelectorStrategy;
import util.HashUtils;

public class Node {

    private final int id;
    private final int numNodes;
    private int round;
    private final LeaderSelectorStrategy strategy;

    // Mapping of Hashed Block has a Key and the Block
    private HashMap<String, Block> blockchain;

    // Head of the blockchain
    private Block head;

    public Node(int id, int numNodes, LeaderSelectorStrategy strategy, UniformReliableBroadcast urb) {
        this.id = id;
        this.round = 0;
        this.numNodes = numNodes;
        this.strategy = strategy;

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

    // TODO: Mechanism for block proposing
    private void proposeBlock() {
        // BlockFactory.createProposeBlock(null, round, numNodes, null)
        throw new UnsupportedOperationException("Unimplemented method 'Node.java -> proposeBlock'");
    }

    // TODO: Mechanism for block voting
    private void voteBlock() {
        throw new UnsupportedOperationException("Unimplemented method 'Node.java -> voteBlock'");
    }

}
