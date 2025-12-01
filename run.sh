#!/bin/bash
# Launch N Streamlet nodes in separate terminal windows
# Automatically kill all nodes when CTRL+C is pressed.
# Plus an extra controller terminal that automatically runs a client.

NUM_NODES=5
CONSENSUS_THRESHOLD=2
START_DELAY=10

# Confusion parameters
CONFUSION_START=0
CONFUSION_DURATION=0

CLASS_PATH="bin"
MAIN_CLASS="streamlet.Streamlet"

START_TIME=$(( ($(date +%s%3N) + (START_DELAY*1000)) ))

## File Cleanup
echo "Cleaning previous blockchain files..."

for ((i=0; i<$NUM_NODES; i++)); do
    rm -f "${i}-blockchain.json"
    rm -f "${i}-blockchain.dot"
    rm -f "${i}-blockchain.png"
done

echo "Cleanup complete."

echo "Launching $NUM_NODES Streamlet nodes..."
echo "Start time: $(date -d @$((START_TIME / 1000)))"

# Store all node PIDs here
PIDS=()

cleanup() {
    echo ""
    echo "Stopping all Streamlet nodes..."
    for pid in "${PIDS[@]}"; do
        echo "Killing PID $pid"
        kill "$pid" 2>/dev/null
    done
    echo "Done."
    exit 0
}

# Trap CTRL+C
trap cleanup SIGINT

# Launch node terminals
for ((i=0; i<$NUM_NODES; i++)); do

    CMD="java -cp $CLASS_PATH $MAIN_CLASS \
$NUM_NODES \
$CONSENSUS_THRESHOLD \
$i \
$START_TIME \
$CONFUSION_START \
$CONFUSION_DURATION"

    NODE_PORT=$((6000 + i))
    API_PORT=$((NODE_PORT + 1000))

    echo "Node $i → URB port $NODE_PORT, Client API port $API_PORT"

    if [[ "$OSTYPE" == "linux-gnu"* ]]; then
        if command -v gnome-terminal &>/dev/null; then
            gnome-terminal \
                --working-directory="$(pwd)" \
                -- bash -c "$CMD; exec bash" &
        else
            x-terminal-emulator \
                --working-directory="$(pwd)" \
                -e bash -c "$CMD; exec bash" &
        fi
        PIDS+=($!)
    else
        echo "Unsupported OS. Run manually: $CMD"
    fi
done

# Launch extra controller terminal that automatically starts a client connected to Node 0
CLIENT_CMD="java -cp $CLASS_PATH client.Client 127.0.0.1:7000"

if [[ "$OSTYPE" == "linux-gnu"* ]]; then
    if command -v gnome-terminal &>/dev/null; then
        gnome-terminal --working-directory="$(pwd)" -- bash -c "$CLIENT_CMD; exec bash" &
    else
        x-terminal-emulator --working-directory="$(pwd)" -e bash -c "$CLIENT_CMD; exec bash" &
    fi
    echo "Controller terminal opened and running client connected to Node 0 (port 7000)."
fi

echo "All nodes launched. Press CTRL+C in this terminal to stop them."

# Keep script running so cleanup works
wait
