package puft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;
import puft.excecao.PerguntaInvalidaException;
import puft.modelo.Categoria;
import puft.modelo.Dificuldade;
import puft.modelo.Pergunta;
import puft.modelo.PerguntaMultiplaEscolha;
import puft.modelo.PerguntaNumerica;
import puft.modelo.PerguntaVerdadeiroOuFalso;

class PerguntaTest {
    private PerguntaMultiplaEscolha mc() throws PerguntaInvalidaException {
        return new PerguntaMultiplaEscolha(1, "Capital do Brasil?", Categoria.CULTURA_GERAL, Dificuldade.FACIL, 10,
                Arrays.asList("São Paulo", "Brasília", "Rio", "Salvador"), 1);
    }

    @Test
    void multiplaEscolhaConfereTextoDaAlternativaIgnorandoCaixa() throws Exception {
        PerguntaMultiplaEscolha p = mc();
        assertTrue(p.verificar("Brasília"));
        assertTrue(p.verificar("  brasília "));
        assertFalse(p.verificar("Rio"));
        assertFalse(p.verificar(null));
        assertEquals("Brasília", p.getRespostaCorreta());
    }

    @Test
    void verdadeiroOuFalsoAceitaVariacoesEDescartaLixo() throws Exception {
        PerguntaVerdadeiroOuFalso p = new PerguntaVerdadeiroOuFalso(2, "O Sol é uma estrela.", Categoria.CULTURA_GERAL,
                Dificuldade.FACIL, 10, true);
        assertTrue(p.verificar("Verdadeiro"));
        assertTrue(p.verificar("v"));
        assertFalse(p.verificar("Falso"));
        assertFalse(p.verificar("talvez"));
        assertFalse(p.verificar(null));
        assertEquals("Falso", p.gerarRespostaErrada(new Random(1)));
    }

    @Test
    void numericaUsaToleranciaEAceitaVirgula() throws Exception {
        PerguntaNumerica p = new PerguntaNumerica(3, "Quanto é pi com 2 casas?", Categoria.CULTURA_GERAL,
                Dificuldade.MEDIO, 10, 3.14, 0.01);
        assertTrue(p.verificar("3,14"));
        assertTrue(p.verificar("3.15"));
        assertFalse(p.verificar("3.2"));
        assertFalse(p.verificar("abc"));
        assertFalse(p.verificar(null));
        assertFalse(p.verificar(p.gerarRespostaErrada(new Random(7))));
    }

    @Test
    void pontosDependemDaDificuldade() throws Exception {
        PerguntaVerdadeiroOuFalso facil = new PerguntaVerdadeiroOuFalso(1, "a", Categoria.FUTEBOL, Dificuldade.FACIL, 10, true);
        PerguntaVerdadeiroOuFalso dificil = new PerguntaVerdadeiroOuFalso(2, "b", Categoria.FUTEBOL, Dificuldade.DIFICIL, 10, true);
        assertEquals(10, facil.getPontos());
        assertEquals(30, dificil.getPontos());
    }

    @Test
    void polimorfismoDeVerificarComListaDePerguntas() throws Exception {
        List<Pergunta> lista = Arrays.asList(mc(),
                new PerguntaVerdadeiroOuFalso(2, "x", Categoria.FUTEBOL, Dificuldade.FACIL, 10, false),
                new PerguntaNumerica(3, "y", Categoria.ROBOTICA, Dificuldade.FACIL, 10, 8, 0));
        for (Pergunta p : lista) {
            assertTrue(p.verificar(p.getRespostaCorreta()), "A resposta correta deve ser aceita: " + p.getTipo());
            assertFalse(p.verificar(p.gerarRespostaErrada(new Random(3))), "A resposta errada deve ser recusada: " + p.getTipo());
        }
    }

    @Test
    void cadaTipoGravaELeDeVoltaDoArquivo() throws Exception {
        Pergunta[] originais = {mc(),
                new PerguntaVerdadeiroOuFalso(2, "x", Categoria.FUTEBOL, Dificuldade.MEDIO, 10, false),
                new PerguntaNumerica(3, "y", Categoria.ROBOTICA, Dificuldade.DIFICIL, 5, 8.5, 0.5)};
        for (Pergunta original : originais) {
            Pergunta lida = Pergunta.deLinha(original.paraLinha());
            assertEquals(original.paraLinha(), lida.paraLinha());
            assertEquals(original.getTipo(), lida.getTipo());
        }
    }

