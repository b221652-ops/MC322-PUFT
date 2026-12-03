package puft.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import puft.estrategia.EstrategiaPontuacao;
import puft.excecao.PartidaInvalidaException;

/**
 * Uma partida: jogadores (1 a 4), rodadas de perguntas e a regra de pontuação.
 * Em cada rodada, todos os jogadores respondem à mesma pergunta, um de cada vez.
 */
public class Partida implements Persistivel {
    public static final int MIN_JOGADORES = 1;
    public static final int MAX_JOGADORES = 4;

    private final int id;
    private final int totalRodadas;
    private int rodadaAtual;
    private int indiceVez;
    private StatusPartida status = StatusPartida.CONFIGURANDO;
    private final List<Categoria> categorias;
    private final List<Jogador> jogadores = new ArrayList<>();
    private final List<Rodada> rodadas = new ArrayList<>();
    private final List<Pergunta> perguntasSorteadas = new ArrayList<>();
    private final EstrategiaPontuacao estrategiaPontuacao;

    public Partida(int id, int totalRodadas, List<Categoria> categorias, EstrategiaPontuacao regra)
            throws PartidaInvalidaException {
        if (totalRodadas <= 0) {
            throw new PartidaInvalidaException("A partida precisa de ao menos 1 rodada.");
        }
        if (categorias == null || categorias.isEmpty()) {
            throw new PartidaInvalidaException("Escolha ao menos uma categoria.");
        }
        if (regra == null) {
            throw new PartidaInvalidaException("Escolha uma regra de pontuação.");
        }
        this.id = id;
        this.totalRodadas = totalRodadas;
        this.categorias = new ArrayList<>(EnumSet.copyOf(categorias));
        this.estrategiaPontuacao = regra;
    }

    public void adicionarJogador(Jogador jogador) throws PartidaInvalidaException {
        if (status != StatusPartida.CONFIGURANDO) {
            throw new PartidaInvalidaException("Não é possível adicionar jogadores depois que a partida começou.");
        }
        if (jogador == null) {
            throw new PartidaInvalidaException("Jogador inválido.");
        }
        if (jogadores.size() >= MAX_JOGADORES) {
            throw new PartidaInvalidaException("A partida aceita no máximo " + MAX_JOGADORES + " jogadores.");
        }
        for (Jogador existente : jogadores) {
            if (existente.getNome().equalsIgnoreCase(jogador.getNome())) {
                throw new PartidaInvalidaException("Já existe um jogador chamado \"" + jogador.getNome() + "\".");
            }
            if (existente.getPersonagem().getTipo().equals(jogador.getPersonagem().getTipo())) {
                throw new PartidaInvalidaException("O personagem " + jogador.getPersonagem().getNome()
                        + " já foi escolhido por " + existente.getNome() + ".");
            }
        }
        jogadores.add(jogador);
    }

    /** Define as perguntas das rodadas (uma por rodada) antes de iniciar. */
    public void definirPerguntas(List<Pergunta> sorteadas) throws PartidaInvalidaException {
        if (status != StatusPartida.CONFIGURANDO) {
            throw new PartidaInvalidaException("As perguntas só podem ser definidas antes de iniciar a partida.");
        }
        if (sorteadas == null || sorteadas.size() != totalRodadas) {
            throw new PartidaInvalidaException("São necessárias exatamente " + totalRodadas + " perguntas.");
        }
        perguntasSorteadas.clear();
        perguntasSorteadas.addAll(sorteadas);
    }

    public void iniciar() throws PartidaInvalidaException {
        if (status != StatusPartida.CONFIGURANDO) {
            throw new PartidaInvalidaException("A partida já foi iniciada.");
        }
        if (jogadores.size() < MIN_JOGADORES || jogadores.size() > MAX_JOGADORES) {
            throw new PartidaInvalidaException("A partida precisa de 1 a " + MAX_JOGADORES + " jogadores.");
        }
        boolean temHumano = false;
        for (Jogador j : jogadores) {
            temHumano |= j.ehHumano();
        }
        if (!temHumano) {
            throw new PartidaInvalidaException("A partida precisa de ao menos um jogador humano.");
        }
        if (perguntasSorteadas.size() != totalRodadas) {
            throw new PartidaInvalidaException("As perguntas da partida ainda não foram definidas.");
        }
        status = StatusPartida.EM_ANDAMENTO;
        proximaRodada();
    }

