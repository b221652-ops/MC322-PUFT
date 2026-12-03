package puft.controle;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import puft.estrategia.EstrategiaBot;
import puft.estrategia.EstrategiaPontuacao;
import puft.excecao.BancoDePerguntasException;
import puft.excecao.PartidaInvalidaException;
import puft.excecao.PuftException;
import puft.modelo.Categoria;
import puft.modelo.Jogador;
import puft.modelo.Partida;
import puft.modelo.Personagem;
import puft.modelo.Pergunta;
import puft.modelo.Resposta;
import puft.modelo.Rodada;
import puft.modelo.StatusPartida;
import puft.persistencia.BancoDePerguntas;
import puft.persistencia.Ranking;
import puft.persistencia.RepositorioPartidas;

/**
 * Liga a interface gráfica à lógica do jogo. A tela só conversa com esta classe, que cuida do banco
 * de perguntas, do ranking, das partidas salvas e da partida em andamento (incluindo a vez do computador).
 */
public class ControladorJogo {
    public static final int TAMANHO_MAX_NOME = 20;
    private static final String ARQUIVO_PERGUNTAS = "perguntas.txt";
    private static final String ARQUIVO_RANKING = "ranking.txt";
    private static final String PASTA_PARTIDAS = "partidas";
    private static final String RECURSO_PADRAO = "/perguntas_padrao.txt";

    private final BancoDePerguntas banco;
    private final Ranking ranking;
    private final RepositorioPartidas repositorio;
    private final Random aleatorio;
    private Partida partidaAtual;
    private boolean resultadoRegistrado;
    private String mensagem = "";
    /** Resultados da rodada em andamento; só são mostrados quando todos já responderam. */
    private final List<String> resultadosDaRodada = new ArrayList<>();
    private final List<String> historico = new ArrayList<>();

    public ControladorJogo(String pastaDados) throws BancoDePerguntasException {
        this(pastaDados, new Random());
    }

    public ControladorJogo(String pastaDados, Random aleatorio) throws BancoDePerguntasException {
        this.aleatorio = aleatorio;
        Path pasta = Paths.get(pastaDados);
        try {
            Files.createDirectories(pasta);
            Path perguntas = pasta.resolve(ARQUIVO_PERGUNTAS);
            if (!Files.exists(perguntas)) {
                copiarPerguntasPadrao(perguntas);
            }
        } catch (IOException e) {
            throw new BancoDePerguntasException("Não foi possível preparar a pasta de dados: " + e.getMessage());
        }
        this.banco = new BancoDePerguntas(pasta.resolve(ARQUIVO_PERGUNTAS).toString(), aleatorio);
        this.ranking = new Ranking(pasta.resolve(ARQUIVO_RANKING).toString());
        this.repositorio = new RepositorioPartidas(pasta.resolve(PASTA_PARTIDAS).toString());
        banco.carregar();
        atualizarPerguntasPadraoAntigas(pasta);
        ranking.carregar();
    }

    /** Bancos criados por versões antigas tinham perguntas verdadeiro/falso e numéricas: troca pelas de alternativas. */
    private void atualizarPerguntasPadraoAntigas(Path pasta) throws BancoDePerguntasException {
        try {
            Path temporario = Files.createTempFile(pasta, "padrao", ".txt");
            try {
                copiarPerguntasPadrao(temporario);
                BancoDePerguntas padrao = new BancoDePerguntas(temporario.toString(), aleatorio);
                padrao.carregar();
                if (banco.atualizarPerguntasAntigas(padrao.getPerguntas()) > 0) {
                    banco.salvar();
                }
            } finally {
                Files.deleteIfExists(temporario);
            }
        } catch (IOException e) {
            throw new BancoDePerguntasException("Não foi possível atualizar as perguntas padrão: " + e.getMessage());
        }
    }

