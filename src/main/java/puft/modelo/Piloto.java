package puft.modelo;

/** Ganha pontos extras ao acertar rapidamente. Poder automático e sem limite de usos. */
public class Piloto extends Personagem {
    private final double tempoLimiteBonus;
    private final int bonusPontos;

    public Piloto() {
        super("Piloto", "Acertou rápido? Ganha pontos extras (resposta correta em até 5 s: +5 pontos).",
                ILIMITADO);
        this.tempoLimiteBonus = 5.0;
        this.bonusPontos = 5;
    }

    @Override
    public String getTipo() {
        return "PILOTO";
    }

    @Override
    public boolean ehPoderManual() {
        return false;
    }

    public int calcularBonus(double tempoSegundos) {
        return tempoSegundos <= tempoLimiteBonus ? bonusPontos : 0;
    }

    @Override
    public int ajustarPontos(int pontos, Resposta resposta) {
        if (resposta.isCorreta() && !resposta.isPulada()) {
            return pontos + calcularBonus(resposta.getTempoSegundos());
        }
        return pontos;
    }

    @Override
    public Efeito usarPoder(Rodada rodada, Jogador jogador) {
        return Efeito.NENHUM;
    }
}
