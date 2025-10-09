package entities;

import java.util.Collections;
import java.util.List;

public class GenesisBlockFactory {

    private static final int HASH_SIZE = 20;

    public static Block createGenesisBlock() {

        byte[] zeroHash = new byte[HASH_SIZE];
        List<Transaction> zeroTransaction = Collections.emptyList();

        return new Block(zeroHash, 0, 0, zeroTransaction);
    }

}
