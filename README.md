# Projeto TFD

* Phase 1:
The first phase involves implementing the basic protocol without considering failures

* Phase 2:
The second phase consists of the fault-tolerant implementation of the protocol and its
demonstrator, with nodes being delayed, losing epochs, and having crash-recovery capabilities.

## Dúvidas
- Como éq funciona a sincronização temporal dos epochs, sem haver um processo central.
- Como éq aparecem divergências
- Como eq funciona num estado inicial
- Como eq um bloco sucede o genesis

## Compilar
javac -d bin $(find src -name "*.java")

## Correr
java -cp bin tests.Node0
java -cp bin tests.Node1
java -cp bin tests.Node2