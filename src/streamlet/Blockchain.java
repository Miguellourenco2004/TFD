package streamlet;

import java.util.ArrayList;
import java.util.List;
import entities.Block;
import entities.BlockFactory;
import util.HashUtils;

public class Blockchain {

    private final List<Block> chain = new ArrayList<>();
    private final List<Block> heads = new ArrayList<>();

    public Blockchain() {
        Block genesis = BlockFactory.createGenesisBlock();
        chain.add(genesis);
        heads.add(genesis);
    }

    public void addBlock(Block block) {
        if (block.parentHash().equals(HashUtils.computeHash(getLast()))) {
            chain.add(block);
        }

        for (int i = 0; i < heads.size(); i++) {
            if (block.parentHash().equals(HashUtils.computeHash(heads.get(i)))) {
                heads.remove(i);
                heads.add(block);
                return;
            }
        }
        heads.add(block);
    }

    public Block getLast() {
        return chain.get(chain.size() - 1);
    }

}
