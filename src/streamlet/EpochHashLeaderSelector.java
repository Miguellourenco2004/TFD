package streamlet;

import streamlet.interfaces.LeaderSelectorStrategy;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Leader selection based on the hash of the HEPOC (timestamp) of the round,
 * ensuring deterministic "randomness".
 */
public class EpochHashLeaderSelector implements LeaderSelectorStrategy {

    @Override
    public int showLeaderId(int hepocRound, int numNodes) {
        try {

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(String.valueOf(hepocRound).getBytes(StandardCharsets.UTF_8));


            int hashInt = ((hash[0] & 0xFF) << 24) |
                    ((hash[1] & 0xFF) << 16) |
                    ((hash[2] & 0xFF) << 8) |
                    (hash[3] & 0xFF);

            if (hashInt < 0) hashInt = -hashInt;


            return hashInt % numNodes;

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
