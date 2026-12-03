package puft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import puft.estrategia.PontuacaoPorSequencia;
import puft.excecao.BancoDePerguntasException;
import puft.excecao.PerguntaInvalidaException;
import puft.modelo.Categoria;
import puft.modelo.Craque;
import puft.modelo.Dificuldade;
import puft.modelo.Jogador;
import puft.modelo.Partida;
import puft.modelo.Pergunta;
import puft.modelo.PerguntaMultiplaEscolha;
import puft.modelo.PerguntaNumerica;
import puft.modelo.PerguntaVerdadeiroOuFalso;
import puft.modelo.Piloto;
import puft.modelo.Resposta;
import puft.modelo.StatusPartida;
import puft.persistencia.BancoDePerguntas;
import puft.persistencia.Ranking;
import puft.persistencia.RepositorioPartidas;

class PersistenciaTest {
    @TempDir
    Path pasta;

    private Pergunta mc(int id, String texto, Categoria c) throws Exception {
        return new PerguntaMultiplaEscolha(id, texto, c, Dificuldade.FACIL, 10, Arrays.asList("a", "b", "c"), 0);
    }

    private Pergunta vf(int id, String texto, Categoria c) throws Exception {
        return new PerguntaVerdadeiroOuFalso(id, texto, c, Dificuldade.FACIL, 10, true);
    }

    // ---------- banco de perguntas ----------

    @Test
    void bancoGravaELeAsTresEspeciesDePergunta() throws Exception {
        String arquivo = pasta.resolve("perguntas.txt").toString();
        BancoDePerguntas banco = new BancoDePerguntas(arquivo);
        banco.adicionar(vf(1, "Pergunta vf", Categoria.FUTEBOL));
        banco.adicionar(new PerguntaMultiplaEscolha(2, "Pergunta mc", Categoria.ROBOTICA, Dificuldade.MEDIO, 10,
                Arrays.asList("a", "b", "c"), 2));
        banco.adicionar(new PerguntaNumerica(3, "Pergunta num", Categoria.FORMULA_SAE, Dificuldade.DIFICIL, 10, 80, 0));
        banco.salvar();

        BancoDePerguntas outro = new BancoDePerguntas(arquivo);
        outro.carregar();
        assertEquals(3, outro.getPerguntas().size());
        assertEquals(1, outro.contarPorCategoria(Categoria.ROBOTICA));
        assertEquals(0, outro.contarPorCategoria(Categoria.CULTURA_GERAL));
        assertEquals("c", outro.getPerguntas().get(1).getRespostaCorreta());
    }

    @Test
    void bancoIgnoraComentariosELinhasEmBranco() throws Exception {
        Path arq = pasta.resolve("p.txt");
        Files.write(arq, Arrays.asList("# comentário", "", "VF|1|FUTEBOL|FACIL|10|ok|V"), StandardCharsets.UTF_8);
        BancoDePerguntas banco = new BancoDePerguntas(arq.toString());
        banco.carregar();
        assertEquals(1, banco.getPerguntas().size());
    }

    @Test
    void bancoComArquivoAusenteLancaBancoDePerguntasException() {
        BancoDePerguntas banco = new BancoDePerguntas(pasta.resolve("nao-existe.txt").toString());
        assertThrows(BancoDePerguntasException.class, banco::carregar);
    }

    @Test
    void bancoComLinhaCorrompidaInformaONumeroDaLinha() throws Exception {
        Path arq = pasta.resolve("p.txt");
        Files.write(arq, Arrays.asList("VF|1|FUTEBOL|FACIL|10|ok|V", "isto não é uma pergunta"), StandardCharsets.UTF_8);
        BancoDePerguntas banco = new BancoDePerguntas(arq.toString());
        BancoDePerguntasException e = assertThrows(BancoDePerguntasException.class, banco::carregar);
        assertTrue(e.getMessage().contains("linha 2"), e.getMessage());
        assertTrue(banco.getPerguntas().isEmpty(), "Um arquivo corrompido não deixa o banco pela metade");
    }

