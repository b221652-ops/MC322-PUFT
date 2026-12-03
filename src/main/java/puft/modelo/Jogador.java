package puft.modelo;

import puft.estrategia.EstrategiaBot;
import puft.excecao.PartidaInvalidaException;

/** Um participante da partida: humano, ou computador quando tem uma {@link EstrategiaBot}. */
public class Jogador implements Comparable<Jogador>, Persistivel {
    private final String nome;
    private int pontos;
    private final boolean humano;
    private final Personagem personagem;
    private final EstrategiaBot estrategiaBot;

    /** Jogador humano. */
    public Jogador(String nome, Personagem personagem) {
        this(nome, personagem, null);
    }

    /** Jogador do computador, quando {@code bot} não é nulo. */
    public Jogador(String nome, Personagem personagem, EstrategiaBot bot) {
        this.nome = nome;
        this.personagem = personagem;
        this.estrategiaBot = bot;
        this.humano = bot == null;
    }

    public void somarPontos(int valor) {
        pontos += valor;
    }

    /** Usado ao retomar partida salva ou ler o ranking. */
    public void restaurarPontos(int valor) {
        pontos = valor;
    }

    public boolean ehHumano() {
        return humano;
    }

    public String getNome() {
        return nome;
    }

    public int getPontos() {
        return pontos;
    }

    public Personagem getPersonagem() {
        return personagem;
    }

    public EstrategiaBot getEstrategiaBot() {
        return estrategiaBot;
    }

    /** Ordem natural do ranking: mais pontos primeiro; em empate, ordem alfabética. */
    @Override
    public int compareTo(Jogador outro) {
        int c = Integer.compare(outro.pontos, pontos);
        return c != 0 ? c : nome.compareToIgnoreCase(outro.nome);
    }

    @Override
    public String toString() {
        return nome + " (" + personagem.getNome() + ", " + pontos + " pts)";
    }

    /** Formato: J|nome|pontos|humano|PERSONAGEM|usosRestantes|nivelDoBot */
    @Override
    public String paraLinha() {
        return String.join("|", "J", nome, String.valueOf(pontos), String.valueOf(humano), personagem.getTipo(),
                String.valueOf(personagem.getUsosRestantes()), humano ? "-" : estrategiaBot.getNivel());
    }

    /** Fábrica: lê um jogador de uma linha gravada por {@link #paraLinha()}. */
    public static Jogador deLinha(String linha) throws PartidaInvalidaException {
        String[] c = linha == null ? new String[0] : linha.split("\\|", -1);
        if (c.length < 7 || !c[0].equals("J")) {
            throw new PartidaInvalidaException("Linha de jogador inválida: \"" + linha + "\"");
        }
        try {
            Personagem p = Personagem.criar(c[4]);
            p.restaurarUsos(Integer.parseInt(c[5].trim()));
            EstrategiaBot bot = Boolean.parseBoolean(c[3]) ? null : EstrategiaBot.porNivel(c[6]);
            Jogador j = new Jogador(c[1], p, bot);
            j.restaurarPontos(Integer.parseInt(c[2].trim()));
            return j;
        } catch (NumberFormatException e) {
            throw new PartidaInvalidaException("Linha de jogador com número inválido: \"" + linha + "\"");
        }
    }
}
