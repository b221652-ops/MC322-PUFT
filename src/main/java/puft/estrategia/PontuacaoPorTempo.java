package puft.estrategia;

import puft.modelo.Jogador;
import puft.modelo.Pergunta;
import puft.modelo.Resposta;

/** Quanto mais rápido o acerto, mais pontos: até +50% sobre os pontos da pergunta. */
public class PontuacaoPorTempo implements EstrategiaPontuacao {
    public static final String NOME = "Por tempo";
    public static final double TEMPO_PADRAO = 20.0;

    private final double tempoMaximo;

    public PontuacaoPorTempo(double tempoMaximo) {
        this.tempoMaximo = tempoMaximo > 0 ? tempoMaximo : TEMPO_PADRAO;
    }

    @Override
    public int calcular(Pergunta pergunta, Resposta resposta, Jogador jogador) {
        if (resposta.isPulada()) {
            return -penalidadePulo(resposta);
        }
        if (!resposta.isCorreta()) {
            return -PENALIDADE_ERRO;
        }
        double fracaoRestante = Math.max(0.0, 1.0 - resposta.getTempoSegundos() / tempoMaximo);
        int base = pergunta.getPontos();
        return base + (int) Math.round(base * 0.5 * fracaoRestante);
    }

    @Override
    public String getNome() {
        return NOME;
    }
}