    @Test
    void bancoComIdentificadorRepetidoNoArquivoLancaExcecao() throws Exception {
        Path arq = pasta.resolve("p.txt");
        Files.write(arq, Arrays.asList("VF|1|FUTEBOL|FACIL|10|a|V", "VF|1|FUTEBOL|FACIL|10|b|V"), StandardCharsets.UTF_8);
        assertThrows(BancoDePerguntasException.class, () -> new BancoDePerguntas(arq.toString()).carregar());
    }

    @Test
    void bancoRecusaPerguntaRepetida() throws Exception {
        BancoDePerguntas banco = new BancoDePerguntas(pasta.resolve("p.txt").toString());
        banco.adicionar(vf(1, "Mesma pergunta", Categoria.FUTEBOL));
        assertThrows(PerguntaInvalidaException.class, () -> banco.adicionar(vf(1, "Outra", Categoria.FUTEBOL)));
        assertThrows(PerguntaInvalidaException.class, () -> banco.adicionar(vf(2, "mesma PERGUNTA", Categoria.FUTEBOL)));
        assertThrows(PerguntaInvalidaException.class, () -> banco.adicionar(null));
        assertEquals(2, banco.proximoId());
    }

    @Test
    void sorteioNaoRepetePerguntaEFiltraPorCategoria() throws Exception {
        BancoDePerguntas banco = new BancoDePerguntas(pasta.resolve("p.txt").toString(), new Random(11));
        for (int i = 1; i <= 6; i++) {
            banco.adicionar(mc(i, "futebol " + i, Categoria.FUTEBOL));
        }
        banco.adicionar(vf(8, "futebol verdadeiro ou falso", Categoria.FUTEBOL));
        banco.adicionar(mc(7, "robótica", Categoria.ROBOTICA));
        List<Pergunta> sorteadas = banco.sortear(Arrays.asList(Categoria.FUTEBOL), 6);
        assertEquals(6, sorteadas.stream().map(Pergunta::getId).distinct().count());
        assertTrue(sorteadas.stream().allMatch(p -> p.getCategoria() == Categoria.FUTEBOL));
    }

    @Test
    void sorteioComPoucasPerguntasLancaExcecao() throws Exception {
        BancoDePerguntas banco = new BancoDePerguntas(pasta.resolve("p.txt").toString());
        banco.adicionar(mc(1, "a", Categoria.FUTEBOL));
        assertThrows(BancoDePerguntasException.class, () -> banco.sortear(Arrays.asList(Categoria.FUTEBOL), 2));
        assertThrows(BancoDePerguntasException.class, () -> banco.sortear(Arrays.asList(Categoria.ROBOTICA), 1));
        assertThrows(BancoDePerguntasException.class, () -> banco.sortear(Arrays.asList(Categoria.FUTEBOL), 0));
    }

    @Test
    void bancoPadraoDoProgramaEhValidoETemTodasAsCategorias() throws Exception {
        Path destino = pasta.resolve("padrao.txt");
        try (java.io.InputStream in = getClass().getResourceAsStream("/perguntas_padrao.txt")) {
            Files.copy(in, destino);
        }
        BancoDePerguntas banco = new BancoDePerguntas(destino.toString());
        banco.carregar();
        for (Categoria c : Categoria.values()) {
            assertTrue(banco.contarPorCategoria(c) >= 10, "Poucas perguntas em " + c);
        }
        for (Pergunta p : banco.getPerguntas()) {
            assertTrue(p.verificar(p.getRespostaCorreta()), "Gabarito inválido na pergunta " + p.getId());
        }
    }

    // ---------- ranking ----------

    @Test
    void rankingOrdenaGravaELeEIgnoraComputador() throws Exception {
        String arquivo = pasta.resolve("ranking.txt").toString();
        Ranking ranking = new Ranking(arquivo);
        Jogador a = new Jogador("Ana", new Piloto());
        a.somarPontos(30);
        Jogador b = new Jogador("Beto", new Craque());
        b.somarPontos(50);
        Jogador robo = new Jogador("Robô", new Piloto(), new puft.estrategia.BotFacil());
        robo.somarPontos(99);
        ranking.registrar(a);
        ranking.registrar(b);
        ranking.registrar(robo);
        ranking.registrar(null);
        assertEquals(2, ranking.tamanho());
        assertEquals("Beto", ranking.top(1).get(0).getNome());
        ranking.salvar();

        Ranking lido = new Ranking(arquivo);
        lido.carregar();
        assertEquals(2, lido.top(10).size());
        assertEquals(50, lido.top(10).get(0).getPontos());
        assertEquals("CRAQUE", lido.top(10).get(0).getPersonagem().getTipo());
        assertEquals(0, lido.top(0).size());
    }

