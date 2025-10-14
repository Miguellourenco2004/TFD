package streamlet;

import streamlet.interfaces.LeaderSelectorStrategy;

/**
 * This class implements a LeaderSelectorStrategy using Round Robin
 */
public class RoundRobinLeaderSelector implements LeaderSelectorStrategy {

    @Override
    public int showLeaderId(int numRounds, int numNodes) {
        return numRounds % numNodes;
    }

}
