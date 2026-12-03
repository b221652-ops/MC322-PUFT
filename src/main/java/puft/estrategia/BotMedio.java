package puft.estrategia;

import java.util.Random;
import puft.modelo.Pergunta;

/** Computador de nível Médio: acerta com chance de 0.65. */
public class BotMedio implements EstrategiaBot {
    public static final String NIVEL = "Médio";

    private final double chanceAcerto = 0.65;
    private final Random aleatorio;

    public BotMedio() {
        this(new Random());
    }

    public BotMedio(Random aleatorio) {
        this.aleatorio = aleatorio;
    }

    @Override
    public String escolherResposta(Pergunta pergunta) {
        return EstrategiaBot.responderComChance(chanceAcerto, pergunta, aleatorio);
    }

    @Override
    public String getNivel() {
        return NIVEL;
    }

    @Override
    public double getTempoMedio() {
        return 6.0;
    }
}
