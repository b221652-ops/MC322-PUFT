package puft.estrategia;

import java.util.Random;
import puft.modelo.Pergunta;

/** Computador de nível Fácil: acerta com chance de 0.35. */
public class BotFacil implements EstrategiaBot {
    public static final String NIVEL = "Fácil";

    private final double chanceAcerto = 0.35;
    private final Random aleatorio;

    public BotFacil() {
        this(new Random());
    }

    public BotFacil(Random aleatorio) {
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
        return 10.0;
    }
}
