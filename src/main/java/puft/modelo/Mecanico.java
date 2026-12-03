package puft.modelo;

/** Pode "consertar" um erro: ao errar, ganha mais uma tentativa. Uso único por partida, automático. */
public class Mecanico extends Personagem {
    public Mecanico() {
        super("Mecânico", "Conserta um erro: ao errar, tem mais uma chance de responder (1 vez por partida).", 1);
    }

    @Override
    public String getTipo() {
        return "MECANICO";
    }

    @Override
    public boolean ehPoderManual() {
        return false;
    }

    @Override
    public boolean aoErrar() {
        if (usosRestantes > 0) {
            consumirUso();
            return true;
        }
        return false;
    }

    @Override
    public Efeito usarPoder(Rodada rodada, Jogador jogador) {
        return Efeito.NENHUM;
    }
}
