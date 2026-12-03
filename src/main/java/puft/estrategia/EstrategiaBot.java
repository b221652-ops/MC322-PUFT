package puft.estrategia;

import java.util.Random;
import puft.excecao.PartidaInvalidaException;
import puft.modelo.Pergunta;

/** Padrão Strategy: o comportamento do jogador controlado pelo computador. */
public interface EstrategiaBot {
    /** Escolhe a resposta do computador para a pergunta. */
    String escolherResposta(Pergunta pergunta);

    String getNivel();

    /** Tempo médio, em segundos, que o computador leva para responder. */
    double getTempoMedio();

    /** Acerta com a probabilidade dada; senão, devolve uma resposta errada. */
    static String responderComChance(double chanceAcerto, Pergunta pergunta, Random aleatorio) {
        if (aleatorio.nextDouble() < chanceAcerto) {
            return pergunta.getRespostaCorreta();
        }
        return pergunta.gerarRespostaErrada(aleatorio);
    }

    /** Fábrica a partir do nível gravado em arquivo. */
    static EstrategiaBot porNivel(String nivel) throws PartidaInvalidaException {
        if (nivel != null) {
            switch (nivel.trim()) {
                case BotFacil.NIVEL:
                    return new BotFacil();
                case BotMedio.NIVEL:
                    return new BotMedio();
                case BotDificil.NIVEL:
                    return new BotDificil();
                default:
                    break;
            }
        }
        throw new PartidaInvalidaException("Nível de computador desconhecido: \"" + nivel + "\"");
    }
}
