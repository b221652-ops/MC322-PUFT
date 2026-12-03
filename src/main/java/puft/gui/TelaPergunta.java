package puft.gui;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import puft.controle.ControladorJogo;
import puft.excecao.PuftException;
import puft.modelo.Chef;
import puft.modelo.Craque;
import puft.modelo.Jogador;
import puft.modelo.Personagem;
import puft.modelo.Piloto;
import puft.modelo.Partida;
import puft.modelo.Pergunta;
import puft.modelo.PerguntaMultiplaEscolha;
import puft.modelo.PerguntaVerdadeiroOuFalso;
import puft.modelo.StatusPartida;

/** Tela principal do jogo: mostra a pergunta da rodada, recebe a resposta e aciona poderes. */
class TelaPergunta extends TelaBase {
    private final Label faixa = new Label();
    private final Label vez = new Label();
    private final Label enunciado = new Label();
    private final VBox opcoes = new VBox(8);
    private final Label retorno = new Label();
    private final HBox placarRapido = new HBox(16);
    private final Button responder = new Button("Responder");
    private final Button poder = new Button("Usar poder");
    private final Button pular = new Button("Pular");

    private ToggleGroup grupo;
    private TextField campoNumerico;
    private long inicioDaVez;

    TelaPergunta(ControladorJogo controlador, JanelaPrincipal janela) {
        super(controlador, janela);
        faixa.getStyleClass().add("subtitulo");
        vez.getStyleClass().add("titulo");
        enunciado.getStyleClass().add("enunciado");
        enunciado.setWrapText(true);
        retorno.setWrapText(true);
        retorno.getStyleClass().add("retorno");
        placarRapido.setAlignment(Pos.CENTER_LEFT);

        responder.getStyleClass().add("botao-principal");
        responder.setOnAction(e -> enviarResposta());
        poder.getStyleClass().add("botao-poder");
        pular.getStyleClass().add("botao-pular");
        faixa.getStyleClass().add("faixa");
        poder.setOnAction(e -> acionarPoder());
        pular.setOnAction(e -> pularPergunta());
        Button salvar = new Button("Salvar partida");
        salvar.setOnAction(e -> salvarPartida());
        Button menu = new Button("Menu");
        menu.setOnAction(e -> janela.mostrarTela(JanelaPrincipal.INICIO));
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox botoes = new HBox(10, responder, poder, pular, espaco, salvar, menu);
        botoes.setAlignment(Pos.CENTER_LEFT);
        botoes.setPadding(new Insets(8, 0, 0, 0));

        getChildren().addAll(faixa, vez, enunciado, opcoes, retorno, botoes, placarRapido);
    }

    @Override
    void aoMostrar() {
        Partida partida = controlador.getPartidaAtual();
        if (partida == null) {
            janela.mostrarTela(JanelaPrincipal.INICIO);
            return;
        }
        if (partida.getStatus() == StatusPartida.FINALIZADA) {
            janela.mostrarTela(JanelaPrincipal.PLACAR);
            return;
        }
        Pergunta p = controlador.getPerguntaAtual();
        Jogador jogador = controlador.getJogadorDaVez();
        faixa.getStyleClass().removeIf(c -> c.startsWith("cat-"));
        faixa.getStyleClass().add("cat-" + p.getCategoria().name().toLowerCase());
        faixa.setText("Rodada " + partida.getRodadaAtual() + " de " + partida.getTotalRodadas() + "  ·  "
                + p.getCategoria().getRotulo() + "  ·  " + p.getDificuldade() + "  ·  Pontuação: "
                + partida.getEstrategiaPontuacao().getNome());
        janela.definirTema(temaDoPersonagem(jogador.getPersonagem()));
        vez.setText("Vez de " + jogador.getNome() + " (" + jogador.getPersonagem().getNome() + ")");
        retorno.setText(controlador.getMensagem());
        exibirPergunta(p);
        atualizarBotoes(jogador);
        atualizarPlacar(partida);
        inicioDaVez = System.nanoTime();
    }

    /** Cada personagem tem a sua cor de fundo enquanto o jogador responde. */
    private static String temaDoPersonagem(Personagem personagem) {
        if (personagem instanceof Chef) {
            return "chef";
        }
        if (personagem instanceof Craque) {
            return "craque";
        }
        if (personagem instanceof Piloto) {
            return "piloto";
        }
        return "mecanico";
    }

