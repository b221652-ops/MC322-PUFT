package puft.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import puft.controle.ControladorJogo;
import puft.excecao.PuftException;
import puft.modelo.Jogador;
import puft.modelo.Personagem;

/** Escolha de personagem, um jogador humano por vez; computadores recebem um dos que sobraram. */
class TelaPersonagem extends TelaBase {
    private final Label cabecalho = titulo("");
    private final FlowPane cartas = new FlowPane(14, 14);
    private ConfiguracaoPartida config;
    private final List<Personagem> escolhidos = new ArrayList<>();
    private final List<String> donos = new ArrayList<>();
    private int jogadorAtual;

    TelaPersonagem(ControladorJogo controlador, JanelaPrincipal janela) {
        super(controlador, janela);
        cartas.setAlignment(Pos.CENTER_LEFT);
        Button voltar = new Button("◀ Voltar");
        voltar.setOnAction(e -> janela.mostrarTela(JanelaPrincipal.INICIO));
        getChildren().addAll(cabecalho, subtitulo("Cada personagem pode ser escolhido por um único jogador."), cartas,
                voltar);
    }

    void iniciar(ConfiguracaoPartida novaConfig) {
        this.config = novaConfig;
        escolhidos.clear();
        donos.clear();
        for (int i = 0; i < config.totalJogadores(); i++) {
            escolhidos.add(null);
            donos.add(null);
        }
        escolherPersonagem(proximoHumano(0));
    }

    private int proximoHumano(int a) {
        for (int i = a; i < config.totalJogadores(); i++) {
            if (config.bots.get(i) == null) {
                return i;
            }
        }
        return -1;
    }

    /** Mostra as opções de personagem para o jogador humano de índice {@code jogador}. */
    void escolherPersonagem(int jogador) {
        if (jogador < 0) {
            concluir();
            return;
        }
        jogadorAtual = jogador;
        cabecalho.setText(config.nomes.get(jogador) + ", escolha seu personagem");
        cartas.getChildren().clear();
        int indiceCarta = 0;
        for (Personagem p : Personagem.todos()) {
            String dono = donoDe(p.getTipo());
            Label nome = new Label(p.getNome());
            nome.getStyleClass().add("carta-nome");
            Label descricao = new Label(dono == null ? p.getDescricao() : "Já escolhido por " + dono + ".");
            descricao.setWrapText(true);
            descricao.setMaxWidth(190);
            VBox conteudo = new VBox(6, nome, descricao);
            Button carta = new Button();
            carta.setGraphic(conteudo);
            carta.getStyleClass().addAll("carta", "carta-" + (indiceCarta++ % 4));
            carta.setPrefSize(220, 150);
            carta.setDisable(dono != null);
            carta.setOnAction(e -> {
                escolhidos.set(jogadorAtual, p);
                donos.set(jogadorAtual, config.nomes.get(jogadorAtual));
                escolherPersonagem(proximoHumano(jogadorAtual + 1));
            });
            cartas.getChildren().add(carta);
        }
    }

    private String donoDe(String tipo) {
        for (int i = 0; i < escolhidos.size(); i++) {
            if (escolhidos.get(i) != null && escolhidos.get(i).getTipo().equals(tipo)) {
                return donos.get(i);
            }
        }
        return null;
    }

    /** Sorteia personagens livres para os computadores, cria os jogadores e começa a partida. */
    private void concluir() {
        List<Personagem> livres = Personagem.todos();
        livres.removeIf(p -> donoDe(p.getTipo()) != null);
        Random sorteio = new Random();
        for (int i = 0; i < config.totalJogadores(); i++) {
            if (escolhidos.get(i) == null) {
                Personagem p = livres.remove(sorteio.nextInt(livres.size()));
                escolhidos.set(i, p);
                donos.set(i, config.nomes.get(i));
            }
        }
        try {
            List<Jogador> jogadores = new ArrayList<>();
            for (int i = 0; i < config.totalJogadores(); i++) {
                jogadores.add(config.bots.get(i) == null
                        ? controlador.cadastrarJogador(config.nomes.get(i), escolhidos.get(i))
                        : controlador.cadastrarComputador(config.nomes.get(i), escolhidos.get(i), config.bots.get(i)));
            }
            controlador.iniciarPartida(jogadores, config.categorias, config.rodadas, config.regra);
            janela.mostrarTela(JanelaPrincipal.PERGUNTA);
        } catch (PuftException e) {
            janela.exibirErro(e.getMessage());
            janela.mostrarTela(JanelaPrincipal.INICIO);
        }
    }

    @Override
    void aoMostrar() {
        // o conteúdo é montado por iniciar(), chamado pela janela
    }
}