    /** Abre a rodada seguinte, com a próxima pergunta sorteada. */
    public Rodada proximaRodada() throws PartidaInvalidaException {
        if (status != StatusPartida.EM_ANDAMENTO) {
            throw new PartidaInvalidaException("A partida não está em andamento.");
        }
        if (rodadaAtual >= totalRodadas) {
            throw new PartidaInvalidaException("Todas as rodadas já foram jogadas.");
        }
        Rodada r = new Rodada(rodadaAtual + 1, perguntasSorteadas.get(rodadaAtual));
        rodadas.add(r);
        rodadaAtual++;
        indiceVez = 0;
        return r;
    }

    /**
     * Registra a resposta (ou pulo) do jogador da vez, calcula e soma os pontos e passa a vez.
     *
     * @return pontos ganhos (ou perdidos, se negativos) nesta resposta
     */
    public int registrarResposta(Jogador jogador, Resposta resposta) throws PartidaInvalidaException {
        if (status != StatusPartida.EM_ANDAMENTO) {
            throw new PartidaInvalidaException("A partida não está em andamento.");
        }
        if (jogador != getJogadorDaVez()) {
            throw new PartidaInvalidaException("Não é a vez de " + jogador.getNome() + ".");
        }
        Rodada rodada = getRodadaCorrente();
        if (!resposta.isPulada()) {
            resposta.marcarCorreta(rodada.getPergunta().verificar(resposta.getTexto()));
        }
        int pontos = estrategiaPontuacao.calcular(rodada.getPergunta(), resposta, jogador);
        pontos = jogador.getPersonagem().ajustarPontos(pontos, resposta);
        jogador.somarPontos(pontos);
        rodada.adicionarResposta(resposta);

        indiceVez++;
        if (indiceVez >= jogadores.size()) {
            if (rodadaAtual >= totalRodadas) {
                encerrar();
            } else {
                proximaRodada();
            }
        }
        return pontos;
    }

    public void encerrar() throws PartidaInvalidaException {
        if (status == StatusPartida.FINALIZADA) {
            throw new PartidaInvalidaException("A partida já foi encerrada.");
        }
        status = StatusPartida.FINALIZADA;
    }

    /** Jogadores do primeiro ao último colocado. */
    public List<Jogador> getPlacar() {
        List<Jogador> ordenados = new ArrayList<>(jogadores);
        Collections.sort(ordenados);
        return ordenados;
    }

    /** Todos os jogadores com a pontuação máxima (mais de um, em caso de empate). */
    public List<Jogador> getVencedores() {
        List<Jogador> placar = getPlacar();
        List<Jogador> vencedores = new ArrayList<>();
        if (placar.isEmpty()) {
            return vencedores;
        }
        int maximo = placar.get(0).getPontos();
        for (Jogador j : placar) {
            if (j.getPontos() == maximo) {
                vencedores.add(j);
            }
        }
        return vencedores;
    }

    /** Primeiro colocado (em empate, o primeiro na ordem do placar); nulo se não há jogadores. */
    public Jogador getVencedor() {
        List<Jogador> v = getVencedores();
        return v.isEmpty() ? null : v.get(0);
    }

    public Jogador getJogadorDaVez() {
        if (status != StatusPartida.EM_ANDAMENTO) {
            return null;
        }
        return jogadores.get(indiceVez);
    }

    public Rodada getRodadaCorrente() {
        return rodadas.isEmpty() ? null : rodadas.get(rodadas.size() - 1);
    }

    public int getId() {
        return id;
    }

    public StatusPartida getStatus() {
        return status;
    }

    public int getRodadaAtual() {
        return rodadaAtual;
    }

    public int getTotalRodadas() {
        return totalRodadas;
    }

    public List<Jogador> getJogadores() {
        return Collections.unmodifiableList(jogadores);
    }

    public List<Categoria> getCategorias() {
        return Collections.unmodifiableList(categorias);
    }

    public EstrategiaPontuacao getEstrategiaPontuacao() {
        return estrategiaPontuacao;
    }

    public List<Pergunta> getPerguntasSorteadas() {
        return Collections.unmodifiableList(perguntasSorteadas);
    }

    /**
     * Formato: P|id|totalRodadas|rodadaAtual|indiceVez|STATUS|CAT;CAT|regra|idPergunta;idPergunta
     */
    @Override
    public String paraLinha() {
        StringBuilder cats = new StringBuilder();
        for (Categoria c : categorias) {
            cats.append(cats.length() == 0 ? "" : ";").append(c.name());
        }
        StringBuilder ids = new StringBuilder();
        for (Pergunta p : perguntasSorteadas) {
            ids.append(ids.length() == 0 ? "" : ";").append(p.getId());
        }
        return String.join("|", "P", String.valueOf(id), String.valueOf(totalRodadas), String.valueOf(rodadaAtual),
                String.valueOf(indiceVez), status.name(), cats.toString(), estrategiaPontuacao.getNome(),
                ids.toString());
    }

