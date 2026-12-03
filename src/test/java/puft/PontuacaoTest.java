package puft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;
import puft.estrategia.BotDificil;
import puft.estrategia.BotFacil;
import puft.estrategia.BotMedio;
import puft.estrategia.EstrategiaBot;
import puft.estrategia.EstrategiaPontuacao;
import puft.estrategia.PontuacaoNormal;
import puft.estrategia.PontuacaoPorSequencia;
import puft.estrategia.PontuacaoPorTempo;
import puft.excecao.PartidaInvalidaException;
import puft.modelo.Categoria;
import puft.modelo.Dificuldade;
import puft.modelo.Jogador;
import puft.modelo.Pergunta;
import puft.modelo.PerguntaVerdadeiroOuFalso;
import puft.modelo.Piloto;
import puft.modelo.Resposta;

class PontuacaoTest {
    private final Jogador jogador = new Jogador("Bia", new Piloto());

    private Pergunta pergunta(Dificuldade d) throws Exception {
        return new PerguntaVerdadeiroOuFalso(1, "q", Categoria.FUTEBOL, d, 10, true);
    }

    private Resposta resposta(boolean correta, double tempo) {
        Resposta r = new Resposta(jogador, "x", tempo);
        r.marcarCorreta(correta);
        return r;
    }

    @Test
    void normalDaPontosDaPerguntaSoNoAcerto() throws Exception {
        EstrategiaPontuacao e = new PontuacaoNormal();
        assertEquals(20, e.calcular(pergunta(Dificuldade.MEDIO), resposta(true, 3), jogador));
        assertEquals(-10, e.calcular(pergunta(Dificuldade.MEDIO), resposta(false, 3), jogador), "Erro tira 10");
    }

    @Test
    void puloTemPenalidadeExcetoSeForDoCraque() throws Exception {
        EstrategiaPontuacao e = new PontuacaoNormal();
        assertEquals(-5, e.calcular(pergunta(Dificuldade.FACIL), Resposta.pular(jogador), jogador));
        assertEquals(0, e.calcular(pergunta(Dificuldade.FACIL), Resposta.pular(jogador, true), jogador));
    }

    @Test
    void porTempoPremiaQuemAcertaMaisRapido() throws Exception {
        EstrategiaPontuacao e = new PontuacaoPorTempo(20);
        Pergunta p = pergunta(Dificuldade.FACIL);
        assertEquals(15, e.calcular(p, resposta(true, 0), jogador), "Resposta instantânea vale +50%");
        assertEquals(13, e.calcular(p, resposta(true, 10), jogador));
        assertEquals(10, e.calcular(p, resposta(true, 20), jogador));
        assertEquals(10, e.calcular(p, resposta(true, 99), jogador), "Passou do tempo: só os pontos base");
        assertEquals(-10, e.calcular(p, resposta(false, 1), jogador));
    }

    @Test
    void porTempoComTempoInvalidoUsaOPadrao() throws Exception {
        EstrategiaPontuacao e = new PontuacaoPorTempo(-3);
        assertEquals(10, e.calcular(pergunta(Dificuldade.FACIL), resposta(true, PontuacaoPorTempo.TEMPO_PADRAO), jogador));
    }

    @Test
    void porSequenciaSomaBonusEZeraAoErrar() throws Exception {
        EstrategiaPontuacao e = new PontuacaoPorSequencia();
        Pergunta p = pergunta(Dificuldade.FACIL);
        assertEquals(10, e.calcular(p, resposta(true, 1), jogador));
        assertEquals(12, e.calcular(p, resposta(true, 1), jogador));
        assertEquals(14, e.calcular(p, resposta(true, 1), jogador));
        assertEquals(-10, e.calcular(p, resposta(false, 1), jogador));
        assertEquals(10, e.calcular(p, resposta(true, 1), jogador), "A sequência recomeçou");
        e.calcular(p, Resposta.pular(jogador), jogador);
        assertEquals(10, e.calcular(p, resposta(true, 1), jogador), "Pular também zera");
    }

    @Test
    void porSequenciaGuardaERestauraEstado() throws Exception {
        PontuacaoPorSequencia e = new PontuacaoPorSequencia();
        Pergunta p = pergunta(Dificuldade.FACIL);
        e.calcular(p, resposta(true, 1), jogador);
        e.calcular(p, resposta(true, 1), jogador);
        assertEquals(2, e.estado().get("Bia"));
        PontuacaoPorSequencia nova = new PontuacaoPorSequencia();
        nova.restaurar("Bia", 2);
        assertEquals(14, nova.calcular(p, resposta(true, 1), jogador));
    }

    @Test
    void fabricaDePontuacaoPorNome() throws Exception {
        assertEquals(PontuacaoNormal.NOME, EstrategiaPontuacao.porNome(PontuacaoNormal.NOME).getNome());
        assertEquals(PontuacaoPorTempo.NOME, EstrategiaPontuacao.porNome(PontuacaoPorTempo.NOME).getNome());
        assertEquals(PontuacaoPorSequencia.NOME, EstrategiaPontuacao.porNome(PontuacaoPorSequencia.NOME).getNome());
        assertThrows(PartidaInvalidaException.class, () -> EstrategiaPontuacao.porNome("Mágica"));
    }

    @Test
    void botsAcertamComFrequenciaCrescente() throws Exception {
        Pergunta p = pergunta(Dificuldade.FACIL);
        EstrategiaBot[] bots = {new BotFacil(new Random(1)), new BotMedio(new Random(1)), new BotDificil(new Random(1))};
        int[] acertos = new int[3];
        for (int i = 0; i < 2000; i++) {
            for (int b = 0; b < 3; b++) {
                if (p.verificar(bots[b].escolherResposta(p))) {
                    acertos[b]++;
                }
            }
        }
        assertTrue(acertos[0] < acertos[1] && acertos[1] < acertos[2], "Fácil < Médio < Difícil");
        assertTrue(acertos[2] > 1600, "O difícil acerta cerca de 90%");
    }

    @Test
    void fabricaDeBotPorNivel() throws Exception {
        assertEquals("Fácil", EstrategiaBot.porNivel("Fácil").getNivel());
        assertEquals("Difícil", EstrategiaBot.porNivel("Difícil").getNivel());
        assertThrows(PartidaInvalidaException.class, () -> EstrategiaBot.porNivel("Impossível"));
    }
}
