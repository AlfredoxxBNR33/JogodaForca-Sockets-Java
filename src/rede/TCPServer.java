package rede;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import jogo.JogoForca;

/*
 Esse codigo foi baseado no codigo fornecido pelo professor David Alain
 que foi fornecido como material de apoio para a disciplina de Redes de Computadores.

    Modificações foram feitas para adaptar ao jogo da forca multiplayer.

    Autores da modificação:
    - João Alfredo 
    - Lucas Rafael
    - João Fernando 
    - Kailane Eduarda
    - Guilherme Christian
    
 */
public class TCPServer {

    private static ArrayList<Socket> sockets = new ArrayList<>();
    private static ArrayList<DataOutputStream> outputs = new ArrayList<>();
    private static ArrayList<BufferedReader> inputs = new ArrayList<>();

    public static void main(String[] args) throws Exception {

        final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        // Inicialização do servidor
        int porta = 6789;
        ServerSocket boasvindas = new ServerSocket(porta);
        System.out.println("[" + dtf.format(LocalDateTime.now()) + "]" + "Servidor TCP iniciado na porta " + porta);
        System.out.println("[" + dtf.format(LocalDateTime.now()) + "] Aguardando 3 conexões...");

        // Aguarda os 3 jogadores. Fica bloqueado até ter 3
        while (sockets.size() < 3) {
            Socket conexaoSocket = boasvindas.accept();

            // Guarda as conexões na lista
            sockets.add(conexaoSocket);
            outputs.add(new DataOutputStream(conexaoSocket.getOutputStream()));
            inputs.add(new BufferedReader(new InputStreamReader(conexaoSocket.getInputStream())));

            int idJogador = sockets.size();
            System.out.println("[" + dtf.format(LocalDateTime.now()) + "]" + "Jogador " + idJogador + " conectado.");
            outputs.get(idJogador - 1).writeBytes("Bem-vindo, Jogador " + idJogador + "!\n");

        }

        broadcast("Grupo formado! Iniciando sessão de jogo!");
        Boolean jogoAtivo = true;
        try {
            // Aqui vai ser o loop da sessãoo do jogo
            while (jogoAtivo) {
                broadcast("------------------------------------------------\n");
                broadcast("NOVA PARTIDA! Todos devem confirmar para iniciar.\n");

                for (int i = 0; i < 3; i++) {

                    DataOutputStream out = outputs.get(i);
                    BufferedReader in = inputs.get(i);

                    out.writeBytes("[INPUT] Digite 'sim' para confirmar que está pronto: \n");
                    String resposta = in.readLine(); // Aqui o servidor espera a resposta do cliente

                    // Nota: Como eu nao sei oque o jogador pode responder aqui, eu nao vou validar
                    // se ele digitou "sim" mesmo. Se ele respondeu algo é porque ele esta prestando
                    // atenção não é mesmo?
                    if (resposta == null) {
                        System.out.println("Jogador " + i + " desconectou.");
                        jogoAtivo = false;
                        break;
                    }
                    broadcast("Jogador " + (i + 1) + " está pronto.");
                }

                broadcast("Todos prontos! Que comece o jogo!");

                // Aqui realmente inicia o jogo, tudo do zero.
                JogoForca jogo = new JogoForca(3);
                boolean jogoRodando = true;

                // Loop do jogo
                while (jogoRodando) {

                    // Prepara a vez
                    int vezJogador = jogo.getIdJogadorAtual();

                    // Monta o texto bonito
                    String placar = "\n-----------------------------------\n" +
                            "PALAVRA: " + jogo.getMascara() + "\n" +
                            "VIDAS: " + jogo.getTentativas() + "\n" +
                            "LETRAS USADAS: " + jogo.getLetrasChutadas() + "\n" +
                            "VEZ DO JOGADOR " + (vezJogador + 1) + "\n" +
                            "-----------------------------------\n";

                    broadcast(placar);

                    // Pede a letra para o player da vez
                    DataOutputStream outAtual = outputs.get(vezJogador);
                    BufferedReader inAtual = inputs.get(vezJogador);

                    outAtual.writeBytes("[INPUT] Sua vez! Digite uma letra: \n");

                    // O servidor trava aqui esperando o input do jogador
                    String chute = inAtual.readLine();

                    if (chute == null) {
                        System.out.println("Jogador " + vezJogador + " desconectou.");
                        broadcast("Jogador " + vezJogador + " desconectou. Fim de jogo.\n");
                        break;
                    }

                    System.out.println("Jogador " + (vezJogador + 1) + " chutou: " + chute);
                    // Processa o chute
                    String resultado = jogo.processarChute(chute); // "Acertou", "Errou", etc
                    broadcast("RESULTADO: Jogador " + (vezJogador + 1) + " chutou '" + chute + "' -> " + resultado
                            + "\n");

                    // Verifica se o jogo acabou
                    if (jogo.isJogoAcabou()) {
                        broadcast("\n===================================\n");
                        broadcast(jogo.getMensagemFinal()); // "Vitoria" ou "Derrota"
                        broadcast("\n===================================\n");
                        jogoRodando = false;
                    }

                }

                if (!jogoAtivo) {
                    broadcast("Algum jogador caiu da partida, encerrando sessão.");
                    break;
                }

                broadcast("Jogar novamente?");

                int respostasSim = 0;
                for (int i = 0; i < 3; i++) {

                    DataOutputStream out = outputs.get(i);
                    BufferedReader in = inputs.get(i);

                    out.writeBytes("[INPUT] Digite 'sim' para jogar novamente ou 'nao' para sair: \n");
                    String resposta = in.readLine();
                    if (resposta != null && resposta.equalsIgnoreCase("sim")) {
                        respostasSim++;
                        broadcast("Jogador " + (i + 1) + " quer jogar denovo!");
                    } else {
                        broadcast("Jogador " + (i + 1) + " não quer jogar denovo.");
                    }
                }

                if (respostasSim == 3) {
                    broadcast("Todos aceitaram! Reiniciando o jogo em 3 segundos...\n");
                    Thread.sleep(3000); // Dá um tempo pro pessoal respirar
                    // O loop 'while (sessaoAtiva)' vai rodar de novo e criar 'new JogoForca()'
                } else {
                    broadcast("Um ou mais jogadores encerraram. Fechando conexoes.\n");
                    jogoAtivo = false; // Isso quebra o loop principal e vai para o close()
                }

            }
        } catch (Exception e) {
            broadcast("Ocorreu algum erro interno ou alguem desconectou. " + e);
            System.out.println("Encerrando servidor.");
            for (Socket s : sockets)
                s.close();
            boasvindas.close();
        }
        // E morreu
        System.out.println("Encerrando servidor.");
        for (Socket s : sockets)
            s.close();
        boasvindas.close();

    }

    private static void broadcast(String msg) {
        for (DataOutputStream out : outputs) {
            try {
                out.writeBytes(msg + "\n");
            } catch (Exception e) {
            }
        }
    }

}
