#!/bin/bash
# Launch 5 Streamlet nodes in separate terminal windows

NUM_NODES=5
CONSENSUS_THRESHOLD=2
START_DELAY=10

# Confusion parameters (0 = desativado)
CONFUSION_START=0
CONFUSION_DURATION=0

CLASS_PATH="bin"
MAIN_CLASS="streamlet.Streamlet"

START_TIME=$(( ($(date +%s%3N) + (START_DELAY*1000))))

echo "Launching $NUM_NODES Streamlet nodes..."

for ((i=0; i<$NUM_NODES; i++)); do

    CMD="java -cp $CLASS_PATH $MAIN_CLASS \
    $NUM_NODES \
    $CONSENSUS_THRESHOLD \
    $i \
    $START_TIME \
    $CONFUSION_START \
    $CONFUSION_DURATION"

    if [[ "$OSTYPE" == "linux-gnu"* ]]; then
        if command -v gnome-terminal &> /dev/null; then
            gnome-terminal -- bash -c "$CMD; exec bash"
        else
            x-terminal-emulator -e bash -c "$CMD; exec bash"
        fi
    else
        echo "Unsupported OS for automatic terminal launching. Run manually: $CMD"
    fi
done

echo "All nodes launched."
