package streamlet;

import java.util.*;
import java.util.HexFormat;

import entities.*;
import urb.*;
import streamlet.interfaces.LeaderSelectorStrategy;
import util.HashUtils;

public class Node implements UrbListener {

    private final int id;
    private int messageCount = 0;
    private final int numNodes;
    private int round;
    private final LeaderSelectorStrategy strategy;
    private final List<Transaction> pendingTransactions = Collections.synchronizedList(new ArrayList<>());
    private final UniformReliableBroadcast urb;

    // Blockchain and proposals
    private final Map<String, Block> blockchain = new HashMap<>();
    private final Map<Integer, Block> proposalsByRound = new HashMap<>();

    // Positive and negative vote counts
    private final Map<Integer, Map<String, Integer>> positiveVotes = new HashMap<>();
    private final Map<Integer, Map<String, Integer>> negativeVotes = new HashMap<>();

    private Block head;

    public Node(int id, int numNodes, LeaderSelectorStrategy strategy, UniformReliableBroadcast urb) {
        this.id = id;
        this.numNodes = numNodes;
        this.strategy = strategy;
        this.urb = urb;
        this.round = 0;

        // Register the Node as a listener for URB
        urb.setListener(this);

        // Create genesis block
        Block genesis = BlockFactory.createGenesisBlock();
        blockchain.put(hex(HashUtils.computeHash(genesis)), genesis);
        head = genesis;
    }

    private String hex(byte[] bytes) {
        return HexFormat.of().formatHex(bytes);
    }

    private int checkLeader(int r) {
        return strategy.showLeaderId(r, numNodes);
    }

    /** Start a new round */
    public void startRound() {
        int leaderID = checkLeader(round);
        if (id == leaderID) {
            proposeBlock();
        }
        round++;
    }

    /** Block proposal by the leader */
    private void proposeBlock() {
        Block block = BlockFactory.createProposeBlock(head, round, numNodes, collectTransactions());
        String blockHash = hex(HashUtils.computeHash(block));

        Message message = Message.propose(block, id, messageCount++);
        urb.urbBroadcast(message);


        positiveVotes.putIfAbsent(round, new HashMap<>());
        negativeVotes.putIfAbsent(round, new HashMap<>());

        System.out.println("[Node " + id + "] Proposed block for round " + round);


        voteBlock(block);

    }

    private List<Transaction> collectTransactions() {
        synchronized (pendingTransactions) {
            List<Transaction> txs = new ArrayList<>(pendingTransactions);
            pendingTransactions.clear();
            return txs;
        }
    }

    /** Vote for a specific proposed block */
    private void voteBlock(Block proposed) {
        int r = proposed.epoch();
        String blockHash = hex(HashUtils.computeHash(proposed));
        boolean voteYes = shouldVote(proposed);

        positiveVotes.putIfAbsent(r, new HashMap<>());
        negativeVotes.putIfAbsent(r, new HashMap<>());

        Message voteMsg = Message.vote(proposed, id, messageCount++);
        urb.urbBroadcast(voteMsg);

        if (voteYes) {
            Map<String, Integer> map = positiveVotes.get(r);
            map.put(blockHash, map.getOrDefault(blockHash, 0) + 1);
            System.out.println("[Node " + id + "] Voted YES for block in round " + r);
        } else {
            Map<String, Integer> map = negativeVotes.get(r);
            map.put(blockHash, map.getOrDefault(blockHash, 0) + 1);
            System.out.println("[Node " + id + "] Voted NO for block in round " + r);
        }

        checkDecision(proposed, blockHash);
    }

    /** Decide whether the block should be voted YES */
    private boolean shouldVote(Block block) {
        String expectedPrev = hex(HashUtils.computeHash(head));
        String actualPrev = hex(block.parentHash());
        return expectedPrev.equals(actualPrev);
    }

    /** URB listener: all incoming messages arrive here */
    @Override
    public void onDeliver(Message msg) {
        if (msg.getBlock() != null) {
            Block block = msg.getBlock();
            if (msg.type == MessageType.Propose) {
                handlePropose(block);

                // Vote immediately if this node is not the leader for that round
                if (checkLeader(block.epoch()) != id) {
                    voteBlock(block);
                    System.out.println("[Node " + id + "] Voted immediately for proposal in round " + block.epoch());
                }

            } else if (msg.type == MessageType.Vote) {
                handleVote(block);
            }
        } else {
            System.err.println("[Node " + id + "] Received message with no block content");
        }
    }

    /** Handle a proposed block */
    private void handlePropose(Block block) {
        String hash = hex(HashUtils.computeHash(block));

        blockchain.putIfAbsent(hash, block);
        proposalsByRound.put(block.epoch(), block);

        positiveVotes.putIfAbsent(block.epoch(), new HashMap<>());
        negativeVotes.putIfAbsent(block.epoch(), new HashMap<>());

        System.out.println("[Node " + id + "] Received proposal for round " + block.epoch());
    }

    /** Handle a vote for a block */
    private void handleVote(Block block) {
        String hash = hex(HashUtils.computeHash(block));
        int r = block.epoch();


        // Ensure the block exists in blockchain
        blockchain.putIfAbsent(hash, block);

        positiveVotes.putIfAbsent(r, new HashMap<>());
        negativeVotes.putIfAbsent(r, new HashMap<>());

        // For now, assume all votes received are YES
        Map<String, Integer> map = positiveVotes.get(r);
        int count = map.getOrDefault(hash, 0) + 1;
        map.put(hash, count);

        System.out.println("[Node " + id + "] Received vote for block in round " + r + " (total YES: " + count + ")");

        checkDecision(block, hash);
    }

    /** Checks if the block reached a majority of positive or negative votes */
    private void checkDecision(Block block, String blockHash) {
        int r = block.epoch();
        int pos = positiveVotes.get(r).getOrDefault(blockHash, 0);
        int neg = negativeVotes.get(r).getOrDefault(blockHash, 0);

        if (pos > numNodes / 2) {
            head = blockchain.get(blockHash);
            System.out.println("[Node " + id + "]  Block CONFIRMED in round " + r);
        } else if (neg > numNodes / 2) {
            System.out.println("[Node " + id + "]  Block REJECTED in round " + r);
        }
    }

    /** Allows external transactions to be added */
    public void addTransaction(Transaction tx) {
        pendingTransactions.add(tx);
    }

    public String getHeadHash() {
        if (head == null) {
            return null; //  ex: "GENESIS_NOT_SET"
        }
        byte[] hash = util.HashUtils.computeHash(head);
        return HexFormat.of().formatHex(hash);
    }

}
