package puft.gui;

import java.util.List;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import puft.controle.ControladorJogo;
import puft.modelo.Jogador;

/** Ranking geral dos jogadores humanos, lido do arquivo. */
class TelaRanking extends TelaBase {
    private static final int QUANTIDADE = 10;
    private final VBox lista = new VBox(6);

    TelaRanking(ControladorJogo controlador, JanelaPrincipal janela) {
        super(controlador, janela);
        Button voltar = new Button("◀ Menu");
        voltar.setOnAction(e -> janela.mostrarTela(JanelaPrincipal.INICIO));
        getChildren().addAll(titulo("Ranking"), subtitulo("Os " + QUANTIDADE + " melhores resultados de todas as partidas."),
                lista, voltar);
    }

    @Override
    void aoMostrar() {
        exibirRanking();
    }

    /** Recarrega a lista a partir do controlador. */
    void exibirRanking() {
        lista.getChildren().clear();
        List<Jogador> top = controlador.getRankingTop(QUANTIDADE);
        if (top.isEmpty()) {
            lista.getChildren().add(new Label("Ainda não há partidas no ranking. Jogue uma!"));
            return;
        }
        int posicao = 1;
        for (Jogador j : top) {
            Label l = new Label(posicao++ + "º  " + j.getNome() + " (" + j.getPersonagem().getNome() + ")  —  "
                    + j.getPontos() + " pontos");
            l.getStyleClass().add(posicao == 2 ? "placar-vez" : "placar");
            lista.getChildren().add(l);
        }
    }
}
