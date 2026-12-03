package puft.gui;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import puft.controle.ControladorJogo;
import puft.excecao.PerguntaInvalidaException;
import puft.excecao.PuftException;
import puft.modelo.Categoria;
import puft.modelo.Dificuldade;
import puft.modelo.Pergunta;
import puft.modelo.PerguntaMultiplaEscolha;
import puft.modelo.PerguntaNumerica;
import puft.modelo.PerguntaVerdadeiroOuFalso;

/** Permite aos jogadores cadastrar novas perguntas, que são gravadas no arquivo do banco. */
class TelaCadastroPergunta extends TelaBase {
    private static final String TIPO_MC = "Múltipla escolha";
    private static final String TIPO_VF = "Verdadeiro ou falso";
    private static final String TIPO_NUM = "Numérica";

    private final ComboBox<String> tipo = new ComboBox<>();
    private final TextArea enunciado = new TextArea();
    private final ComboBox<Categoria> categoria = new ComboBox<>();
    private final ComboBox<Dificuldade> dificuldade = new ComboBox<>();
    private final TextField[] alternativas = new TextField[4];
    private final ComboBox<Integer> correta = new ComboBox<>();
    private final ComboBox<String> gabarito = new ComboBox<>();
    private final TextField valor = new TextField();
    private final TextField tolerancia = new TextField("0");
    private final VBox painelMc = new VBox(6);
    private final VBox painelVf = new VBox(6);
    private final VBox painelNum = new VBox(6);

    TelaCadastroPergunta(ControladorJogo controlador, JanelaPrincipal janela) {
        super(controlador, janela);
        tipo.getItems().addAll(TIPO_MC);
        tipo.setValue(TIPO_MC);
        categoria.getItems().addAll(Categoria.values());
        categoria.setValue(Categoria.CULTURA_GERAL);
        dificuldade.getItems().addAll(Dificuldade.values());
        dificuldade.setValue(Dificuldade.FACIL);
        enunciado.setPrefRowCount(3);
        enunciado.setWrapText(true);

        GridPane topo = new GridPane();
        topo.setHgap(10);
        topo.setVgap(8);
        topo.add(new Label("Categoria:"), 0, 0);
        topo.add(categoria, 1, 0);
        topo.add(new Label("Dificuldade:"), 2, 0);
        topo.add(dificuldade, 3, 0);

        painelMc.getChildren().add(new Label("Alternativas (preencha ao menos 2):"));
        for (int i = 0; i < 4; i++) {
            alternativas[i] = new TextField();
            alternativas[i].setPromptText("Alternativa " + (i + 1));
            painelMc.getChildren().add(alternativas[i]);
        }
        correta.getItems().addAll(1, 2, 3, 4);
        correta.setValue(1);
        painelMc.getChildren().add(new HBox(8, new Label("Número da alternativa correta:"), correta));

        gabarito.getItems().addAll(PerguntaVerdadeiroOuFalso.VERDADEIRO, PerguntaVerdadeiroOuFalso.FALSO);
        gabarito.setValue(PerguntaVerdadeiroOuFalso.VERDADEIRO);
        painelVf.getChildren().add(new HBox(8, new Label("A afirmação é:"), gabarito));

        valor.setPromptText("Valor correto, por exemplo 12");
        painelNum.getChildren().addAll(new Label("Valor correto:"), valor, new Label("Tolerância (0 = exato):"),
                tolerancia);

        tipo.valueProperty().addListener((obs, a, b) -> mostrarPainel());
        mostrarPainel();

        Button salvar = new Button("Salvar pergunta");
        salvar.getStyleClass().add("botao-principal");
        salvar.setOnAction(e -> salvarNovaPergunta());
        Button voltar = new Button("◀ Menu");
        voltar.setOnAction(e -> janela.mostrarTela(JanelaPrincipal.INICIO));

        getChildren().addAll(titulo("Cadastrar pergunta"), topo, new Label("Enunciado:"), enunciado, painelMc,
                painelVf, painelNum, new HBox(10, salvar, voltar));
    }

    private void mostrarPainel() {
        boolean mc = tipo.getValue().equals(TIPO_MC);
        boolean vf = tipo.getValue().equals(TIPO_VF);
        painelMc.setVisible(mc);
        painelMc.setManaged(mc);
        painelVf.setVisible(vf);
        painelVf.setManaged(vf);
        painelNum.setVisible(!mc && !vf);
        painelNum.setManaged(!mc && !vf);
    }

    /** Monta a pergunta a partir do formulário e pede ao controlador para gravá-la. */
    void salvarNovaPergunta() {
        try {
            controlador.cadastrarPergunta(montarPergunta());
            janela.exibirInfo("Pergunta cadastrada! Ela já pode aparecer nas próximas partidas.");
            limpar();
        } catch (PuftException e) {
            janela.exibirErro(e.getMessage());
        }
    }

    private Pergunta montarPergunta() throws PerguntaInvalidaException {
        int id = controlador.proximoIdPergunta();
        String texto = enunciado.getText() == null ? "" : enunciado.getText().trim();
        int pontos = 10;
        if (tipo.getValue().equals(TIPO_MC)) {
            List<String> textos = new ArrayList<>();
            int indiceCorreto = -1;
            for (int i = 0; i < alternativas.length; i++) {
                String a = alternativas[i].getText().trim();
                if (!a.isEmpty()) {
                    if (i == correta.getValue() - 1) {
                        indiceCorreto = textos.size();
                    }
                    textos.add(a);
                }
            }
            if (indiceCorreto < 0) {
                throw new PerguntaInvalidaException("A alternativa marcada como correta está vazia.");
            }
            return new PerguntaMultiplaEscolha(id, texto, categoria.getValue(), dificuldade.getValue(), pontos, textos,
                    indiceCorreto);
        }
        if (tipo.getValue().equals(TIPO_VF)) {
            return new PerguntaVerdadeiroOuFalso(id, texto, categoria.getValue(), dificuldade.getValue(), pontos,
                    gabarito.getValue().equals(PerguntaVerdadeiroOuFalso.VERDADEIRO));
        }
        try {
            double v = Double.parseDouble(valor.getText().trim().replace(',', '.'));
            double t = Double.parseDouble(tolerancia.getText().trim().replace(',', '.'));
            return new PerguntaNumerica(id, texto, categoria.getValue(), dificuldade.getValue(), pontos, v, t);
        } catch (NumberFormatException e) {
            throw new PerguntaInvalidaException("Digite números válidos para o valor e a tolerância.");
        }
    }

    private void limpar() {
        enunciado.clear();
        for (TextField f : alternativas) {
            f.clear();
        }
        valor.clear();
        tolerancia.setText("0");
    }

    @Override
    void aoMostrar() {
        // o formulário mantém o que foi digitado
    }
}
