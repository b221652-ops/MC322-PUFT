package puft.modelo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import puft.excecao.PerguntaInvalidaException;

/** Pergunta com alternativas; a resposta é o texto da alternativa escolhida. */
public class PerguntaMultiplaEscolha extends Pergunta {
    private final List<String> alternativas;
    private final int indiceCorreto;

    public PerguntaMultiplaEscolha(int id, String enunciado, Categoria categoria, Dificuldade dificuldade,
            int pontosBase, List<String> alternativas, int indiceCorreto) throws PerguntaInvalidaException {
        super(id, enunciado, categoria, dificuldade, pontosBase);
        if (alternativas == null || alternativas.size() < 2) {
            throw new PerguntaInvalidaException("Uma pergunta de múltipla escolha precisa de ao menos 2 alternativas.");
        }
        List<String> copia = new ArrayList<>();
        for (String a : alternativas) {
            if (a == null || a.isBlank()) {
                throw new PerguntaInvalidaException("As alternativas não podem ser vazias.");
            }
            validarTexto(a, "alternativa");
            if (copia.contains(a.trim())) {
                throw new PerguntaInvalidaException("As alternativas não podem se repetir: \"" + a.trim() + "\"");
            }
            copia.add(a.trim());
        }
        if (indiceCorreto < 0 || indiceCorreto >= copia.size()) {
            throw new PerguntaInvalidaException("O índice da alternativa correta está fora do intervalo.");
        }
        this.alternativas = Collections.unmodifiableList(copia);
        this.indiceCorreto = indiceCorreto;
    }

    public List<String> getAlternativas() {
        return alternativas;
    }

    @Override
    public boolean verificar(String resposta) {
        return resposta != null && resposta.trim().equalsIgnoreCase(alternativas.get(indiceCorreto));
    }

    @Override
    public String getTipo() {
        return "MC";
    }

    @Override
    public String getRespostaCorreta() {
        return alternativas.get(indiceCorreto);
    }

    @Override
    public String gerarRespostaErrada(Random aleatorio) {
        List<Integer> erradas = indicesErrados(Collections.emptyList());
        return alternativas.get(erradas.get(aleatorio.nextInt(erradas.size())));
    }

    @Override
    public int eliminarAlternativaErrada(Collection<Integer> jaEliminadas, Random aleatorio) {
        List<Integer> candidatas = indicesErrados(jaEliminadas);
        // sempre sobra ao menos uma errada além da certa, para a pergunta continuar com sentido
        if (candidatas.size() <= 1) {
            return -1;
        }
        return candidatas.get(aleatorio.nextInt(candidatas.size()));
    }

    private List<Integer> indicesErrados(Collection<Integer> excluidos) {
        List<Integer> lista = new ArrayList<>();
        for (int i = 0; i < alternativas.size(); i++) {
            if (i != indiceCorreto && !excluidos.contains(i)) {
                lista.add(i);
            }
        }
        return lista;
    }

    @Override
    protected String extrasParaLinha() {
        return String.join("~", alternativas) + SEPARADOR + indiceCorreto;
    }
}