    private static void copiarPerguntasPadrao(Path destino) throws IOException, BancoDePerguntasException {
        try (InputStream in = ControladorJogo.class.getResourceAsStream(RECURSO_PADRAO)) {
            if (in == null) {
                throw new BancoDePerguntasException("O banco de perguntas padrão não foi encontrado no programa.");
            }
            Files.copy(in, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    // ---------- cadastro de jogadores e início da partida ----------

    /** Cria um jogador humano, validando o nome. */
    public Jogador cadastrarJogador(String nome, Personagem personagem) throws PartidaInvalidaException {
        return new Jogador(validarNome(nome), validarPersonagem(personagem));
    }

    /** Cria um jogador controlado pelo computador. */
    public Jogador cadastrarComputador(String nome, Personagem personagem, EstrategiaBot bot)
            throws PartidaInvalidaException {
        if (bot == null) {
            throw new PartidaInvalidaException("Escolha o nível do computador.");
        }
        return new Jogador(validarNome(nome), validarPersonagem(personagem), bot);
    }

    private static String validarNome(String nome) throws PartidaInvalidaException {
        if (nome == null || nome.isBlank()) {
            throw new PartidaInvalidaException("O nome do jogador não pode ser vazio.");
        }
        String limpo = nome.trim();
        if (limpo.length() > TAMANHO_MAX_NOME || limpo.contains("|")) {
            throw new PartidaInvalidaException(
                    "O nome deve ter até " + TAMANHO_MAX_NOME + " caracteres e não pode conter \"|\".");
        }
        return limpo;
    }

    private static Personagem validarPersonagem(Personagem personagem) throws PartidaInvalidaException {
        if (personagem == null) {
            throw new PartidaInvalidaException("Escolha um personagem para cada jogador.");
        }
        return personagem;
    }

    public void iniciarPartida(List<Jogador> jogadores, List<Categoria> categorias, int rodadas,
            EstrategiaPontuacao regra) throws PuftException {
        Partida nova = new Partida((int) (System.currentTimeMillis() / 1000), rodadas, categorias, regra);
        for (Jogador j : jogadores) {
            j.getPersonagem().reiniciar();
            nova.adicionarJogador(j);
        }
        nova.definirPerguntas(banco.sortear(nova.getCategorias(), rodadas));
        nova.iniciar();
        partidaAtual = nova;
        resultadoRegistrado = false;
        historico.clear();
        resultadosDaRodada.clear();
        mensagem = "Partida iniciada! Boa sorte.";
        avancarComputador();
    }

    // ---------- jogada ----------

    /**
     * Responde à pergunta pelo jogador da vez.
     *
     * @return true se acertou. Se errou e o Mecânico concedeu nova tentativa, devolve false e a vez continua.
     */
    public boolean responder(String texto, double tempoSegundos) throws PuftException {
        Jogador jogador = exigirVezDeHumano();
        Rodada rodada = partidaAtual.getRodadaCorrente();
        boolean acertou = rodada.getPergunta().verificar(texto);
        if (!acertou && jogador.getPersonagem().aoErrar()) {
            mensagem = "Resposta errada, mas o " + jogador.getPersonagem().getNome()
                    + " consertou o erro: tente de novo!";
            return false;
        }
        Resposta resposta = new Resposta(jogador, texto, tempoSegundos);
        int rodadaAntes = partidaAtual.getRodadaAtual();
        String certa = rodada.getPergunta().getRespostaCorreta();
        int pontos = partidaAtual.registrarResposta(jogador, resposta);
        String linha = (acertou ? "Acertou! " : "Errou. ") + formatarPontos(pontos);
        resultadosDaRodada.add(jogador.getNome() + ": " + linha);
        registrarHistorico(jogador.getNome() + ": " + (acertou ? "Acertou! " : "Errou. A resposta certa era: " + certa + ". ")
                + formatarPontos(pontos));
        avancarComputador();
        atualizarMensagemDaRodada(rodadaAntes, certa);
        return acertou;
    }

    /** O jogador da vez passa a pergunta, com penalidade de pontos. */
    public void pularPergunta() throws PuftException {
        Jogador jogador = exigirVezDeHumano();
        int rodadaAntes = partidaAtual.getRodadaAtual();
        String certa = partidaAtual.getRodadaCorrente().getPergunta().getRespostaCorreta();
        int pontos = partidaAtual.registrarResposta(jogador, Resposta.pular(jogador));
        String linha = "Pergunta pulada. " + formatarPontos(pontos);
        resultadosDaRodada.add(jogador.getNome() + ": " + linha);
        registrarHistorico(jogador.getNome() + ": " + linha);
        avancarComputador();
        atualizarMensagemDaRodada(rodadaAntes, certa);
    }

    /** Aciona o poder especial do personagem do jogador da vez. */
    public void usarPoderAtual() throws PuftException {
        Jogador jogador = exigirVezDeHumano();
        Rodada rodada = partidaAtual.getRodadaCorrente();
        if (!jogador.getPersonagem().podeUsarPoder()) {
            mensagem = "O poder do " + jogador.getPersonagem().getNome() + " já acabou.";
            return;
        }
        Personagem.Efeito efeito = jogador.getPersonagem().usarPoder(rodada, jogador);
        switch (efeito) {
            case PULAR_SEM_PENALIDADE:
                partidaAtual.registrarResposta(jogador, Resposta.pular(jogador, true));
                mensagem = jogador.getPersonagem().getNome() + " driblou a pergunta: pulou sem perder pontos.";
                registrarHistorico(jogador.getNome() + ": " + mensagem);
                avancarComputador();
                break;
            case ALTERNATIVA_ELIMINADA:
                mensagem = "Uma alternativa errada foi cortada!";
                break;
            default:
                mensagem = "O poder não pode ser usado agora (ele age sozinho ou não serve para esta pergunta).";
                break;
        }
    }

    private Jogador exigirVezDeHumano() throws PartidaInvalidaException {
        if (partidaAtual == null || partidaAtual.getStatus() != StatusPartida.EM_ANDAMENTO) {
            throw new PartidaInvalidaException("Não há partida em andamento.");
        }
        Jogador jogador = partidaAtual.getJogadorDaVez();
        if (!jogador.ehHumano()) {
            throw new PartidaInvalidaException("É a vez do computador.");
        }
        return jogador;
    }

    /**
     * Enquanto a rodada não acabou, ninguém vê se os outros acertaram (nem pontos): só "resposta registrada".
     * Ao fim da rodada, mostra a resposta certa e o resultado de todos.
     */
    private void atualizarMensagemDaRodada(int rodadaAntes, String respostaCerta) {
        boolean terminou = partidaAtual.getRodadaAtual() != rodadaAntes
                || partidaAtual.getStatus() == StatusPartida.FINALIZADA;
        if (terminou) {
            mensagem = "Fim da rodada! A resposta certa era: " + respostaCerta + ".  "
                    + String.join("  |  ", resultadosDaRodada);
            resultadosDaRodada.clear();
        } else {
            mensagem = "Resposta registrada! Passe para o próximo jogador (sem espiar).";
        }
    }

    /** Faz o computador jogar enquanto for a vez dele e, ao fim da partida, registra o ranking. */
    private void avancarComputador() throws PuftException {
        while (partidaAtual.getStatus() == StatusPartida.EM_ANDAMENTO && !partidaAtual.getJogadorDaVez().ehHumano()) {
            Jogador bot = partidaAtual.getJogadorDaVez();
            Pergunta pergunta = partidaAtual.getRodadaCorrente().getPergunta();
            String texto = bot.getEstrategiaBot().escolherResposta(pergunta);
            double tempo = bot.getEstrategiaBot().getTempoMedio() * (0.5 + aleatorio.nextDouble());
            int pontos = partidaAtual.registrarResposta(bot, new Resposta(bot, texto, tempo));
            registrarHistorico(bot.getNome() + " (computador) respondeu \"" + texto + "\": " + formatarPontos(pontos));
            resultadosDaRodada.add(bot.getNome() + " (computador): "
                    + (pergunta.verificar(texto) ? "Acertou! " : "Errou. ") + formatarPontos(pontos));
        }
        if (partidaAtual.getStatus() == StatusPartida.FINALIZADA && !resultadoRegistrado) {
            resultadoRegistrado = true;
            for (Jogador j : partidaAtual.getJogadores()) {
                ranking.registrar(j);
            }
            ranking.salvar();
        }
    }

    private static String formatarPontos(int pontos) {
        return pontos > 0 ? "+" + pontos + " pontos." : pontos < 0 ? pontos + " pontos." : "Nenhum ponto.";
    }

    private void registrarHistorico(String linha) {
        historico.add(linha);
    }

    // ---------- partidas salvas ----------

    public void salvarPartida(String nome) throws PuftException {
        if (partidaAtual == null) {
            throw new PartidaInvalidaException("Não há partida para salvar.");
        }
        repositorio.salvar(partidaAtual, nome);
        mensagem = "Partida salva como \"" + nome.trim() + "\".";
    }

    public List<String> listarPartidasSalvas() {
        return repositorio.listar();
    }

    public void carregarPartida(String nome) throws PuftException {
        Partida carregada = repositorio.carregar(nome, banco.getPerguntas());
        partidaAtual = carregada;
        resultadoRegistrado = carregada.getStatus() == StatusPartida.FINALIZADA;
        historico.clear();
        resultadosDaRodada.clear();
        mensagem = "Partida retomada. Continue de onde parou!";
        avancarComputador();
    }

    // ---------- perguntas e ranking ----------

    public void cadastrarPergunta(Pergunta pergunta) throws PuftException {
        banco.adicionar(pergunta);
        banco.salvar();
        mensagem = "Pergunta cadastrada!";
    }

    public int proximoIdPergunta() {
        return banco.proximoId();
    }

    public int contarPerguntas(Categoria categoria) {
        return banco.contarPorCategoria(categoria);
    }

    public List<Jogador> getRankingTop(int n) {
        return ranking.top(n);
    }

    // ---------- consulta do estado, para a tela ----------

    public Partida getPartidaAtual() {
        return partidaAtual;
    }

    public boolean existePartidaEmAndamento() {
        return partidaAtual != null && partidaAtual.getStatus() == StatusPartida.EM_ANDAMENTO;
    }

    public boolean partidaFinalizada() {
        return partidaAtual != null && partidaAtual.getStatus() == StatusPartida.FINALIZADA;
    }

    public Jogador getJogadorDaVez() {
        return partidaAtual == null ? null : partidaAtual.getJogadorDaVez();
    }

    public Pergunta getPerguntaAtual() {
        if (partidaAtual == null || partidaAtual.getRodadaCorrente() == null) {
            return null;
        }
        return partidaAtual.getRodadaCorrente().getPergunta();
    }

    /** Índices das alternativas que o Chef cortou para o jogador da vez. */
    public Set<Integer> getAlternativasOcultas() {
        Jogador vez = getJogadorDaVez();
        if (vez == null || partidaAtual.getRodadaCorrente() == null) {
            return Collections.emptySet();
        }
        return partidaAtual.getRodadaCorrente().getAlternativasOcultas(vez);
    }

    public String getMensagem() {
        return mensagem;
    }

    public List<String> getHistorico() {
        return Collections.unmodifiableList(historico);
    }
}
