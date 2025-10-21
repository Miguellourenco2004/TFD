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

## Pa nos
  * 

* Phase 1:
The first phase involves implementing the basic protocol without considering failures

* Phase 2:
The second phase consists of the fault-tolerant implementation of the protocol and its  
demonstrator, with nodes being delayed, losing epochs, and having crash-recovery capabilities.

## Compilar
javac -d bin $(find src -name "*.java")

## Correr
java -cp bin tests.Node0
java -cp bin tests.Node1
java -cp bin tests.Node2

## Correr 5 terminais
./run.sh

## Organização temporaria
comm -> GroupCommuncation (so tem sockets e best-effort-broadcast), nao sabe nada mais do que isto
urb -> UniformReliableBroadcast (so tem o urb), nao sabe nada de blocos nem nada disso recebe Message e envia Message
entities -> Block, Transaction, etc.. so tem data types
streamlet -> Node (classe central), Blockchain, Manager dos rounds, algum algoritmo para calcular leader cenas necessarias para a logica e consenso do streamlet
tests -> onde estao classes com mains e cenas assim para fazermos testes e tentar correr coisas

### Explicação da escolha do tipo para representar blockchain nos nodes
Como o streamlet permite a criação de multiplos branches durante a execução é muito dificil se for uma lista acho que a melhor opção seria um mapa onde a Key é o ID do bloco e o Value é o bloco em si
Agora nisto surge um problema que é perdermos a velocidade para procurar valores usando a ideia de chain, para isso eu estava a pensar talvez criar em simultâneo uma list e ir mantendo as duas ao mesmo tempo, ainda nao tenho a certeza se é a melhor ideia ou nao mas tambem ainda falta implementar um método para manter a blockchain persistente
