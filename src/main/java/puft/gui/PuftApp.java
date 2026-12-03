package puft.gui;

import java.net.URL;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import puft.controle.ControladorJogo;
import puft.excecao.BancoDePerguntasException;

/** Aplicação JavaFX do Puft!. */
public class PuftApp extends Application {
    private static final String PASTA_DE_DADOS = "dados";

    @Override
    public void start(Stage palco) {
        try {
            ControladorJogo controlador = new ControladorJogo(PASTA_DE_DADOS);
            JanelaPrincipal janela = new JanelaPrincipal(controlador);
            Scene cena = new Scene(janela, 980, 700);
            URL estilo = PuftApp.class.getResource("/estilo.css");
            if (estilo != null) {
                cena.getStylesheets().add(estilo.toExternalForm());
            }
            // qualquer falha inesperada vira mensagem, e o jogo continua aberto
            Thread.setDefaultUncaughtExceptionHandler((thread, erro) -> Platform.runLater(
                    () -> janela.exibirErro("Algo inesperado aconteceu: " + erro)));
            palco.setTitle("Puft!");
            palco.setScene(cena);
            palco.show();
        } catch (BancoDePerguntasException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR,
                    "Não foi possível abrir o jogo:\n" + e.getMessage(), ButtonType.OK);
            alerta.setTitle("Puft!");
            alerta.showAndWait();
            Platform.exit();
        }
    }
}
