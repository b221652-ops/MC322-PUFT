package puft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import puft.estrategia.PontuacaoNormal;
import puft.estrategia.BotFacil;
import puft.excecao.PartidaInvalidaException;
import puft.modelo.Categoria;
import puft.modelo.Chef;
import puft.modelo.Craque;
import puft.modelo.Dificuldade;
import puft.modelo.Jogador;
import puft.modelo.Mecanico;
import puft.modelo.Partida;
import puft.modelo.Pergunta;
import puft.modelo.PerguntaVerdadeiroOuFalso;
import puft.modelo.Piloto;
import puft.modelo.Resposta;
import puft.modelo.StatusPartida;

class PartidaTest {
    private List<Pergunta> perguntas(int n) throws Exception {
        List<Pergunta> lista = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            lista.add(new PerguntaVerdadeiroOuFalso(i, "pergunta " + i, Categoria.FUTEBOL, Dificuldade.FACIL, 10, true));
        }
        return lista;
    }

    private Partida nova(int rodadas, Jogador... jogadores) throws Exception {
        Partida p = new Partida(1, rodadas, Arrays.asList(Categoria.FUTEBOL), new PontuacaoNormal());
        for (Jogador j : jogadores) {
            p.adicionarJogador(j);
        }
        p.definirPerguntas(perguntas(rodadas));
        return p;
    }

    @Test
    void partidaCompletaComDoisJogadoresAteOFim() throws Exception {
        Jogador a = new Jogador("Ana", new Piloto());
        Jogador b = new Jogador("Beto", new Chef());
        Partida p = nova(2, a, b);
        assertEquals(StatusPartida.CONFIGURANDO, p.getStatus());
        p.iniciar();
        assertEquals(StatusPartida.EM_ANDAMENTO, p.getStatus());
        assertSame(a, p.getJogadorDaVez());
        assertEquals(1, p.getRodadaAtual());

        assertEquals(15, p.registrarResposta(a, new Resposta(a, "V", 2)), "Acerto rápido do Piloto: 10 + 5 de bônus");
        assertSame(b, p.getJogadorDaVez());
        assertEquals(-10, p.registrarResposta(b, new Resposta(b, "F", 2)), "Erro tira 10 pontos");
        assertEquals(2, p.getRodadaAtual(), "Os dois responderam: abre a rodada 2");
        assertSame(a, p.getJogadorDaVez());

        p.registrarResposta(a, new Resposta(a, "V", 8));
        p.registrarResposta(b, new Resposta(b, "V", 8));
        assertEquals(StatusPartida.FINALIZADA, p.getStatus());
        assertEquals(a, p.getVencedor());
        assertEquals(25, a.getPontos());
        assertEquals(0, b.getPontos());
        assertEquals(Arrays.asList(a, b), p.getPlacar());
    }

    @Test
    void empateTemVariosVencedores() throws Exception {
        Jogador a = new Jogador("Ana", new Mecanico());
        Jogador b = new Jogador("Beto", new Chef());
        Partida p = nova(1, a, b);
        p.iniciar();
        p.registrarResposta(a, new Resposta(a, "V", 9));
        p.registrarResposta(b, new Resposta(b, "V", 9));
        assertEquals(2, p.getVencedores().size());
    }

    @Test
    void pularComumTiraPontosEPulodoCraqueNao() throws Exception {
        Jogador a = new Jogador("Ana", new Mecanico());
        Jogador b = new Jogador("Beto", new Craque());
        a.somarPontos(20);
        Partida p = nova(1, a, b);
        p.iniciar();
        assertEquals(-5, p.registrarResposta(a, Resposta.pular(a)));
        assertEquals(15, a.getPontos());
        assertEquals(0, p.registrarResposta(b, Resposta.pular(b, true)));
    }

    @Test
    void naoPermiteMaisDeQuatroJogadores() throws Exception {
        Partida p = new Partida(1, 1, Arrays.asList(Categoria.FUTEBOL), new PontuacaoNormal());
        p.adicionarJogador(new Jogador("A", new Piloto()));
        p.adicionarJogador(new Jogador("B", new Mecanico()));
        p.adicionarJogador(new Jogador("C", new Craque()));
        p.adicionarJogador(new Jogador("D", new Chef()));
        assertThrows(PartidaInvalidaException.class, () -> p.adicionarJogador(new Jogador("E", new Piloto())));
        assertEquals(4, p.getJogadores().size());
    }

    @Test
    void naoPermiteNomeNemPersonagemRepetidos() throws Exception {
        Partida p = new Partida(1, 1, Arrays.asList(Categoria.FUTEBOL), new PontuacaoNormal());
        p.adicionarJogador(new Jogador("Ana", new Piloto()));
        assertThrows(PartidaInvalidaException.class, () -> p.adicionarJogador(new Jogador("ana", new Chef())));
        assertThrows(PartidaInvalidaException.class, () -> p.adicionarJogador(new Jogador("Beto", new Piloto())));
    }

    @Test
    void naoIniciaSemJogadoresOuSemHumano() throws Exception {
        Partida vazia = new Partida(1, 1, Arrays.asList(Categoria.FUTEBOL), new PontuacaoNormal());
        vazia.definirPerguntas(perguntas(1));
        assertThrows(PartidaInvalidaException.class, vazia::iniciar);

        Partida soBot = new Partida(2, 1, Arrays.asList(Categoria.FUTEBOL), new PontuacaoNormal());
        soBot.adicionarJogador(new Jogador("Robô", new Piloto(), new BotFacil()));
        soBot.definirPerguntas(perguntas(1));
        assertThrows(PartidaInvalidaException.class, soBot::iniciar);
    }

    @Test
    void naoIniciaSemPerguntasDefinidas() throws Exception {
        Partida p = new Partida(1, 2, Arrays.asList(Categoria.FUTEBOL), new PontuacaoNormal());
        p.adicionarJogador(new Jogador("A", new Piloto()));
        assertThrows(PartidaInvalidaException.class, p::iniciar);
        assertThrows(PartidaInvalidaException.class, () -> p.definirPerguntas(perguntas(1)));
    }

    @Test
    void construtorRecusaConfiguracaoInvalida() {
        assertThrows(PartidaInvalidaException.class, () -> new Partida(1, 0, Arrays.asList(Categoria.FUTEBOL), new PontuacaoNormal()));
        assertThrows(PartidaInvalidaException.class, () -> new Partida(1, 3, new ArrayList<>(), new PontuacaoNormal()));
        assertThrows(PartidaInvalidaException.class, () -> new Partida(1, 3, null, new PontuacaoNormal()));
        assertThrows(PartidaInvalidaException.class, () -> new Partida(1, 3, Arrays.asList(Categoria.FUTEBOL), null));
    }

    @Test
    void naoAceitaRespostaForaDaVezNemDepoisDoFim() throws Exception {
        Jogador a = new Jogador("Ana", new Piloto());
        Jogador b = new Jogador("Beto", new Chef());
        Partida p = nova(1, a, b);
        assertThrows(PartidaInvalidaException.class, () -> p.registrarResposta(a, new Resposta(a, "V", 1)),
                "Partida ainda não iniciada");
        p.iniciar();
        assertThrows(PartidaInvalidaException.class, () -> p.registrarResposta(b, new Resposta(b, "V", 1)),
                "Não é a vez do Beto");
        p.registrarResposta(a, new Resposta(a, "V", 1));
        p.registrarResposta(b, new Resposta(b, "V", 1));
        assertThrows(PartidaInvalidaException.class, () -> p.registrarResposta(a, new Resposta(a, "V", 1)));
        assertThrows(PartidaInvalidaException.class, p::encerrar, "Já encerrada");
        assertThrows(PartidaInvalidaException.class, () -> p.adicionarJogador(new Jogador("C", new Craque())));
        assertFalse(p.getJogadores().isEmpty());
    }

    @Test
    void gravaELeDeVoltaOEstadoDaPartida() throws Exception {
        Jogador a = new Jogador("Ana", new Piloto());
        Jogador b = new Jogador("Beto", new Chef());
        List<Pergunta> todas = perguntas(3);
        Partida p = new Partida(7, 3, Arrays.asList(Categoria.FUTEBOL, Categoria.ROBOTICA), new PontuacaoNormal());
        p.adicionarJogador(a);
        p.adicionarJogador(b);
        p.definirPerguntas(todas);
        p.iniciar();
        p.registrarResposta(a, new Resposta(a, "V", 9));

        Partida lida = Partida.deLinha(p.paraLinha(), todas);
        lida.restaurarJogador(Jogador.deLinha(a.paraLinha()));
        lida.restaurarJogador(Jogador.deLinha(b.paraLinha()));
        lida.concluirRestauracao();
        assertEquals(7, lida.getId());
        assertEquals(3, lida.getTotalRodadas());
        assertEquals(1, lida.getRodadaAtual());
        assertEquals("Beto", lida.getJogadorDaVez().getNome());
        assertEquals(StatusPartida.EM_ANDAMENTO, lida.getStatus());
        assertEquals(2, lida.getCategorias().size());
        assertEquals(10, lida.getJogadores().get(0).getPontos());
    }

    @Test
    void linhaDePartidaInvalidaLancaPartidaInvalida() throws Exception {
        List<Pergunta> todas = perguntas(1);
        assertThrows(PartidaInvalidaException.class, () -> Partida.deLinha("lixo", todas));
        assertThrows(PartidaInvalidaException.class,
                () -> Partida.deLinha("P|1|1|1|0|EM_ANDAMENTO|FUTEBOL|Normal|99", todas), "Pergunta inexistente");
        assertThrows(PartidaInvalidaException.class,
                () -> Partida.deLinha("P|1|1|1|0|VOANDO|FUTEBOL|Normal|1", todas), "Status desconhecido");
        assertTrue(Partida.deLinha("P|1|1|1|0|EM_ANDAMENTO|FUTEBOL|Normal|1", todas) != null);
    }
}
