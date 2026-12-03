package puft.modelo;

/** Resposta (ou pulo) de um jogador numa rodada. */
public class Resposta {
    private final Jogador jogador;
    private final String texto;
    private final double tempoSegundos;
    private final boolean pulada;
    private final boolean semPenalidade;
    private boolean correta;

    public Resposta(Jogador jogador, String texto, double tempoSegundos) {
        this(jogador, texto, tempoSegundos, false, false);
    }

    private Resposta(Jogador jogador, String texto, double tempoSegundos, boolean pulada, boolean semPenalidade) {
        this.jogador = jogador;
        this.texto = texto == null ? "" : texto;
        this.tempoSegundos = Math.max(0, tempoSegundos);
        this.pulada = pulada;
        this.semPenalidade = semPenalidade;
    }

    /** Pulo comum, que tem penalidade de pontos. */
    public static Resposta pular(Jogador jogador) {
        return new Resposta(jogador, "", 0, true, false);
    }

    /** Pulo do poder do Craque, sem penalidade. */
    public static Resposta pular(Jogador jogador, boolean semPenalidade) {
        return new Resposta(jogador, "", 0, true, semPenalidade);
    }

    public void marcarCorreta(boolean valor) {
        this.correta = valor;
    }

    public boolean isCorreta() {
        return correta;
    }

    public boolean isPulada() {
        return pulada;
    }

    public boolean isSemPenalidade() {
        return semPenalidade;
    }

    public String getTexto() {
        return texto;
    }

    public double getTempoSegundos() {
        return tempoSegundos;
    }

    public Jogador getJogador() {
        return jogador;
    }
}
