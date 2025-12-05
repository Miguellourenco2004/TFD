#!/bin/bash
# Launch Streamlet nodes in separate terminal windows (macOS Robust Version)

# Configuration
NUM_NODES=5
CONSENSUS_THRESHOLD=2
START_DELAY=10
CONFUSION_START=4
CONFUSION_DURATION=10

# Paths
PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
CLASS_PATH="$PROJECT_DIR/bin"
MAIN_CLASS="streamlet.Streamlet"
CLIENT_CLASS="client.Client"

# Time Calculation
CURRENT_TIME=$(date +%s)
START_TIME=$(( CURRENT_TIME * 1000 + START_DELAY * 1000 ))

# 1. Cleanup
echo "Cleaning previous blockchain files..."
# Using pkill to ensure no old java processes remain
pkill -f "$MAIN_CLASS" 2>/dev/null
pkill -f "$CLIENT_CLASS" 2>/dev/null

for ((i=0; i<$NUM_NODES; i++)); do
    rm -f "${i}-blockchain.json" "${i}-blockchain.dot" "${i}-blockchain.png"
done
echo "Cleanup complete."

echo "Launching $NUM_NODES Streamlet nodes from: $PROJECT_DIR"
echo "Start time: $(date -r $((START_TIME / 1000)))"

# Check bin directory
if [ ! -d "$CLASS_PATH" ]; then
    echo "Error: $CLASS_PATH not found."
    echo "Run: javac -d bin \$(find src -name \"*.java\")"
    exit 1
fi

# 2. Define Cleanup Trap
cleanup() {
    echo ""
    echo "Stopping all Streamlet nodes..."
    pkill -f "$MAIN_CLASS"
    pkill -f "$CLIENT_CLASS"
    echo "Done."
    exit 0
}
trap cleanup SIGINT

# 3. Launch Nodes
for ((i=0; i<$NUM_NODES; i++)); do
    # Define ports
    NODE_PORT=$((6000 + i))
    API_PORT=$((NODE_PORT + 1000))
    echo "Node $i -> URB: $NODE_PORT, API: $API_PORT"

    # Command on a SINGLE line to avoid syntax errors with backslashes
    # We use single quotes around paths to satisfy AppleScript later
    CMD="cd '$PROJECT_DIR' && java -cp '$CLASS_PATH' $MAIN_CLASS $NUM_NODES $CONSENSUS_THRESHOLD $i $START_TIME $CONFUSION_START $CONFUSION_DURATION"

    if [[ "$OSTYPE" == "darwin"* ]]; then
        # Launch in new Terminal window
        osascript -e "tell application \"Terminal\" to do script \"$CMD\"" > /dev/null
    else
        echo "Manual Run: $CMD"
    fi
done

# 4. Launch Client
# Command on a SINGLE line
CLIENT_CMD="cd '$PROJECT_DIR' && java -cp '$CLASS_PATH' $CLIENT_CLASS 127.0.0.1:7001"

echo "Comando para o Nó $i: $CMD"

if [[ "$OSTYPE" == "darwin"* ]]; then
    echo "Launching Client connected to Node 0..."
    osascript -e "tell application \"Terminal\" to do script \"$CLIENT_CMD\"" > /dev/null
fi

echo "All nodes launched. Press CTRL+C in this terminal to stop everything."

# 5. Keep Alive
while true; do sleep 1; done