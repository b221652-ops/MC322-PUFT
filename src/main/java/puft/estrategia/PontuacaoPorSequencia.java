package puft.estrategia;

import java.util.HashMap;
import java.util.Map;
import puft.modelo.Jogador;
import puft.modelo.Pergunta;
import puft.modelo.Resposta;

/** Acertos seguidos rendem pontos extras (+2 por acerto anterior na sequência); errar ou pular zera. */
public class PontuacaoPorSequencia implements EstrategiaPontuacao {
    public static final String NOME = "Por sequência";
    private static final int BONUS_POR_ACERTO_ANTERIOR = 2;

    private final Map<String, Integer> acertosSeguidos = new HashMap<>();

    public PontuacaoPorSequencia() {
        // sem configuração: o estado começa vazio
    }

    @Override
    public int calcular(Pergunta pergunta, Resposta resposta, Jogador jogador) {
        String chave = jogador.getNome();
        if (resposta.isPulada()) {
            acertosSeguidos.put(chave, 0);
            return -penalidadePulo(resposta);
        }
        if (!resposta.isCorreta()) {
            acertosSeguidos.put(chave, 0);
            return -PENALIDADE_ERRO;
        }
        int sequencia = acertosSeguidos.getOrDefault(chave, 0) + 1;
        acertosSeguidos.put(chave, sequencia);
        return pergunta.getPontos() + (sequencia - 1) * BONUS_POR_ACERTO_ANTERIOR;
    }

    @Override
    public String getNome() {
        return NOME;
    }

    @Override
    public Map<String, Integer> estado() {
        return new HashMap<>(acertosSeguidos);
    }

    @Override
    public void restaurar(String chave, int valor) {
        acertosSeguidos.put(chave, Math.max(0, valor));
    }
}
