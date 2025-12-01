#!/usr/bin/env bash

echo "Generating blockchain PNG images from DOT files..."

# Check if Graphviz is installed
if ! command -v dot &> /dev/null; then
    echo "Error: Graphviz 'dot' command is not installed."
    echo "Install using: sudo apt install graphviz"
    exit 1
fi

# Loop through node IDs 0 to 4
for i in {0..4}; do
    DOT_FILE="${i}-blockchain.dot"
    PNG_FILE="${i}-blockchain.png"

    if [ -f "$DOT_FILE" ]; then
        echo "Converting $DOT_FILE → $PNG_FILE"
        dot -Tpng "$DOT_FILE" -o "$PNG_FILE"
        echo "Done: $PNG_FILE"
    else
        echo "Skipping Node $i — file '$DOT_FILE' not found"
    fi
done

echo "All conversions complete!"
