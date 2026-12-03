package puft.estrategia;

import puft.modelo.Jogador;
import puft.modelo.Pergunta;
import puft.modelo.Resposta;

/** Pontos fixos por acerto (base da pergunta vezes a dificuldade); errar tira 10 pontos e pular tira 5. */
public class PontuacaoNormal implements EstrategiaPontuacao {
    public static final String NOME = "Normal";

    @Override
    public int calcular(Pergunta pergunta, Resposta resposta, Jogador jogador) {
        if (resposta.isPulada()) {
            return -penalidadePulo(resposta);
        }
        return resposta.isCorreta() ? pergunta.getPontos() : -PENALIDADE_ERRO;
    }

    @Override
    public String getNome() {
        return NOME;
    }
}
