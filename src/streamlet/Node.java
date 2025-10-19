package streamlet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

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


//    private static final int EPOCH_LEN =Delta*ROUnd*2;
    private int epoch;
    private final LeaderSelectorStrategy strategy;
    private final List<Transaction> pendingTransactions = Collections.synchronizedList(new ArrayList<>());
    private final UniformReliableBroadcast urb;

    // Mapping of Hashed Block has a Key and the Block
    private Blockchain blockchain;

    private final Queue<Block> proposeQueue = new ConcurrentLinkedQueue<>();


    public Node(int id, int numNodes, LeaderSelectorStrategy strategy, UniformReliableBroadcast urb,int consensusThreshold) {
        this.id = id;
        this.epoch = 1;
        this.numNodes = numNodes;
        this.strategy = strategy;
        this.urb = urb;

        Block genesisBlock = BlockFactory.createGenesisBlock();

this.blockchain = new Blockchain(genesisBlock, consensusThreshold);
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
        Block parent = blockchain.getFinalizedBlock();
        String parentHash = parent.hash(); // hash do bloco finalizado   Parenthash or hash ?

        Block block = BlockFactory.createProposeBlock(parentHash, collectTransactions(), epoch, parent.getLength() + 1);
       // blockchain.addBlock(block);

        Message message = Message.propose(block, id, messageCount++);
        urb.urbBroadcast(message);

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
        
        if (shouldVote(newBlock)) {
            Message msg = Message.vote(newBlock, id, messageCount++);
            urb.urbBroadcast(msg);
            blockchain.vote(newBlock);

        }
    }





 /*
    private Block getPropose() {
        if (! lastPropose.check()) {
            conditionalVariable.awaitNanos(1e9*EPOCH_LEN);
            if (!lastPropose.check()) return null;
        }


return
   }



  */


    private Block getPropose() {
        return proposeQueue.poll(); // acho qeu fica mais simples
    }


    private boolean shouldVote(Block block) {

        String parentHash = block.getParentHash();


        Block parent = blockchain.getBlock(parentHash);



        if (parent == null) {
            return false;
        }



        Block finalized = blockchain.getFinalizedBlock();
        if (finalized.hash().equals(block.hash())) {
            return false;
        }


        List<Block> longestBlocks = blockchain.longestNotarized();
        if (longestBlocks.isEmpty()) {
            return false;
        }


        boolean extendsLongest = longestBlocks.stream()
                .anyMatch(top -> blockchain.isAncestor(parent, top));


        return extendsLongest;
    }



    private void onDeliver(Message msg) {
        switch (msg.type) {
                case Propose -> {
                    // TODO: Send to propose queue
                    Block b = msg.getBlock();
                    if (b != null) {
                        blockchain.addBlock(b); // i dont now if is that
                        proposeQueue.add(b);
                    }

                }
                case Vote -> {
                    Block b = msg.getBlock();
                    if (b != null) {
                        blockchain.vote(b);
                    }
                }
                // FIX: case Echo -> {}
            }
    }
}
