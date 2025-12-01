# README

## Group nº2
Diogo Carolino fc58169
Afonso Topa fc58248
Miguel Lourenço fc66202

## Java version
We developed the project using version 17, later versions will likely also work, but
old ones will probably not.

## Instructions for running
To compile, run `javac -d bin $(find src -name "*.java")`

To launch 5 terminals there's a few options, depending on the system:
- If tmux is available, run `run_tmux.sh`, outside of a tmux session.
- If using gnome-terminal, one can use `run.sh`
- On mac there's also `run_mac.sh`

The problem with simply running `java ...` is that the processes need a common date for
synchronization, which depends on the system.

## Limitations
- There are still a few things that haven't been decided, since they mainly pertain to
the second phase.
- There are a few null pointer exceptions that appear during execution, but since it's
probably related to the voting logic for the 2nd phase, we haven't looked into it yet.
