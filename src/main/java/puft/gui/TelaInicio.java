package puft.gui;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import puft.controle.ControladorJogo;
import puft.estrategia.BotDificil;
import puft.estrategia.BotFacil;
import puft.estrategia.BotMedio;
import puft.estrategia.EstrategiaBot;
import puft.estrategia.PontuacaoNormal;
import puft.estrategia.PontuacaoPorSequencia;
import puft.estrategia.PontuacaoPorTempo;
import puft.excecao.PuftException;
import puft.modelo.Categoria;

/** Tela inicial: configuração da partida (jogadores, categorias, rodadas e regra de pontuação). */
class TelaInicio extends TelaBase {
    private static final String HUMANO = "Humano";
    private static final String BOT_FACIL = "Computador (fácil)";
    private static final String BOT_MEDIO = "Computador (médio)";
    private static final String BOT_DIFICIL = "Computador (difícil)";

    private final Spinner<Integer> qtdJogadores = new Spinner<>(1, 4, 2);
    private final TextField[] nomes = new TextField[4];
    private final List<ComboBox<String>> tipos = new ArrayList<>();
    private final CheckBox[] categorias = new CheckBox[Categoria.values().length];
    private final Spinner<Integer> rodadas = new Spinner<>(1, 40, 5);
    private final ComboBox<String> regra = new ComboBox<>();
    private final Label contagem = new Label();

    TelaInicio(ControladorJogo controlador, JanelaPrincipal janela) {
        super(controlador, janela);
        Label logo = new Label("Puft!");
        logo.getStyleClass().add("logo");
        getChildren().addAll(logo, subtitulo("O quiz que mistura futebol, robótica, Fórmula SAE e cultura geral."));

        GridPane grade = new GridPane();
        grade.setHgap(10);
        grade.setVgap(8);
        qtdJogadores.setEditable(false);
        qtdJogadores.setPrefWidth(80);
        grade.add(new Label("Jogadores:"), 0, 0);
        grade.add(qtdJogadores, 1, 0);
        for (int i = 0; i < 4; i++) {
            nomes[i] = new TextField("Jogador " + (i + 1));
            nomes[i].setPrefWidth(200);
            ComboBox<String> tipoDoJogador = new ComboBox<>();
            tipoDoJogador.getItems().addAll(HUMANO, BOT_FACIL, BOT_MEDIO, BOT_DIFICIL);
            tipoDoJogador.setValue(HUMANO);
            tipos.add(tipoDoJogador);
            grade.add(new Label("Jogador " + (i + 1) + ":"), 0, i + 1);
            grade.add(nomes[i], 1, i + 1);
            grade.add(tipoDoJogador, 2, i + 1);
        }
        qtdJogadores.valueProperty().addListener((obs, antigo, novo) -> atualizarLinhas());

        HBox cats = new HBox(14);
        cats.setAlignment(Pos.CENTER_LEFT);
        Categoria[] todas = Categoria.values();
        for (int i = 0; i < todas.length; i++) {
            categorias[i] = new CheckBox(todas[i].getRotulo());
            categorias[i].setSelected(true);
            cats.getChildren().add(categorias[i]);
        }

        regra.getItems().addAll(PontuacaoNormal.NOME, PontuacaoPorTempo.NOME, PontuacaoPorSequencia.NOME);
        regra.setValue(PontuacaoNormal.NOME);
        rodadas.setPrefWidth(80);
        HBox linhaRegra = new HBox(10, new Label("Rodadas:"), rodadas, new Label("Pontuação:"), regra);
        linhaRegra.setAlignment(Pos.CENTER_LEFT);

        Button jogar = new Button("Escolher personagens  ▶");
        jogar.getStyleClass().add("botao-principal");
        jogar.setOnAction(e -> lerConfiguracao());
        Button retomar = new Button("Retomar partida salva");
        retomar.setOnAction(e -> retomarPartida());
        Button ranking = new Button("Ranking");
        ranking.setOnAction(e -> janela.mostrarTela(JanelaPrincipal.RANKING));
        Button cadastro = new Button("Cadastrar pergunta");
        cadastro.setOnAction(e -> janela.mostrarTela(JanelaPrincipal.CADASTRO));
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox botoes = new HBox(10, jogar, espaco, retomar, ranking, cadastro);
        botoes.setAlignment(Pos.CENTER_LEFT);
        botoes.setPadding(new Insets(10, 0, 0, 0));

        contagem.getStyleClass().add("subtitulo");
        getChildren().addAll(secao("Jogadores"), grade, secao("Categorias"), cats, contagem, secao("Partida"),
                linhaRegra, botoes);
        atualizarLinhas();
    }

