package streamlet.interfaces;

public interface LeaderSelectorStrategy {

    /**
     * Returns the leaders ID for a given round
     * 
     * @param round    the round number
     * @param numNodes the number of nodes in the system
     * @return the ID of the leader for the round
     */
    String showLeaderId(int round, int numNodes);

}
