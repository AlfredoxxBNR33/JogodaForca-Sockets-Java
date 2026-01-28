package jogo;

import java.util.*;

/*
    Classe que implementa a lógica do jogo da forca multiplayer.

    Autores:
    - João Alfredo 
    - Lucas Rafael
    - João Fernando 
    - Kailane Eduarda
    - Guilherme Christian
 */

public class JogoForca {

    // Estado do jogo
    private String palavraSecreta;
    private StringBuilder palavraMascara;
    private int tentativasRestantes;
    private String letrasChutadas;
    private boolean jogoacabou;
    private String mensagemFinal;

    // Controle de turnos
    private int idJogadorAtual;
    private int totalJogadores;

    private String[] BANCO_PALAVRAS = {
            "JAVA", "PROGRAMACAO", "REDE", "SOCKET", "JOGO", "DESENVOLVIMENTO",
            "COMPUTADOR", "INTERNET", "ALGORITMO", "VARIAVEL", "FUNCAO", "CLASSE",
            "OBJETO", "HERANCA", "POLIMORFISMO", "ENCAPSULAMENTO", "ABSTRACAO",
            "INTERFACE", "PACOTE", "BIBLIOTECA", "FRAMEWORK", "COMPILADOR",
            "DEPURADOR", "EXCECAO", "METODO", "ATRIBUTO", "CONSTRUTOR",
            "DESTRUTOR", "MODIFICADOR", "ESTATICO", "FINAL", "PUBLICO",
            "PRIVADO", "PROTEGIDO", "IMPORT", "EXPORT", "SYNCHRONIZED",
            "THREAD", "PROCESSO", "MEMORIA", "ARQUIVO", "BANCO", "DADOS",
            "CONECAO", "SERVIDOR", "CLIENTE", "PROTOCOLO", "PACOTE", "PORTA",
            "ENDERECO", "IP", "DNS", "ROTEADOR", "SWITCH", "FIREWALL",
            "SEGURANCA", "CRIPTOGRAFIA", "AUTENTICACAO", "AUTORIZACAO",
            "TOKEN", "SESSION", "COOKIE", "CACHE", "LATENCIA", "BANDA",
            "LARGA", "WIRELESS", "CABO", "FIBRA", "OPTICA", "SATELITE",
            "NUVEM", "VIRTUALIZACAO", "CONTAINER", "DOCKER", "KUBERNETES",
            "MICROSERVICO", "MONOLITO", "ESCALABILIDADE", "DISPONIBILIDADE",
            "REDUNDANCIA", "BACKUP", "RESTORE", "RECUPERACAO", "FALHA",
            "LOG", "MONITORAMENTO", "ALERTA", "DASHBOARD", "ANALISE",
            "DADOS", "BIGDATA", "MACHINE", "LEARNING", "INTELIGENCIA",
            "ARTIFICIAL", "ROBOTICA", "AUTOMACAO", "INTEGRACAO", "CONTINUOUS",
            "DELIVERY", "DEPLOYMENT", "PIPELINE", "GIT", "BRANCH", "MERGE",
            "COMMIT", "PUSH", "PULL", "CLONE", "REPOSITORY", "TAG",
            "RELEASE", "ISSUE", "BUG", "FEATURE", "DOCUMENTACAO", "TESTE",
            "UNITARIO", "INTEGRACAO", "SISTEMA", "ACEITACAO", "REGRESSAO",
            "PERFORMANCE", "ESTRESSE", "CARGA", "USABILIDADE", "ACESSIBILIDADE",
            "RESPONSIVO", "FRONTEND", "BACKEND", "FULLSTACK", "API", "REST",
            "GRAPHQL", "SOAP", "JSON", "XML", "HTML", "CSS", "JAVASCRIPT",
            "TYPESCRIPT", "ANGULAR", "REACT", "VUE", "NODE", "SPRING",
            "DJANGO", "FLASK", "LARAVEL", "RUBY", "RAILS", "PHP", "PYTHON",
            "C", "CPP", "CSHARP", "RUST", "GO", "SWIFT", "KOTLIN", "OBJECTIVEC",
            "PERL", "SCALA", "HASKELL", "LISP", "ERLANG", "ELIXIR", "FORTRAN",
            "COBOL", "ASSEMBLY", "BASH", "POWERSHELL", "LINUX", "WINDOWS",
            "MACOS", "ANDROID", "IOS", "EMULADOR", "SIMULADOR", "DEBUG",
            "RELEASE", "PRODUCAO", "DESENVOLVIMENTO", "HOMOLOGACAO", "QA",
            "SUPORTE", "MANUTENCAO", "ATUALIZACAO", "UPGRADE", "MIGRACAO",
            "LEGADO", "MODERNO", "INOVACAO", "PROJETO", "PLANEJAMENTO",
            "SPRINT", "KANBAN", "SCRUM", "AGIL", "WATERFALL", "DOCUMENTO",
            "REQUISITO", "ESPECIFICACAO", "ANALISE", "DESIGN", "IMPLEMENTACAO",
            "VALIDACAO", "VERIFICACAO", "ENTREGA", "DEPLOY", "ROLLBACK",
            "ROLLFORWARD", "HOTFIX", "PATCH", "VERSAO", "RELEASE", "CICLO",
            "VIDA", "PRODUTO", "SERVICO", "CLIENTE", "USUARIO", "STAKEHOLDER",
            "EQUIPE", "GERENTE", "LIDER", "MEMBRO", "COLABORADOR", "PARCEIRO",
            "FORNECEDOR", "CONTRATO", "NEGOCIO", "MERCADO", "COMPETENCIA",
            "DIFERENCIAL", "VALOR", "CUSTO", "PRECO", "LUCRO", "RECEITA",
            "INVESTIMENTO", "RETORNO", "RISCO", "OPORTUNIDADE", "AMBIENTE",
            "CULTURA", "ORGANIZACAO", "ESTRATEGIA", "TATICAS", "OPERACAO"
    };

