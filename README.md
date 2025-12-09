
# Streamlet Consensus Implementation

## Group #2
* **Diogo Carolino** (fc58169)
* **Afonso Topa** (fc58248)
* **Miguel Lourenço** (fc66202)

---

## About the Project
This project implements the **Streamlet** consensus protocol within the scope of the Distributed Fault Tolerance course (2025/26). The system supports block creation, notarization, finalization, and temporary fork management, ensuring consistency and vivacity (*liveness*) under specified conditions.

---

## Prerequisites and Compilation

### Java Version
The project was developed using **Java 17**. Newer versions should work, but older versions (prior to 17) are likely incompatible.

### Graphviz Installation (Optional)
To visualize the blockchain as an image (PNG), **Graphviz** is required:
* **Ubuntu:** `sudo apt update && sudo apt install graphviz`
* **macOS:** `brew install graphviz`

### Compilation
To compile the source code into the `bin` folder, execute the following command at the project root:
```bash
javac -d bin $(find src -name "*.java")
````

-----

## System Execution (Nodes)

Scripts are available to automatically launch the 5 nodes (IDs 0 to 4) on ports 6000-6004. Each node also exposes an API for the client on port `NodePort + 1000`.

* **If using `tmux` (Recommended):**
  This script opens all nodes in a single split window, facilitating visualization.

  ```bash
  ./run_tmux.sh
  ```

* **Linux (Gnome Terminal / x-terminal-emulator):**

  ```bash
  ./run.sh
  ```

* **macOS:**

  ```bash
  ./run_mac.sh
  ```

-----

## Client Usage

The project includes a CLI (Command Line Interface) that allows connecting to a specific node to send transactions and query the chain.

### Starting the Client

To connect the client to **Node 1** (whose API port is 7001), execute:

```bash
java -cp bin client.Client 127.0.0.1:7001
```

*(To connect to other nodes, change the port: Node 2 on 7002, Node 3 on 7003, etc.)*

### Available Commands

| Command | Description |
| :--- | :--- |
| `put <value>` | Submits a transaction with the specified amount to be included in a block. |
| `get` | Returns and prints the current blockchain of the connected node. |
| `help` | Lists available commands. |
| `exit` | Closes the client. |

-----

## Persistence and Visualization

Project execution generates two files per node in the project root for logging and debugging purposes:

1.  **`NodeID-blockchain.json`**: The complete blockchain in JSON format.
    ```json
    {
      "blocks": [
        {
          "hash": "6437ae61742693f1b6cbe7f9735e479cb7c1e242",
          "parent": "63ddfab582d0f325eaeda68a4326794d5dd3824e",
          "epoch": 6,
          "length": 6
        }
      ]
    }
    ```
2.  **`NodeID-blockchain.dot`**: The graphical representation of the block tree.

### Generating PNG Images

To convert the `.dot` files into images for easy visualization, run the helper script:

```bash
./genImg.sh
```

This will create `NodeID-blockchain.png` files in the project root.

![4-blockchain.png](4-blockchain.png)
-----

## Code Organization

### `src/comm`

Low-level networking layer.

- **GroupCommunication**: Manages TCP connections (Sockets) between nodes based on the `config.txt` file. Implements point-to-point sending and *Best Effort Broadcast* (sending to all known peers). It is unaware of the consensus logic.

### `src/urb`

Reliable broadcast abstraction layer.

- **UniformReliableBroadcast**: Implements the *Uniform Reliable Broadcast* algorithm over the `comm` layer. Ensures message delivery and retransmission properties, remaining agnostic to specific content (blocks or transactions).

### `src/entities`

Data models and serializable types.

- **Base Structures**: `Block`, `Transaction`.
- **Messages**: `Message` (network envelope), `MessageType` (Enum: Propose, Vote, Echo), and `Content` (Interface for message content).
- **Factories**: `BlockFactory` for easier creation of blocks (Genesis, Propose, Vote).

### `src/streamlet`

Core logic of the consensus protocol.

- **Streamlet**: Main class (`main`). Responsible for argument parsing, component initialization (`comm`, `urb`), clock/epoch synchronization, and node startup.
- **Node**: Central class implementing the protocol state machine. Manages epoch lifecycles, proposal creation/processing, voting, and failure injection logic ("Confusion").
- **Blockchain**: Data structure maintaining the block tree. Implements **notarization** logic (vote counting) and **finalization** (consecutive 3-block rule).
- **interfaces**: Contains the leader selection strategy (e.g., `EpochHashLeaderSelector`).

### `src/client`

External Interaction (Client-Server).

- **Client**: Command-line application (CLI) allowing transaction submission (`put`) and blockchain querying (`get`).
- **ClientApiServer**: Server running on a parallel thread within each `Node` to listen for client requests.
- **Handler**: Manages Socket communication on the client side towards the node.

### `src/util`

Utilities and Tools.

- **BlockchainSerializer**: Exports the blockchain to JSON format (persistence/debug).
- **BlockchainVisualizer**: Exports the blockchain structure to DOT format (for generating images with Graphviz).
- **HashUtils**: Cryptographic functions (SHA-1/SHA-256).

-----

## Extra Features

- **Interactive Client:** Implementation of a CLI allowing a user to connect to a specific *peer* to interact with the system (submit values via `put` and query state via `get`).
- **JSON Persistence:** The blockchain of each node is continuously saved to disk, facilitating *post-mortem* analysis and verification of the chain structure.

## Known Limitations

- **Recovery during Confusion:** Proper node recovery (*crash-recovery*) is not guaranteed if it occurs exactly during an epoch configured as "confusion" (where the network diverges on purpose). Recovery is only assured during normal operation epochs.
- **Client Connection:** The execution scripts start an example client connected to a specific peer. There is no support for a single client to connect to multiple peers simultaneously or perform automatic failover.

