package puft.gui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import puft.controle.ControladorJogo;

/** Base das telas: guarda o controlador e a janela, e define o visual comum. */
abstract class TelaBase extends VBox {
    protected final ControladorJogo controlador;
    protected final JanelaPrincipal janela;

    protected TelaBase(ControladorJogo controlador, JanelaPrincipal janela) {
        this.controlador = controlador;
        this.janela = janela;
        setSpacing(12);
        setPadding(new Insets(20, 28, 20, 28));
        getStyleClass().add("tela");
    }

    /** Chamado toda vez que a tela passa a ser exibida, para atualizar o conteúdo. */
    abstract void aoMostrar();

    protected static Label titulo(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("titulo");
        return l;
    }

    protected static Label subtitulo(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("subtitulo");
        l.setWrapText(true);
        return l;
    }
}