    private static Label secao(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("secao");
        return l;
    }

    private void atualizarLinhas() {
        int n = qtdJogadores.getValue();
        for (int i = 0; i < 4; i++) {
            nomes[i].setDisable(i >= n);
            tipos.get(i).setDisable(i >= n);
        }
    }

    /** Lê o formulário, valida e passa para a escolha de personagens. */
    void lerConfiguracao() {
        ConfiguracaoPartida config = new ConfiguracaoPartida();
        int n = qtdJogadores.getValue();
        boolean temHumano = false;
        for (int i = 0; i < n; i++) {
            String tipo = tipos.get(i).getValue();
            EstrategiaBot bot = tipo.equals(BOT_FACIL) ? new BotFacil()
                    : tipo.equals(BOT_MEDIO) ? new BotMedio() : tipo.equals(BOT_DIFICIL) ? new BotDificil() : null;
            temHumano |= bot == null;
            String nome = nomes[i].getText().trim();
            if (bot != null && nome.startsWith("Jogador")) {
                nome = "Computador " + (i + 1);
            }
            config.nomes.add(nome);
            config.bots.add(bot);
        }
        if (!temHumano) {
            janela.exibirErro("A partida precisa de ao menos um jogador humano.");
            return;
        }
        Categoria[] todas = Categoria.values();
        for (int i = 0; i < todas.length; i++) {
            if (categorias[i].isSelected()) {
                config.categorias.add(todas[i]);
            }
        }
        if (config.categorias.isEmpty()) {
            janela.exibirErro("Escolha ao menos uma categoria.");
            return;
        }
        config.rodadas = rodadas.getValue();
        String escolhida = regra.getValue();
        config.regra = escolhida.equals(PontuacaoPorTempo.NOME) ? new PontuacaoPorTempo(PontuacaoPorTempo.TEMPO_PADRAO)
                : escolhida.equals(PontuacaoPorSequencia.NOME) ? new PontuacaoPorSequencia() : new PontuacaoNormal();
        janela.iniciarEscolhaDePersonagens(config);
    }

    private void retomarPartida() {
        List<String> salvas = new ArrayList<>(controlador.listarPartidasSalvas());
        if (salvas.isEmpty()) {
            janela.exibirInfo("Não há partidas salvas ainda.");
            return;
        }
        ChoiceDialog<String> dialogo = new ChoiceDialog<>(salvas.get(0), salvas);
        dialogo.setTitle("Retomar partida");
        dialogo.setHeaderText("Escolha a partida salva:");
        dialogo.setContentText("Partida:");
        dialogo.showAndWait().ifPresent(nome -> {
            try {
                controlador.carregarPartida(nome);
                janela.mostrarTela(controlador.partidaFinalizada() ? JanelaPrincipal.PLACAR : JanelaPrincipal.PERGUNTA);
            } catch (PuftException e) {
                janela.exibirErro(e.getMessage());
            }
        });
    }

    @Override
    void aoMostrar() {
        StringBuilder sb = new StringBuilder("Perguntas no banco: ");
        Categoria[] todas = Categoria.values();
        for (int i = 0; i < todas.length; i++) {
            sb.append(i == 0 ? "" : " · ").append(todas[i].getRotulo()).append(" ")
                    .append(controlador.contarPerguntas(todas[i]));
        }
        contagem.setText(sb.toString());
    }
}
