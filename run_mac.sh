#!/bin/bash
# Launch Streamlet nodes in separate terminal windows

NUM_NODES=5
CONSENSUS_THRESHOLD=2
START_DELAY=10

# Confusion settings (disabled for now)
CONFUSION_START=0
CONFUSION_DURATION=0

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
CLASS_PATH="$PROJECT_DIR/bin"
MAIN_CLASS="streamlet.Streamlet"

# macOS doesn't support %N → must use this safer version
START_TIME=$(( $(date +%s) * 1000 + START_DELAY * 1000 ))

echo "Launching $NUM_NODES Streamlet nodes from: $PROJECT_DIR"

if [ ! -d "$CLASS_PATH" ]; then
    echo "Error: $CLASS_PATH not found."
    echo "Run: javac -d bin \$(find src -name \"*.java\")"
    exit 1
fi

for ((i=0; i<$NUM_NODES; i++)); do

    CMD="cd $PROJECT_DIR && java -cp $CLASS_PATH $MAIN_CLASS \
    $NUM_NODES \
    $CONSENSUS_THRESHOLD \
    $i \
    $START_TIME \
    $CONFUSION_START \
    $CONFUSION_DURATION"

    if [[ "$OSTYPE" == "darwin"* ]]; then
        osascript -e "tell application \"Terminal\" to do script \"$CMD\""
    else
        echo "Unsupported OS. Run manually: $CMD"
    fi
done

echo "All nodes launched successfully."