    public JogoForca(int totalJogadores) {
        this.totalJogadores = totalJogadores;
        iniciarNovoJogo();
    }

    public void iniciarNovoJogo() {
        this.palavraSecreta = BANCO_PALAVRAS[new Random().nextInt(BANCO_PALAVRAS.length)];
        this.palavraMascara = new StringBuilder("_".repeat(palavraSecreta.length()));
        this.tentativasRestantes = 6;
        this.letrasChutadas = "";
        this.jogoacabou = false;
        this.mensagemFinal = "";
        this.idJogadorAtual = 0; // Ai quando entrar vira 1
    }

    public String processarChute(String entrada) {
        if (entrada == null || entrada.isEmpty()) {
            return "Entrada inválida. Tente novamente.";
        }
        char letra = Character.toUpperCase(entrada.charAt(0));

        if (letrasChutadas.contains(String.valueOf(letra))) {
            return "Letra" + letra + " já foi chutada!"; // Ai nao muda de turno
        }

        letrasChutadas += letra + " ";
        boolean acertou = false;

        for (int i = 0; i < palavraSecreta.length(); i++) {
            if (palavraSecreta.charAt(i) == letra) {
                palavraMascara.setCharAt(i, letra);
                acertou = true;
            }
        }

        String retorno;
        if (acertou) {
            retorno = "Boa! A letra " + letra + " está na palavra.";
        } else {
            tentativasRestantes--;
            retorno = "Que pena! A letra " + letra + " não está na palavra.";
        }

        verificarFimdeJogo();
        if (!jogoacabou) {
            proximoJogador();
        }
        return retorno;
    }

    private void proximoJogador() {
        this.idJogadorAtual = (this.idJogadorAtual + 1) % totalJogadores;
    }

    private void verificarFimdeJogo() {
        if (palavraMascara.toString().equals(palavraSecreta)) {
            jogoacabou = true;
            mensagemFinal = "Parabéns! Jogador " + idJogadorAtual + " venceu! A palavra era: " + palavraSecreta;
        } else if (tentativasRestantes <= 0) {
            jogoacabou = true;
            mensagemFinal = "Fim de jogo! Todos perderam! A palavra era: " + palavraSecreta;
        }
    }

    // Areas dos getters para o negocio do TCP
    public String getMascara() {
        return palavraMascara.toString();
    }

    public int getTentativas() {
        return tentativasRestantes;
    }

    public String getLetrasChutadas() {
        return letrasChutadas;
    }

    public boolean isJogoAcabou() {
        return jogoacabou;
    }

    public String getMensagemFinal() {
        return mensagemFinal;
    }

    public int getIdJogadorAtual() {
        return idJogadorAtual;
    }

    public static void main(String[] args) {
        JogoForca jogo = new JogoForca(2);
        Scanner scanner = new Scanner(System.in);

        while (!jogo.isJogoAcabou()) {
            System.out.println("Jogador " + jogo.getIdJogadorAtual() + ", é sua vez!");
            System.out.println("Palavra: " + jogo.getMascara());
            System.out.println("Tentativas restantes: " + jogo.getTentativas());
            System.out.println("Letras chutadas: " + jogo.getLetrasChutadas());
            System.out.print("Digite uma letra: ");
            String chute = scanner.nextLine();
            String resultado = jogo.processarChute(chute);
            System.out.println(resultado);
            System.out.println();
        }

        System.out.println(jogo.getMensagemFinal());
        scanner.close();
    }
}
