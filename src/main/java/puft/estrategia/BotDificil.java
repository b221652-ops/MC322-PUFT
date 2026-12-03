package puft.estrategia;

import java.util.Random;
import puft.modelo.Pergunta;

/** Computador de nível Difícil: acerta com chance de 0.9. */
public class BotDificil implements EstrategiaBot {
    public static final String NIVEL = "Difícil";

    private final double chanceAcerto = 0.9;
    private final Random aleatorio;

    public BotDificil() {
        this(new Random());
    }

    public BotDificil(Random aleatorio) {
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
        return 3.0;
    }
}
