package puft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import puft.controle.ControladorJogo;
import puft.estrategia.BotDificil;
import puft.estrategia.PontuacaoNormal;
import puft.excecao.BancoDePerguntasException;
import puft.excecao.PartidaInvalidaException;
import puft.excecao.PuftException;
import puft.modelo.Categoria;
import puft.modelo.Chef;
import puft.modelo.Craque;
import puft.modelo.Dificuldade;
import puft.modelo.Jogador;
import puft.modelo.Mecanico;
import puft.modelo.Personagem;
import puft.modelo.Pergunta;
import puft.modelo.PerguntaMultiplaEscolha;
import puft.modelo.PerguntaVerdadeiroOuFalso;
import puft.modelo.Piloto;
import puft.modelo.StatusPartida;

/** Testes de ponta a ponta: do controlador até os arquivos, com o banco de perguntas padrão. */
class ControladorJogoTest {
    @TempDir
    Path pasta;

    private ControladorJogo controlador;

    @BeforeEach
    void preparar() throws Exception {
        controlador = new ControladorJogo(pasta.toString(), new Random(42));
    }

    private static List<Categoria> todasAsCategorias() {
        return Arrays.asList(Categoria.values());
    }

    @Test
    void primeiraExecucaoCriaOBancoPadraoNaPastaDeDados() {
        assertTrue(Files.exists(pasta.resolve("perguntas.txt")));
        for (Categoria c : Categoria.values()) {
            assertTrue(controlador.contarPerguntas(c) >= 10);
        }
    }

    @Test
    void respostaCertaSoApareceDepoisQueTodosRespondemARodada() throws Exception {
        Jogador ana = controlador.cadastrarJogador("Ana", new Piloto());
        Jogador leo = controlador.cadastrarJogador("Leo", new Chef());
        controlador.iniciarPartida(Arrays.asList(ana, leo), todasAsCategorias(), 3, new PontuacaoNormal());
        Pergunta p = controlador.getPerguntaAtual();
        controlador.responder("resposta errada de propósito 123", 5);
        assertFalse(controlador.getMensagem().contains(p.getRespostaCorreta()),
                "O próximo jogador não pode ver a resposta certa da mesma pergunta");
        assertFalse(controlador.getMensagem().contains("Errou") || controlador.getMensagem().contains("Acertou"),
                "O próximo jogador não pode saber se o anterior acertou");
        controlador.responder(p.getRespostaCorreta(), 5);
        assertTrue(controlador.getMensagem().contains(p.getRespostaCorreta()), "No fim da rodada a resposta aparece");
        assertTrue(controlador.getMensagem().contains("Ana") && controlador.getMensagem().contains("Leo"));
    }

    @Test
    void jogoHumanoCompletoAcertandoTudoEntraNoRanking() throws Exception {
        Jogador ana = controlador.cadastrarJogador("Ana", new Piloto());
        controlador.iniciarPartida(Arrays.asList(ana), todasAsCategorias(), 3, new PontuacaoNormal());
        assertTrue(controlador.existePartidaEmAndamento());
        int rodadas = 0;
        while (controlador.existePartidaEmAndamento()) {
            Pergunta p = controlador.getPerguntaAtual();
            assertNotNull(p);
            assertTrue(controlador.responder(p.getRespostaCorreta(), 10), "Resposta certa deve acertar");
            rodadas++;
        }
        assertEquals(3, rodadas);
        assertTrue(controlador.partidaFinalizada());
        assertTrue(ana.getPontos() >= 30, "Pelo menos 10 pontos por acerto");
        assertEquals(1, controlador.getRankingTop(10).size());
        assertEquals("Ana", controlador.getRankingTop(10).get(0).getNome());

        ControladorJogo reaberto = new ControladorJogo(pasta.toString());
        assertEquals(1, reaberto.getRankingTop(10).size(), "O ranking foi gravado em arquivo");
    }

    @Test
    void computadorJogaSozinhoDepoisDoHumano() throws Exception {
        Jogador ana = controlador.cadastrarJogador("Ana", new Piloto());
        Jogador robo = controlador.cadastrarComputador("Robô", new Chef(), new BotDificil(new Random(1)));
        controlador.iniciarPartida(Arrays.asList(ana, robo), todasAsCategorias(), 2, new PontuacaoNormal());
        assertEquals(ana, controlador.getJogadorDaVez());
        controlador.responder(controlador.getPerguntaAtual().getRespostaCorreta(), 4);
        assertEquals(ana, controlador.getJogadorDaVez(), "O computador já respondeu e a vez voltou para a Ana");
        assertFalse(controlador.getHistorico().isEmpty());
        controlador.pularPergunta();
        assertTrue(controlador.partidaFinalizada());
        assertEquals(1, controlador.getRankingTop(10).size(), "Só humanos entram no ranking");
    }

