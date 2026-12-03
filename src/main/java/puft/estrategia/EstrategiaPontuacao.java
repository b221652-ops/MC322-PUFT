package puft.estrategia;

import java.util.Collections;
import java.util.Map;
import puft.excecao.PartidaInvalidaException;
import puft.modelo.Jogador;
import puft.modelo.Pergunta;
import puft.modelo.Resposta;

/** Padrão Strategy: a regra de pontuação pode ser trocada sem mudar o resto do jogo. */
public interface EstrategiaPontuacao {
    /** Pontos descontados quando um jogador pula uma pergunta. */
    int PENALIDADE_PULO = 5;

    /** Pontos descontados quando um jogador responde errado. */
    int PENALIDADE_ERRO = 10;

    /** Pontos (positivos ou negativos) que a resposta rende ao jogador. A resposta já vem marcada como certa ou errada. */
    int calcular(Pergunta pergunta, Resposta resposta, Jogador jogador);

    String getNome();

    /** Penalidade do pulo, já considerando o poder do Craque. */
    default int penalidadePulo(Resposta resposta) {
        return resposta.isSemPenalidade() ? 0 : PENALIDADE_PULO;
    }

    /** Estado interno a ser gravado quando a partida é salva (por padrão, nenhum). */
    default Map<String, Integer> estado() {
        return Collections.emptyMap();
    }

    /** Restaura uma entrada de {@link #estado()} ao retomar a partida. */
    default void restaurar(String chave, int valor) {
        // regras sem estado não fazem nada
    }

    /** Fábrica a partir do nome gravado em arquivo. */
    static EstrategiaPontuacao porNome(String nome) throws PartidaInvalidaException {
        if (nome != null) {
            switch (nome.trim()) {
                case PontuacaoNormal.NOME:
                    return new PontuacaoNormal();
                case PontuacaoPorTempo.NOME:
                    return new PontuacaoPorTempo(PontuacaoPorTempo.TEMPO_PADRAO);
                case PontuacaoPorSequencia.NOME:
                    return new PontuacaoPorSequencia();
                default:
                    break;
            }
        }
        throw new PartidaInvalidaException("Regra de pontuação desconhecida: \"" + nome + "\"");
    }
}
