# Structure
### Round
  * Basic unit of time

### GST
  * Δ is a set number of rounds
  * gst is the point in time after which messages sent by correct nodes 
  are assumed to be delivered to correct nodes within Δ rounds.

### Nodes
  * Receive inputs (transactions) from an external environment
  * Maintains a log called a blockchain
  * At any point in time, a node's output is the blockchain it outputs
  * If a node outputs a blockchain, then it considers that chain final
  
### Blockchain
**Sequence** of blocks chained together by a hash function.
  
### Consistency
  * If two blockchains are ever considered final by two nodes, then
  either one contains the other, or they're the same.
### Liveness
  * If a node receives some input in round r, that input will eventually
  be included in all correct nodes' finalized chains.

### Epoch
  * Each epoch is 2Δ long
  * Has a leader, chosen by a publicly known hash function
    + *example:* hash(e)/n

### Block
  * tuple (h, e, txs)
    * h is the parent hash
    * e is the epoch number
    * txs is a list of tx, the payload string
  * genesis block has e = 0 and no hash or payload
    * *this means the epochs should start at 1*

### Notarized
#### Notarized Block
  * Block with at least n/2 votes
#### Notarized Chain
  * Series of notarized blocks

### Propose
  * Each epoch, a leader proposes a new block, extending from one of the
  longest notarized chain it has seen
  * It's a triple of the form: (h, e, txs), where txs are all its pending transactions

### Vote
  * A vote for block B is the tuple (vote, B, id), where id is the id of the sender
  * Every epoch, every node does:
    * Upon receiving the first proposal from the leader, vote for the proposed block iff it extends from one of the longest notarized chains that node has seen
    * voting for a block simply means sending the same triple to everyone

### Finalize
  * On seeing three adjacent blocks in a notarized blockchain with
  consecutive epoch numbers, a node can finalize the second of the three
  blocks, as well as its entire prefix.

