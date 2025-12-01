#!/usr/bin/env bash
# Launch 5 Streamlet nodes in tmux panes

NUM_NODES=5
CONSENSUS_THRESHOLD=2
START_DELAY=10

# Confusion parameters (0 = sem confusão)
CONFUSION_START=0
CONFUSION_DURATION=0

CLASS_PATH="bin"
MAIN_CLASS="streamlet.Streamlet"

START_TIME=$(( ($(date +%s%3N) + (START_DELAY*1000)) ))

SESSION_NAME="streamlet"

echo "Launching $NUM_NODES Streamlet nodes in tmux session '$SESSION_NAME'..."
echo "Start time: $(date -d @$((START_TIME / 1000)))"

## File Cleanup
echo "Cleaning previous blockchain files..."

for ((i=0; i<$NUM_NODES; i++)); do
    rm -f "${i}-blockchain.json"
    rm -f "${i}-blockchain.dot"
    rm -f "${i}-blockchain.png"
done

echo "Cleanup complete."

# Restart session if exists
if tmux has-session -t "$SESSION_NAME" 2>/dev/null; then
    tmux kill-session -t "$SESSION_NAME"
fi

# -------- Node 0 --------
CMD="java -cp $CLASS_PATH $MAIN_CLASS \
$NUM_NODES \
$CONSENSUS_THRESHOLD \
0 \
$START_TIME \
$CONFUSION_START \
$CONFUSION_DURATION"

tmux new-session -d -s "$SESSION_NAME" -n "node0" "bash -c '$CMD; exec bash'"

# -------- Nodes 1..N --------
for ((i=1; i<$NUM_NODES; i++)); do

    CMD="java -cp $CLASS_PATH $MAIN_CLASS \
    $NUM_NODES \
    $CONSENSUS_THRESHOLD \
    $i \
    $START_TIME \
    $CONFUSION_START \
    $CONFUSION_DURATION"

    tmux split-window -t "${SESSION_NAME}:0" "bash -c '$CMD; exec bash'"
    tmux select-layout -t "${SESSION_NAME}:0" tiled > /dev/null
done

tmux attach-session -t "$SESSION_NAME"
