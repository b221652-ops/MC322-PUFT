package puft.gui;

import java.util.List;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import puft.controle.ControladorJogo;
import puft.modelo.Jogador;
import puft.modelo.Partida;

/** Resultado final da partida. */
class TelaPlacar extends TelaBase {
    private final Label cabecalho = titulo("Fim de jogo!");
    private final Label vencedor = new Label();
    private final VBox lista = new VBox(6);
    private final VBox resumo = new VBox(3);

    TelaPlacar(ControladorJogo controlador, JanelaPrincipal janela) {
        super(controlador, janela);
        vencedor.getStyleClass().add("enunciado");
        vencedor.setWrapText(true);
        Button ranking = new Button("Ver ranking");
        ranking.setOnAction(e -> janela.mostrarTela(JanelaPrincipal.RANKING));
        Button novo = new Button("Nova partida");
        novo.getStyleClass().add("botao-principal");
        novo.setOnAction(e -> janela.mostrarTela(JanelaPrincipal.INICIO));
        getChildren().addAll(cabecalho, vencedor, lista, subtitulo("Como foi a partida:"), resumo,
                new HBox(10, novo, ranking));
    }

    @Override
    void aoMostrar() {
        exibirPlacar();
    }

    /** Preenche o placar com a classificação final da partida atual. */
    void exibirPlacar() {
        Partida partida = controlador.getPartidaAtual();
        lista.getChildren().clear();
        resumo.getChildren().clear();
        if (partida == null) {
            vencedor.setText("Nenhuma partida para mostrar.");
            return;
        }
        List<Jogador> vencedores = partida.getVencedores();
        if (vencedores.size() == 1) {
            vencedor.setText("Vencedor: " + vencedores.get(0).getNome() + " com " + vencedores.get(0).getPontos()
                    + " pontos!");
        } else {
            StringBuilder nomes = new StringBuilder();
            for (Jogador j : vencedores) {
                nomes.append(nomes.length() == 0 ? "" : " e ").append(j.getNome());
            }
            vencedor.setText("Empate entre " + nomes + " com " + vencedores.get(0).getPontos() + " pontos!");
        }
        int posicao = 1;
        for (Jogador j : partida.getPlacar()) {
            Label l = new Label(posicao++ + "º  " + j.getNome() + " (" + j.getPersonagem().getNome() + ")  —  "
                    + j.getPontos() + " pontos");
            l.getStyleClass().add(posicao == 2 ? "placar-vez" : "placar");
            lista.getChildren().add(l);
        }
        for (String linha : controlador.getHistorico()) {
            Label l = new Label("• " + linha);
            l.setWrapText(true);
            resumo.getChildren().add(l);
        }
    }
}
