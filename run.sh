#!/bin/bash
# Launch 5 Streamlet nodes in separate terminal windows

NUM_NODES=5
CONSENSUS_THRESHOLD=2
CLASS_PATH="bin"
MAIN_CLASS="streamlet.Streamlet"

echo "Launching $NUM_NODES Streamlet nodes..."

for ((i=0; i<$NUM_NODES; i++)); do
    CMD="java -cp $CLASS_PATH $MAIN_CLASS $NUM_NODES $CONSENSUS_THRESHOLD $i"

    if [[ "$OSTYPE" == "linux-gnu"* ]]; then
        if command -v gnome-terminal &> /dev/null; then
            gnome-terminal -- bash -c "$CMD; exec bash"
        else
            x-terminal-emulator -e bash -c "$CMD; exec bash"
        fi
    elif [[ "$OSTYPE" == "darwin"* ]]; then
        osascript -e "tell application \"Terminal\" to do script \"$CMD\""
    else
        echo "Unsupported OS for automatic terminal launching. Run manually: $CMD"
    fi
done

echo "All nodes launched."