    /** Monta o enunciado e os campos de resposta adequados ao tipo da pergunta. */
    void exibirPergunta(Pergunta p) {
        enunciado.setText(p.getEnunciado());
        opcoes.getChildren().clear();
        grupo = new ToggleGroup();
        campoNumerico = null;
        if (p instanceof PerguntaMultiplaEscolha) {
            List<String> alternativas = ((PerguntaMultiplaEscolha) p).getAlternativas();
            Set<Integer> ocultas = controlador.getAlternativasOcultas();
            for (int i = 0; i < alternativas.size(); i++) {
                RadioButton r = new RadioButton(alternativas.get(i));
                r.setUserData(alternativas.get(i));
                r.setToggleGroup(grupo);
                if (ocultas.contains(i)) {
                    r.setDisable(true);
                    r.setText(alternativas.get(i) + "  (cortada pelo Chef)");
                    r.getStyleClass().add("cortada");
                }
                opcoes.getChildren().add(r);
            }
        } else if (p instanceof PerguntaVerdadeiroOuFalso) {
            for (String s : new String[] {PerguntaVerdadeiroOuFalso.VERDADEIRO, PerguntaVerdadeiroOuFalso.FALSO}) {
                RadioButton r = new RadioButton(s);
                r.setUserData(s);
                r.setToggleGroup(grupo);
                opcoes.getChildren().add(r);
            }
        } else {
            campoNumerico = new TextField();
            campoNumerico.setPromptText("Digite um número");
            campoNumerico.setMaxWidth(220);
            campoNumerico.setOnAction(e -> enviarResposta());
            opcoes.getChildren().add(campoNumerico);
        }
    }

    private void atualizarBotoes(Jogador jogador) {
        boolean manual = jogador.getPersonagem().ehPoderManual();
        poder.setVisible(manual);
        poder.setManaged(manual);
        poder.setDisable(!jogador.getPersonagem().podeUsarPoder());
        int usos = jogador.getPersonagem().getUsosRestantes();
        poder.setText("Usar poder (" + usos + ")");
    }

    private void atualizarPlacar(Partida partida) {
        placarRapido.getChildren().clear();
        // Com alguém já tendo respondido nesta rodada, os pontos ficam ocultos para não entregar acertos e erros.
        boolean placarVisivel = partida.getRodadaCorrente().getRespostas().isEmpty();
        for (Jogador j : partida.getJogadores()) {
            Label l = new Label(j.getNome() + ": " + (placarVisivel ? j.getPontos() + " pts" : "?"));
            l.getStyleClass().add(j == controlador.getJogadorDaVez() ? "placar-vez" : "placar");
            placarRapido.getChildren().add(l);
        }
    }

    private String lerResposta() {
        if (campoNumerico != null) {
            return campoNumerico.getText().trim();
        }
        return grupo.getSelectedToggle() == null ? "" : String.valueOf(grupo.getSelectedToggle().getUserData());
    }

    /** Envia a resposta digitada ou escolhida para o controlador. */
    void enviarResposta() {
        String texto = lerResposta();
        if (texto.isEmpty()) {
            janela.exibirErro("Escolha ou digite uma resposta antes de responder.");
            return;
        }
        double tempo = (System.nanoTime() - inicioDaVez) / 1_000_000_000.0;
        executar(() -> controlador.responder(texto, tempo));
    }

    private void pularPergunta() {
        executar(() -> {
            controlador.pularPergunta();
            return true;
        });
    }

    /** Aciona o poder do personagem do jogador da vez. */
    void acionarPoder() {
        executar(() -> {
            controlador.usarPoderAtual();
            return true;
        });
    }

    private interface Acao {
        boolean executar() throws PuftException;
    }

    private void executar(Acao acao) {
        try {
            acao.executar();
        } catch (PuftException e) {
            janela.exibirErro(e.getMessage());
        }
        if (controlador.partidaFinalizada()) {
            janela.mostrarTela(JanelaPrincipal.PLACAR);
        } else {
            aoMostrar();
        }
    }

    private void salvarPartida() {
        TextInputDialog dialogo = new TextInputDialog("minha partida");
        dialogo.setTitle("Salvar partida");
        dialogo.setHeaderText("Dê um nome para a partida salva:");
        dialogo.setContentText("Nome:");
        Optional<String> nome = dialogo.showAndWait();
        nome.ifPresent(n -> {
            try {
                controlador.salvarPartida(n);
                janela.exibirInfo(controlador.getMensagem());
            } catch (PuftException e) {
                janela.exibirErro(e.getMessage());
            }
        });
    }
}