    @Test
    void mecanicoGanhaNovaTentativaUmaVez() throws Exception {
        Jogador ana = controlador.cadastrarJogador("Ana", new Mecanico());
        controlador.iniciarPartida(Arrays.asList(ana), todasAsCategorias(), 2, new PontuacaoNormal());
        Pergunta p = controlador.getPerguntaAtual();
        assertFalse(controlador.responder(p.gerarRespostaErrada(new Random(9)), 5));
        assertEquals(1, controlador.getPartidaAtual().getRodadaAtual(), "Continua na mesma rodada");
        assertEquals(0, ana.getPontos());
        assertTrue(controlador.getMensagem().contains("consertou"));
        assertTrue(controlador.responder(p.getRespostaCorreta(), 5));
        assertEquals(2, controlador.getPartidaAtual().getRodadaAtual());
        Pergunta segunda = controlador.getPerguntaAtual();
        assertFalse(controlador.responder(segunda.gerarRespostaErrada(new Random(9)), 5));
        assertTrue(controlador.partidaFinalizada(), "O uso do Mecânico acabou: o erro conta");
    }

    @Test
    void craquePulaSemPerderPontosNoPoderEPerdeNoPuloComum() throws Exception {
        Jogador ana = controlador.cadastrarJogador("Ana", new Craque());
        ana.somarPontos(50);
        controlador.iniciarPartida(Arrays.asList(ana), todasAsCategorias(), 3, new PontuacaoNormal());
        controlador.usarPoderAtual();
        assertEquals(50, ana.getPontos());
        assertEquals(2, controlador.getPartidaAtual().getRodadaAtual());
        controlador.pularPergunta();
        assertEquals(45, ana.getPontos());
    }

    @Test
    void chefCortaAlternativaSoQuandoAPerguntaEhDeMultiplaEscolha() throws Exception {
        Jogador ana = controlador.cadastrarJogador("Ana", new Chef(new Random(4)));
        controlador.iniciarPartida(Arrays.asList(ana), Arrays.asList(Categoria.CULTURA_GERAL), 8, new PontuacaoNormal());
        boolean cortou = false;
        while (controlador.existePartidaEmAndamento()) {
            Pergunta p = controlador.getPerguntaAtual();
            if ("MC".equals(p.getTipo()) && !cortou) {
                assertTrue(controlador.getAlternativasOcultas().isEmpty());
                controlador.usarPoderAtual();
                assertEquals(1, controlador.getAlternativasOcultas().size());
                cortou = true;
            }
            controlador.responder(p.getRespostaCorreta(), 3);
        }
        assertTrue(cortou, "Com 8 perguntas de cultura geral há ao menos uma de múltipla escolha");
    }

    @Test
    void salvaERetomaPartidaPeloControlador() throws Exception {
        Jogador ana = controlador.cadastrarJogador("Ana", new Piloto());
        Jogador beto = controlador.cadastrarJogador("Beto", new Craque());
        controlador.iniciarPartida(Arrays.asList(ana, beto), todasAsCategorias(), 3, new PontuacaoNormal());
        controlador.responder(controlador.getPerguntaAtual().getRespostaCorreta(), 2);
        controlador.salvarPartida("jogo de teste");
        assertEquals(Arrays.asList("jogo de teste"), controlador.listarPartidasSalvas());

        ControladorJogo outro = new ControladorJogo(pasta.toString());
        outro.carregarPartida("jogo de teste");
        assertTrue(outro.existePartidaEmAndamento());
        assertEquals("Beto", outro.getJogadorDaVez().getNome());
        assertEquals(controlador.getPerguntaAtual().getId(), outro.getPerguntaAtual().getId());
        assertEquals(15, outro.getPartidaAtual().getJogadores().get(0).getPontos());
    }

    @Test
    void cadastraPerguntaNovaEGravaNoArquivo() throws Exception {
        int id = controlador.proximoIdPergunta();
        Pergunta nova = new PerguntaMultiplaEscolha(id, "Pergunta nova do grupo?", Categoria.FUTEBOL,
                Dificuldade.FACIL, 10, Arrays.asList("Sim", "Não", "Talvez"), 0);
        int antes = controlador.contarPerguntas(Categoria.FUTEBOL);
        controlador.cadastrarPergunta(nova);
        assertEquals(antes + 1, controlador.contarPerguntas(Categoria.FUTEBOL));
        assertEquals(antes + 1, new ControladorJogo(pasta.toString()).contarPerguntas(Categoria.FUTEBOL));
        assertThrows(PuftException.class, () -> controlador.cadastrarPergunta(nova), "Pergunta repetida");
    }

