package puft.modelo;

/** Foge de uma pergunta difícil: pula sem perder pontos. Dois usos por partida. */
public class Craque extends Personagem {
    public Craque() {
        super("Craque", "Dribla a pergunta difícil: pula sem perder os 5 pontos da penalidade (2 vezes por partida).", 2);
    }

    @Override
    public String getTipo() {
        return "CRAQUE";
    }

    @Override
    public Efeito usarPoder(Rodada rodada, Jogador jogador) {
        if (!podeUsarPoder()) {
            return Efeito.NENHUM;
        }
        consumirUso();
        return Efeito.PULAR_SEM_PENALIDADE;
    }
}
