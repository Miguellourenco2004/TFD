# Projeto TFD

# Questions
## Po stor
* Definição da blockchain, paper vs enunciado
* Echo é dumb
* timeouts?
* Como éq funciona a sincronização temporal dos epochs, sem haver um processo central.
* whats the deal with Get block
* e suposto votar em proposes anyigos ou n?
* receber vote de propose que nao recebi

* Phase 1:
The first phase involves implementing the basic protocol without considering failures

* Phase 2:
The second phase consists of the fault-tolerant implementation of the protocol and its  
demonstrator, with nodes being delayed, losing epochs, and having crash-recovery capabilities.

## Compile
javac -d bin $(find src -name "*.java")

## Runs 5 terminals
All of this scripts will run 5 Nodes IDs (0, 1, 2, 3, 4) and they will use Ports (6000, 6001, 6002, 6003, 6004) with possibility to connect a Client to each
Node on the respective Node Port + 1000;
./run.sh      -> Only works on systems with gnome-terminal or x-terminal-emulator
./run_mac.sh  -> Only works on MacOS systems
./run_tmux.sh -> Only works on systems with tmux installed

## Running Client
XXXXXX

## Persistency
Running the Project will generate 2 files per Node, NodeID-blockchain.json and Node-IDblockchain.dot
For easier visualization we can run a program called "_Graphviz_" to generate a PNG from the .dot files
To generate PNG run $dot -Tpng {NodeID}blockchain.dot -o  {NodeID}blockchain.png

### Installing Graphviz
To visualize the Blockchain has an image we need _Graphviz_

#### Installing in Ubuntu:
$sudo apt update
$sudo apt install graphviz

## Organização temporaria
comm -> GroupCommuncation (so tem sockets e best-effort-broadcast), nao sabe nada mais do que isto
urb -> UniformReliableBroadcast (so tem o urb), nao sabe nada de blocos nem nada disso recebe Message e envia Message
entities -> Block, Transaction, etc.. so tem data types
streamlet -> Node (classe central), Blockchain, Manager dos rounds, algum algoritmo para calcular leader cenas necessarias para a logica e consenso do streamlet
tests -> onde estao classes com mains e cenas assim para fazermos testes e tentar correr coisas

### Explicação da escolha do tipo para representar blockchain nos nodes
Como o streamlet permite a criação de multiplos branches durante a execução é muito dificil se for uma lista acho que a melhor opção seria um mapa onde a Key é o ID do bloco e o Value é o bloco em si
Agora nisto surge um problema que é perdermos a velocidade para procurar valores usando a ideia de chain, para isso eu estava a pensar talvez criar em simultâneo uma list e ir mantendo as duas ao mesmo tempo, ainda nao tenho a certeza se é a melhor ideia ou nao mas tambem ainda falta implementar um método para manter a blockchain persistente