    @Test
    void chefEliminaApenasErradasESempreDeixaUmaErrada() throws Exception {
        PerguntaMultiplaEscolha p = mc();
        Set<Integer> eliminadas = new HashSet<>();
        Random r = new Random(5);
        int primeira = p.eliminarAlternativaErrada(eliminadas, r);
        assertTrue(primeira >= 0 && primeira != 1);
        eliminadas.add(primeira);
        int segunda = p.eliminarAlternativaErrada(eliminadas, r);
        assertTrue(segunda >= 0 && segunda != 1 && segunda != primeira);
        eliminadas.add(segunda);
        assertEquals(-1, p.eliminarAlternativaErrada(eliminadas, r), "Deve sobrar uma errada além da certa");
    }

    @Test
    void eliminarAlternativaNaoSeAplicaAOutrosTipos() throws Exception {
        PerguntaVerdadeiroOuFalso p = new PerguntaVerdadeiroOuFalso(2, "x", Categoria.FUTEBOL, Dificuldade.FACIL, 10, true);
        assertEquals(-1, p.eliminarAlternativaErrada(Collections.emptySet(), new Random()));
    }

    // ---------- exceções ----------

    @Test
    void enunciadoVazioLancaPerguntaInvalida() {
        assertThrows(PerguntaInvalidaException.class,
                () -> new PerguntaVerdadeiroOuFalso(1, "  ", Categoria.FUTEBOL, Dificuldade.FACIL, 10, true));
    }

    @Test
    void enunciadoComSeparadorLancaPerguntaInvalida() {
        assertThrows(PerguntaInvalidaException.class,
                () -> new PerguntaVerdadeiroOuFalso(1, "a | b", Categoria.FUTEBOL, Dificuldade.FACIL, 10, true));
    }

    @Test
    void pontosNaoPositivosLancamPerguntaInvalida() {
        assertThrows(PerguntaInvalidaException.class,
                () -> new PerguntaVerdadeiroOuFalso(1, "a", Categoria.FUTEBOL, Dificuldade.FACIL, 0, true));
    }

    @Test
    void multiplaEscolhaInvalidaLancaPerguntaInvalida() {
        assertThrows(PerguntaInvalidaException.class, () -> new PerguntaMultiplaEscolha(1, "a", Categoria.FUTEBOL,
                Dificuldade.FACIL, 10, Arrays.asList("só uma"), 0));
        assertThrows(PerguntaInvalidaException.class, () -> new PerguntaMultiplaEscolha(1, "a", Categoria.FUTEBOL,
                Dificuldade.FACIL, 10, Arrays.asList("a", "b"), 5));
        assertThrows(PerguntaInvalidaException.class, () -> new PerguntaMultiplaEscolha(1, "a", Categoria.FUTEBOL,
                Dificuldade.FACIL, 10, Arrays.asList("a", "a"), 0));
    }

    @Test
    void toleranciaNegativaLancaPerguntaInvalida() {
        assertThrows(PerguntaInvalidaException.class,
                () -> new PerguntaNumerica(1, "a", Categoria.FUTEBOL, Dificuldade.FACIL, 10, 1, -0.5));
    }

    @Test
    void linhasMalFormadasLancamPerguntaInvalida() {
        assertThrows(PerguntaInvalidaException.class, () -> Pergunta.deLinha(null));
        assertThrows(PerguntaInvalidaException.class, () -> Pergunta.deLinha("MC|1|FUTEBOL"));
        assertThrows(PerguntaInvalidaException.class, () -> Pergunta.deLinha("XX|1|FUTEBOL|FACIL|10|a|b"));
        assertThrows(PerguntaInvalidaException.class, () -> Pergunta.deLinha("VF|um|FUTEBOL|FACIL|10|a|V"));
        assertThrows(PerguntaInvalidaException.class, () -> Pergunta.deLinha("VF|1|NADA|FACIL|10|a|V"));
    }
}
