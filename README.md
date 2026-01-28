# Jogo da Forca Multiplayer

## a) Integrantes da equipe

- João Alfredo
- Lucas Rafael
- João Fernando
- Kailane Eduarda
- Guilherme Christian

## b) Descrição do jogo

Este projeto implementa um jogo da forca multiplayer em Java, onde três jogadores participam simultaneamente. O jogo é executado em modo cliente-servidor via TCP, permitindo que os jogadores se conectem ao servidor, confirmem sua participação e joguem em rodadas alternadas, tentando adivinhar a palavra secreta. O objetivo é acertar a palavra antes que as tentativas acabem.

## c) Instruções de como executar o projeto

1. Certifique-se de ter o Java instalado (JDK 8 ou superior).
2. Compile os arquivos Java:
   ```sh
   javac -d bin src/jogo/JogoForca.java src/rede/TCPServer.java src/rede/TCPClient.java
   ```
3. Inicie o servidor:
   ```sh
   java -cp bin rede.TCPServer
   ```
4. Em três terminais diferentes (ou em três computadores na mesma rede), inicie os clientes:
   ```sh
   java -cp bin rede.TCPClient
   ```
   (Repita este comando para cada jogador.)

## d) Instruções de como jogar

- Aguarde até que todos os três jogadores estejam conectados.
- Cada jogador deve digitar qualquer coisa para confirmar que está pronto.
- O jogo irá sortear uma palavra secreta.
- Na sua vez, digite uma letra para tentar adivinhar a palavra.
- O jogo mostra a palavra mascarada, as vidas restantes e as letras já usadas.
- Se acertar, a letra aparece na palavra; se errar, perde uma vida.
- O jogo termina quando a palavra é descoberta ou as tentativas acabam.
- Ao final, todos podem escolher jogar novamente ou encerrar.

---

