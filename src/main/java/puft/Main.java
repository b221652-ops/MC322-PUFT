package puft;

import javafx.application.Application;
import puft.gui.PuftApp;

/** Ponto de entrada. Fica separado da classe JavaFX para o programa abrir também fora do Gradle. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        Application.launch(PuftApp.class, args);
    }
}
