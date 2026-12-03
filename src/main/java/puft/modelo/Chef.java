package puft.modelo;

import java.util.Random;

/** "Corta" os excessos: elimina uma alternativa errada da tela. Dois usos por partida. */
public class Chef extends Personagem {
    private final Random aleatorio;

    public Chef() {
        this(new Random());
    }

    public Chef(Random aleatorio) {
        super("Chef", "Corta os excessos: elimina uma alternativa errada (2 vezes por partida).", 2);
        this.aleatorio = aleatorio;
    }

    @Override
    public String getTipo() {
        return "CHEF";
    }

    @Override
    public Efeito usarPoder(Rodada rodada, Jogador jogador) {
        if (!podeUsarPoder()) {
            return Efeito.NENHUM;
        }
        int indice = rodada.getPergunta().eliminarAlternativaErrada(rodada.getAlternativasOcultas(jogador), aleatorio);
        if (indice < 0) {
            return Efeito.NENHUM; // não é múltipla escolha, ou não há mais o que cortar: não gasta o uso
        }
        rodada.ocultarAlternativa(jogador, indice);
        consumirUso();
        return Efeito.ALTERNATIVA_ELIMINADA;
    }
}