    // ---------- erros tratados em vez de travar ----------

    @Test
    void cadastroDeJogadorInvalidoLancaPartidaInvalida() {
        assertThrows(PartidaInvalidaException.class, () -> controlador.cadastrarJogador("   ", new Piloto()));
        assertThrows(PartidaInvalidaException.class, () -> controlador.cadastrarJogador(null, new Piloto()));
        assertThrows(PartidaInvalidaException.class, () -> controlador.cadastrarJogador("a|b", new Piloto()));
        assertThrows(PartidaInvalidaException.class,
                () -> controlador.cadastrarJogador("x".repeat(ControladorJogo.TAMANHO_MAX_NOME + 1), new Piloto()));
        assertThrows(PartidaInvalidaException.class, () -> controlador.cadastrarJogador("Ana", null));
        assertThrows(PartidaInvalidaException.class, () -> controlador.cadastrarComputador("Robô", new Piloto(), null));
    }

    @Test
    void acoesSemPartidaEmAndamentoLancamExcecaoEmVezDeQuebrar() {
        assertThrows(PartidaInvalidaException.class, () -> controlador.responder("V", 1));
        assertThrows(PartidaInvalidaException.class, controlador::pularPergunta);
        assertThrows(PartidaInvalidaException.class, controlador::usarPoderAtual);
        assertThrows(PartidaInvalidaException.class, () -> controlador.salvarPartida("x"));
    }

    @Test
    void configuracaoInvalidaDePartidaLancaExcecao() throws Exception {
        Jogador ana = controlador.cadastrarJogador("Ana", new Piloto());
        List<Jogador> um = Arrays.asList(ana);
        assertThrows(PartidaInvalidaException.class,
                () -> controlador.iniciarPartida(new ArrayList<>(), todasAsCategorias(), 3, new PontuacaoNormal()));
        assertThrows(PartidaInvalidaException.class,
                () -> controlador.iniciarPartida(um, new ArrayList<>(), 3, new PontuacaoNormal()));
        assertThrows(PartidaInvalidaException.class,
                () -> controlador.iniciarPartida(um, todasAsCategorias(), 0, new PontuacaoNormal()));
        assertThrows(BancoDePerguntasException.class,
                () -> controlador.iniciarPartida(um, todasAsCategorias(), 500, new PontuacaoNormal()),
                "Mais rodadas do que perguntas no banco");
        assertFalse(controlador.existePartidaEmAndamento());
    }

    @Test
    void doisJogadoresNaoPodemEscolherOMesmoPersonagem() throws Exception {
        Jogador a = controlador.cadastrarJogador("Ana", new Piloto());
        Jogador b = controlador.cadastrarJogador("Beto", new Piloto());
        assertThrows(PartidaInvalidaException.class,
                () -> controlador.iniciarPartida(Arrays.asList(a, b), todasAsCategorias(), 2, new PontuacaoNormal()));
    }

    @Test
    void computadorNaoRespondePeloHumano() throws Exception {
        Jogador ana = controlador.cadastrarJogador("Ana", new Piloto());
        controlador.iniciarPartida(Arrays.asList(ana), todasAsCategorias(), 1, new PontuacaoNormal());
        controlador.responder("qualquer coisa", 1);
        assertEquals(StatusPartida.FINALIZADA, controlador.getPartidaAtual().getStatus());
        assertThrows(PartidaInvalidaException.class, () -> controlador.responder("V", 1));
    }

    @Test
    void pastaDeDadosComBancoCorrompidoLancaExcecaoNaAbertura() throws Exception {
        Path outra = Files.createDirectories(pasta.resolve("outra"));
        Files.write(outra.resolve("perguntas.txt"), Arrays.asList("linha quebrada"));
        assertThrows(BancoDePerguntasException.class, () -> new ControladorJogo(outra.toString()));
    }

    @Test
    void personagensSaoReiniciadosAoComecarNovaPartida() throws Exception {
        Personagem craque = new Craque();
        Jogador ana = controlador.cadastrarJogador("Ana", craque);
        controlador.iniciarPartida(Arrays.asList(ana), todasAsCategorias(), 3, new PontuacaoNormal());
        controlador.usarPoderAtual();
        assertEquals(1, craque.getUsosRestantes());
        controlador.iniciarPartida(Arrays.asList(ana), todasAsCategorias(), 3, new PontuacaoNormal());
        assertEquals(2, craque.getUsosRestantes());
    }
}