    /** Devolve ao estado da regra uma entrada lida do arquivo (por exemplo, a sequência de acertos de um jogador). */
    public void restaurarEstadoDaRegra(String chave, int valor) {
        estrategiaPontuacao.restaurar(chave, valor);
    }

    /** Estado interno da regra de pontuação (por exemplo, as sequências de acertos), para salvar junto. */
    public Map<String, Integer> getEstadoDaRegra() {
        return estrategiaPontuacao.estado();
    }

    /**
     * Fábrica: reconstrói a partida a partir da linha {@code P|...}. Os jogadores são
     * acrescentados depois, com {@link #restaurarJogador(Jogador)}.
     *
     * @param todasAsPerguntas perguntas conhecidas, para ligar os identificadores gravados
     */
    public static Partida deLinha(String linha, List<Pergunta> todasAsPerguntas) throws PartidaInvalidaException {
        String[] c = linha == null ? new String[0] : linha.split("\\|", -1);
        if (c.length < 9 || !c[0].equals("P")) {
            throw new PartidaInvalidaException("Linha de partida inválida: \"" + linha + "\"");
        }
        try {
            List<Categoria> cats = new ArrayList<>();
            for (String s : c[6].split(";")) {
                cats.add(Categoria.valueOf(s.trim()));
            }
            Partida p = new Partida(Integer.parseInt(c[1].trim()), Integer.parseInt(c[2].trim()), cats,
                    EstrategiaPontuacao.porNome(c[7]));
            p.rodadaAtual = Integer.parseInt(c[3].trim());
            p.indiceVez = Integer.parseInt(c[4].trim());
            p.status = StatusPartida.valueOf(c[5].trim());
            for (String idTexto : c[8].split(";")) {
                if (idTexto.isBlank()) {
                    continue;
                }
                int idPergunta = Integer.parseInt(idTexto.trim());
                Pergunta achada = null;
                for (Pergunta candidata : todasAsPerguntas) {
                    if (candidata.getId() == idPergunta) {
                        achada = candidata;
                    }
                }
                if (achada == null) {
                    throw new PartidaInvalidaException("A pergunta " + idPergunta
                            + " da partida salva não existe mais no banco de perguntas.");
                }
                p.perguntasSorteadas.add(achada);
            }
            p.validarRestauracao();
            return p;
        } catch (IllegalArgumentException e) {
            throw new PartidaInvalidaException("Partida salva com valores inválidos: \"" + linha + "\"");
        }
    }

    private void validarRestauracao() throws PartidaInvalidaException {
        boolean coerente = perguntasSorteadas.size() == totalRodadas && rodadaAtual >= 0 && rodadaAtual <= totalRodadas;
        if (status == StatusPartida.EM_ANDAMENTO) {
            coerente &= rodadaAtual >= 1 && indiceVez >= 0;
        }
        if (!coerente) {
            throw new PartidaInvalidaException("O arquivo da partida salva está inconsistente.");
        }
        if (status == StatusPartida.EM_ANDAMENTO) {
            rodadas.add(new Rodada(rodadaAtual, perguntasSorteadas.get(rodadaAtual - 1)));
        }
    }

    /** Acrescenta um jogador lido do arquivo, sem as regras de uma partida nova. */
    public void restaurarJogador(Jogador jogador) throws PartidaInvalidaException {
        if (jogadores.size() >= MAX_JOGADORES) {
            throw new PartidaInvalidaException("O arquivo da partida tem jogadores demais.");
        }
        jogadores.add(jogador);
        if (status == StatusPartida.EM_ANDAMENTO && indiceVez >= jogadores.size() && jogadores.size() == MAX_JOGADORES) {
            throw new PartidaInvalidaException("O arquivo da partida está inconsistente.");
        }
    }

    /** Confere, depois de restaurar todos os jogadores, se a vez gravada é válida. */
    public void concluirRestauracao() throws PartidaInvalidaException {
        if (status == StatusPartida.EM_ANDAMENTO
                && (jogadores.isEmpty() || indiceVez >= jogadores.size())) {
            throw new PartidaInvalidaException("O arquivo da partida está inconsistente.");
        }
    }
}
