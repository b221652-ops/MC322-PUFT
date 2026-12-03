package puft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.Test;
import puft.excecao.PartidaInvalidaException;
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
import puft.modelo.Resposta;
import puft.modelo.Rodada;

class PersonagemTest {
    private Pergunta mc() throws Exception {
        return new PerguntaMultiplaEscolha(1, "q", Categoria.FUTEBOL, Dificuldade.FACIL, 10,
                Arrays.asList("a", "b", "c", "d"), 0);
    }

    @Test
    void pilotoSomaBonusSoSeAcertarRapido() {
        Piloto piloto = new Piloto();
        Jogador j = new Jogador("Bia", piloto);
        Resposta rapida = new Resposta(j, "x", 3.0);
        rapida.marcarCorreta(true);
        Resposta lenta = new Resposta(j, "x", 9.0);
        lenta.marcarCorreta(true);
        Resposta errada = new Resposta(j, "x", 1.0);
        errada.marcarCorreta(false);
        assertEquals(15, piloto.ajustarPontos(10, rapida));
        assertEquals(10, piloto.ajustarPontos(10, lenta));
        assertEquals(0, piloto.ajustarPontos(0, errada));
        assertEquals(0, piloto.ajustarPontos(0, Resposta.pular(j)));
    }

    @Test
    void mecanicoConsertaUmErroPorPartida() {
        Mecanico m = new Mecanico();
        assertTrue(m.aoErrar());
        assertFalse(m.podeUsarPoder());
        assertFalse(m.aoErrar(), "O poder é de uso único");
        m.reiniciar();
        assertTrue(m.aoErrar(), "Reiniciar devolve o uso");
    }

    @Test
    void craquePulaSemPenalidadeDuasVezes() throws Exception {
        Craque c = new Craque();
        Jogador j = new Jogador("Lu", c);
        Rodada r = new Rodada(1, mc());
        assertEquals(Personagem.Efeito.PULAR_SEM_PENALIDADE, c.usarPoder(r, j));
        assertEquals(Personagem.Efeito.PULAR_SEM_PENALIDADE, c.usarPoder(r, j));
        assertEquals(Personagem.Efeito.NENHUM, c.usarPoder(r, j));
        assertEquals(0, c.getUsosRestantes());
    }

    @Test
    void chefOcultaAlternativaErradaSoParaOJogadorDele() throws Exception {
        Chef chef = new Chef(new Random(2));
        Jogador dono = new Jogador("Pe", chef);
        Jogador outro = new Jogador("Gi", new Piloto());
        Rodada r = new Rodada(1, mc());
        assertEquals(Personagem.Efeito.ALTERNATIVA_ELIMINADA, chef.usarPoder(r, dono));
        assertEquals(1, r.getAlternativasOcultas(dono).size());
        assertFalse(r.getAlternativasOcultas(dono).contains(0), "A alternativa certa nunca é cortada");
        assertTrue(r.getAlternativasOcultas(outro).isEmpty());
        assertEquals(1, chef.getUsosRestantes());
    }

    @Test
    void chefNaoGastaUsoEmPerguntaQueNaoEhMultiplaEscolha() throws Exception {
        Chef chef = new Chef(new Random(2));
        Jogador j = new Jogador("Pe", chef);
        Rodada r = new Rodada(1, new PerguntaVerdadeiroOuFalso(2, "q", Categoria.FUTEBOL, Dificuldade.FACIL, 10, true));
        assertEquals(Personagem.Efeito.NENHUM, chef.usarPoder(r, j));
        assertEquals(2, chef.getUsosRestantes());
    }

    @Test
    void fabricaCriaCadaPersonagemPeloTipo() throws Exception {
        for (Personagem p : Personagem.todos()) {
            assertEquals(p.getTipo(), Personagem.criar(p.getTipo()).getTipo());
        }
        assertEquals(4, Personagem.todos().size());
    }

    @Test
    void fabricaRecusaPersonagemDesconhecido() {
        assertThrows(PartidaInvalidaException.class, () -> Personagem.criar("MAGO"));
        assertThrows(PartidaInvalidaException.class, () -> Personagem.criar(null));
    }

    @Test
    void jogadorGravaELeDeVolta() throws Exception {
        Jogador j = new Jogador("Bia", new Craque());
        j.somarPontos(42);
        j.getPersonagem().usarPoder(new Rodada(1, mc()), j);
        Jogador lido = Jogador.deLinha(j.paraLinha());
        assertEquals("Bia", lido.getNome());
        assertEquals(42, lido.getPontos());
        assertTrue(lido.ehHumano());
        assertEquals("CRAQUE", lido.getPersonagem().getTipo());
        assertEquals(1, lido.getPersonagem().getUsosRestantes());
    }

    @Test
    void jogadorComLinhaInvalidaLancaPartidaInvalida() {
        assertThrows(PartidaInvalidaException.class, () -> Jogador.deLinha("lixo"));
        assertThrows(PartidaInvalidaException.class, () -> Jogador.deLinha("J|a|x|true|CHEF|1|-"));
    }

    @Test
    void pontosPodemFicarNegativosEOrdemDoRankingEPorPontos() {
        Jogador a = new Jogador("A", new Piloto());
        Jogador b = new Jogador("B", new Chef());
        a.somarPontos(-10);
        assertEquals(-10, a.getPontos(), "Penalidades podem deixar o jogador negativo");
        b.somarPontos(10);
        assertTrue(b.compareTo(a) < 0, "Quem tem mais pontos vem primeiro");
    }
}
