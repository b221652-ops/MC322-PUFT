package puft.gui;

import java.util.ArrayList;
import java.util.List;
import puft.estrategia.EstrategiaBot;
import puft.estrategia.EstrategiaPontuacao;
import puft.modelo.Categoria;

/** O que o usuário configurou na tela inicial, até a escolha dos personagens terminar. */
final class ConfiguracaoPartida {
    final List<String> nomes = new ArrayList<>();
    /** Para cada jogador, o nível do computador, ou nulo se for humano. */
    final List<EstrategiaBot> bots = new ArrayList<>();
    final List<Categoria> categorias = new ArrayList<>();
    int rodadas;
    EstrategiaPontuacao regra;

    int totalJogadores() {
        return nomes.size();
    }
}
