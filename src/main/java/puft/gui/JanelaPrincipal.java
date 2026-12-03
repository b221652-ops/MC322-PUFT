package puft.gui;

import java.util.LinkedHashMap;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import puft.controle.ControladorJogo;

/** Janela do jogo: guarda todas as telas e mostra uma de cada vez. */
public final class JanelaPrincipal extends BorderPane {
    static final String INICIO = "inicio";
    static final String PERSONAGEM = "personagem";
    static final String PERGUNTA = "pergunta";
    static final String PLACAR = "placar";
    static final String RANKING = "ranking";
    static final String CADASTRO = "cadastro";

    private final ControladorJogo controlador;
    private final Map<String, TelaBase> telas = new LinkedHashMap<>();
    private final TelaPersonagem telaPersonagem;

    public JanelaPrincipal(ControladorJogo controlador) {
        this.controlador = controlador;
        getStyleClass().add("janela");
        telaPersonagem = new TelaPersonagem(controlador, this);
        telas.put(INICIO, new TelaInicio(controlador, this));
        telas.put(PERSONAGEM, telaPersonagem);
        telas.put(PERGUNTA, new TelaPergunta(controlador, this));
        telas.put(PLACAR, new TelaPlacar(controlador, this));
        telas.put(RANKING, new TelaRanking(controlador, this));
        telas.put(CADASTRO, new TelaCadastroPergunta(controlador, this));
        mostrarTela(INICIO);
    }

    public ControladorJogo getControlador() {
        return controlador;
    }

    /** Troca a tela exibida pela de nome informado e a atualiza. */
    public void mostrarTela(String nome) {
        TelaBase tela = telas.get(nome);
        if (tela == null) {
            exibirErro("Tela desconhecida: " + nome);
            return;
        }
        definirTema(null);
        tela.setMaxWidth(920);
        StackPane fundo = new StackPane(tela);
        fundo.setPadding(new Insets(20));
        fundo.getStyleClass().add("fundo");
        ScrollPane rolagem = new ScrollPane(fundo);
        rolagem.setFitToWidth(true);
        rolagem.getStyleClass().add("rolagem");
        setCenter(rolagem);
        tela.aoMostrar();
    }

    /** Muda a cor de fundo da janela (classe "tema-..." do estilo.css); null volta ao fundo padrão. */
    void definirTema(String tema) {
        getStyleClass().removeIf(c -> c.startsWith("tema-"));
        if (tema != null) {
            getStyleClass().add("tema-" + tema);
        }
    }

    void iniciarEscolhaDePersonagens(ConfiguracaoPartida config) {
        telaPersonagem.iniciar(config);
        mostrarTela(PERSONAGEM);
    }

    /** Mostra uma mensagem de erro ao usuário, sem encerrar o programa. */
    public void exibirErro(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensagem, ButtonType.OK);
        alerta.setTitle("Puft!");
        alerta.setHeaderText("Ops!");
        alerta.showAndWait();
    }

    void exibirInfo(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION, mensagem, ButtonType.OK);
        alerta.setTitle("Puft!");
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}
