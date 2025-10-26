#!/bin/bash
# Launch 5 Streamlet nodes in separate terminal windows (universal version)

NUM_NODES=5
CONSENSUS_THRESHOLD=2
START_DELAY=10


PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
CLASS_PATH="$PROJECT_DIR/bin"
MAIN_CLASS="streamlet.Streamlet"

START_TIME=$(( ($(date +%s%3N) + (START_DELAY*1000)) ))

echo " Launching $NUM_NODES Streamlet nodes from: $PROJECT_DIR"


if [ ! -d "$CLASS_PATH" ]; then
    echo " Error :  $CLASS_PATH não found ."
    echo " Compile javac -d bin src/streamlet/Streamlet.java"
    exit 1
fi


for ((i=0; i<$NUM_NODES; i++)); do
    CMD="cd $PROJECT_DIR && java -cp $CLASS_PATH $MAIN_CLASS $NUM_NODES $CONSENSUS_THRESHOLD $i $START_TIME"

    if [[ "$OSTYPE" == "linux-gnu"* ]]; then
        if command -v gnome-terminal &> /dev/null; then
            gnome-terminal -- bash -c "$CMD; exec bash"
        else
            x-terminal-emulator -e bash -c "$CMD; exec bash"
        fi
    elif [[ "$OSTYPE" == "darwin"* ]]; then
        osascript -e "tell application \"Terminal\" to do script \"$CMD\""
    else
        echo " Unsupported OS for automatic terminal launching. Run manually: $CMD"
    fi
done

echo "All nodes launched successfully."