    @Test
    void rankingSemArquivoComecaVazioEArquivoCorrompidoLancaExcecao() throws Exception {
        Ranking vazio = new Ranking(pasta.resolve("nada.txt").toString());
        vazio.carregar();
        assertEquals(0, vazio.tamanho());

        Path ruim = pasta.resolve("ruim.txt");
        Files.write(ruim, Arrays.asList("isto não é um jogador"), StandardCharsets.UTF_8);
        assertThrows(BancoDePerguntasException.class, () -> new Ranking(ruim.toString()).carregar());
    }

    // ---------- partidas salvas ----------

    @Test
    void salvaERetomaPartidaComSequenciaDeAcertos() throws Exception {
        List<Pergunta> todas = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            todas.add(vf(i, "p" + i, Categoria.FUTEBOL));
        }
        Partida p = new Partida(5, 3, Arrays.asList(Categoria.FUTEBOL), new PontuacaoPorSequencia());
        Jogador a = new Jogador("Ana", new Piloto());
        p.adicionarJogador(a);
        p.definirPerguntas(todas);
        p.iniciar();
        p.registrarResposta(a, new Resposta(a, "V", 9));
        p.registrarResposta(a, new Resposta(a, "V", 9));
        assertEquals(22, a.getPontos());

        RepositorioPartidas repo = new RepositorioPartidas(pasta.resolve("partidas").toString());
        repo.salvar(p, "minha partida");
        assertEquals(Arrays.asList("minha partida"), repo.listar());

        Partida retomada = repo.carregar("minha partida", todas);
        assertEquals(StatusPartida.EM_ANDAMENTO, retomada.getStatus());
        assertEquals(3, retomada.getRodadaAtual());
        Jogador ana = retomada.getJogadores().get(0);
        assertEquals(22, ana.getPontos());
        retomada.registrarResposta(ana, new Resposta(ana, "V", 9));
        assertEquals(22 + 14, ana.getPontos(), "A sequência de 2 acertos continuou: 10 + 2*2");
        assertEquals(StatusPartida.FINALIZADA, retomada.getStatus());
    }

    @Test
    void repositorioRecusaNomesInvalidosEPartidasInexistentes() throws Exception {
        RepositorioPartidas repo = new RepositorioPartidas(pasta.resolve("partidas").toString());
        assertEquals(0, repo.listar().size());
        assertThrows(BancoDePerguntasException.class, () -> repo.carregar("nao-existe", new ArrayList<>()));
        assertThrows(BancoDePerguntasException.class, () -> repo.carregar("../fora", new ArrayList<>()));
        assertThrows(BancoDePerguntasException.class, () -> repo.carregar(null, new ArrayList<>()));
        assertThrows(BancoDePerguntasException.class, () -> repo.carregar("   ", new ArrayList<>()));
    }

    @Test
    void repositorioComArquivoCorrompidoLancaExcecao() throws Exception {
        Path dir = Files.createDirectories(pasta.resolve("partidas"));
        Files.write(dir.resolve("estragada.puft"), Arrays.asList("P|1|2", "J|x"), StandardCharsets.UTF_8);
        Files.write(dir.resolve("vazia.puft"), new ArrayList<String>(), StandardCharsets.UTF_8);
        RepositorioPartidas repo = new RepositorioPartidas(dir.toString());
        assertThrows(BancoDePerguntasException.class, () -> repo.carregar("estragada", new ArrayList<>()));
        assertThrows(BancoDePerguntasException.class, () -> repo.carregar("vazia", new ArrayList<>()));
    }
}
