package streamlet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import client.ClientApiServer;
import entities.*;
import streamlet.interfaces.LeaderSelectorStrategy;
import urb.UniformReliableBroadcast;
import util.BlockchainSerializer;
import util.BlockchainVisualizer;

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
    private final int confusionStart;
    private final int confusionDuration;
    long startTime;

    // Mapping of Hashed Block has a Key and the Block
    public final Blockchain blockchain;

    private final Queue<Block> proposeQueue = new ConcurrentLinkedQueue<>();

    public Node(int id, int numNodes, LeaderSelectorStrategy strategy,
            UniformReliableBroadcast urb,
            int delta,
            int confusionStart,
            int confusionDuration, long startTime) {

        this.id = id;
        this.epoch = 1;
        this.numNodes = numNodes;
        this.strategy = strategy;
        this.urb = urb;
        this.delta = delta;
        this.startTime = startTime;

        this.confusionStart = confusionStart;
        this.confusionDuration = confusionDuration;

        Block genesisBlock = BlockFactory.createGenesisBlock();
        this.blockchain = new Blockchain(genesisBlock, (numNodes / 2) + 1);

        urb.setListener(this::onDeliver);

        int urbPort = urb.getGroup().getPort();
        int apiPort = urbPort + 1000;
        new Thread(new ClientApiServer(this, apiPort)).start();
        System.out.println("Node " + id + " Client on port " + apiPort);


        long now = System.currentTimeMillis();

        if (System.currentTimeMillis() > startTime) {
            System.out.println("Node " + id + " detected late start. Attempting recovery...");


            long epochDuration = 2L * delta * 1000;
            long timeSinceStart = System.currentTimeMillis() - startTime;
            this.epoch = (int) (timeSinceStart / epochDuration) + 1;

            System.out.println("Recovery: Fast-forwarded to epoch " + this.epoch + " based on clock.");


            synchronizeWithPeers();
        } else {

            System.out.println("Node " + id + " starting fresh (Initial Boot). No sync needed.");
        }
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
     * Starts a new round by proposing a block if it is leader or voting otherwise
     */
    public void startRound() {
        System.out.println("Blockchain: " + blockchain.toString() + "\n\n");
        int leaderID = checkLeader();
        // TBD: We need to know whether each node is supposed to vote on blocks
        // from previous epochs
        if (id == leaderID) {
            proposeBlock();
        } else {
            voteBlock();
        }
        epoch++;
    }

    /**
     * Proposes a Block to be added in the blockchain
     */
    private void proposeBlock() {
        List<Block> possibleParents = blockchain.longestNotarized();
        Block parent = possibleParents.get(0);
        String parentHash = parent.hash(); // hash do bloco finalizado Parenthash or hash ?

        Block block = BlockFactory.createProposeBlock(parentHash, collectTransactions(), epoch, parent.getLength() + 1);

        Message message = Message.propose(block, id, messageCount++);
        urb.urbBroadcast(message);
        blockchain.addBlock(block);
        BlockchainSerializer.save(blockchain, id + "-blockchain.json");
        BlockchainVisualizer.exportDot(blockchain, id + "-blockchain.dot");
    }

    /**
     * Gets all the transactions that are to be sent
     * 
     * @return a list of transactions
     */
    private List<Transaction> collectTransactions() {
        List<Transaction> transactions;
        synchronized (pendingTransactions) {
            transactions = new ArrayList<Transaction>(pendingTransactions);
            pendingTransactions.clear();
        }
        return transactions;
    }

    // NOT BEING USED CURRENTLY
    /**
     * Votes on a block from the propose queue
     */
    private void voteBlock() {
        Block newBlock = getPropose();
        if (newBlock == null)
            return;

        if (blockchain.shouldVote(newBlock)) {
            Message msg = Message.vote(newBlock, id, messageCount++);
            urb.urbBroadcast(msg);
            blockchain.vote(newBlock);
        }
    }

    /**
     * Votes on a given block if it is supposed to vote
     * 
     * @param block the block to be voted on
     */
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

    /**
     * Gets a propose block from the queue
     * 
     * @return the propose block
     */
    private Block getPropose() {
        return proposeQueue.poll(); // acho qeu fica mais simples
    }

    /**
     * Processes a received message.
     * 
     * Performs actions based on the message type:
     * Propose: adds the block to the blockchain and votes for it
     * Vote: registers a vote for the block
     * Echo: not implemented
     * 
     * @param msg the message that will be processed
     */
    private void onDeliver(Message msg) {

        // Se estamos na confusão NÃO processamos, só guardamos
        if (isInConfusion()) {
            System.out.printf("Node %d is in confusion (epoch %d) → buffering %s\n",
                    this.id, this.epoch, msg.toString());

            if (msg.type == MessageType.Propose) {
                proposeQueue.add(msg.getBlock());
            }

            return;
        }

        // Fora da confusão → processa normalmente
        System.out.printf("Node %d processing %s in epoch %d\n",
                this.id, msg.toString(), this.epoch);

        switch (msg.type) {
            case Propose -> {
                Block b = msg.getBlock();
                if (b != null) {
                    blockchain.addBlock(b);
                    BlockchainSerializer.save(blockchain, id + "-blockchain.json");
                    BlockchainVisualizer.exportDot(blockchain, id + "-blockchain.dot");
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
                System.out.println("MessageType.Echo not implemented!!");
            }
        }
    }

    /**
     * Generates a given amount of random Transactions
     * 
     * @param n the number of transactios to be created
     */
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

    public boolean addTransaction(String amount) {
        try {
            int sender = this.id;
            int receiver = this.id;
            int txid = (int) (Math.random() * 1000000);

            Transaction tx = new Transaction(sender, receiver, txid, amount);

            pendingTransactions.add(tx);

            System.out.println("Node " + id + " received new transaction: " + tx);

            return true;

        } catch (Exception e) {
            System.err.println("Error adding transaction: " + e.getMessage());
            return false;
        }
    }

    private boolean isInConfusion() {
        return epoch >= confusionStart &&
                epoch < confusionStart + confusionDuration;
    }






    // Em src/streamlet/Node.java

// ... (outros métodos) ...

    private void synchronizeWithPeers() {
        System.out.println("Node " + id + " checking for existing blockchain network...");

        var peers = urb.getGroup().getPeers();


        System.out.println("DEBUG: Found " + peers.size() + " peers in config.");

        for (var peer :  peers.values()) {
            // Ignora o próprio nó
            if (peer.getPort() == urb.getGroup().getPort()) {

                continue;
            }

            try {
                int apiPort = peer.getPort() + 1000;
                System.out.println("Asking peer " + peer.getHostName() + ":" + apiPort + " for blockchain...");

                client.Handler h = new client.Handler(peer.getHostName(), apiPort);


                System.out.println("Calling handler.get()...");

                java.util.List<entities.Block> chain = h.get();


                if (chain == null) {
                    System.out.println(" handler.get() returned NULL (Timeout or Error).");
                } else if (chain.isEmpty()) {
                    System.out.println(" handler.get() returned EMPTY list.");
                } else {
                    System.out.println("handler.get() returned " + chain.size() + " blocks. SUCCESS!");
                }

                if (chain != null && !chain.isEmpty()) {
                    System.out.println("Recovered " + chain.size() + " blocks from peer!");

                    for (entities.Block b : chain) {
                        this.blockchain.addSyncedBlock(b);
                        if (b.getEpoch() >= this.epoch) {
                            this.epoch = b.getEpoch() + 1;
                        }
                    }


                    return;
                }
            } catch (Exception e) {
                // DEBUG: Ver qual foi o erro exato
                System.out.println(" Exception communicating with peer: " + e.getMessage());
                // e.printStackTrace(); // Descomenta se quiseres ver o stack trace completo
                System.out.println("Peer unavailable, trying next...");
            }
        }
        System.out.println("No blockchain found in peers (All returned null/empty or failed). Starting from Genesis.");
    }

    // Em streamlet/Node.java

    public int getEpoch() {
        return this.epoch;
    }

    public void setEpoch(int e) {
        if (e > this.epoch) {
            this.epoch = e;
        }
    }


}
