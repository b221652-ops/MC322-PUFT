package puft.modelo;

import java.util.Locale;
import java.util.Random;
import puft.excecao.PerguntaInvalidaException;

/** Pergunta cuja resposta é um número, aceita dentro de uma tolerância. */
public class PerguntaNumerica extends Pergunta {
    private final double valorCorreto;
    private final double tolerancia;

    public PerguntaNumerica(int id, String enunciado, Categoria categoria, Dificuldade dificuldade,
            int pontosBase, double valorCorreto, double tolerancia) throws PerguntaInvalidaException {
        super(id, enunciado, categoria, dificuldade, pontosBase);
        if (tolerancia < 0 || Double.isNaN(tolerancia) || Double.isNaN(valorCorreto)) {
            throw new PerguntaInvalidaException("A tolerância da pergunta numérica não pode ser negativa.");
        }
        this.valorCorreto = valorCorreto;
        this.tolerancia = tolerancia;
    }

    @Override
    public boolean verificar(String resposta) {
        if (resposta == null) {
            return false;
        }
        try {
            double valor = Double.parseDouble(resposta.trim().replace(',', '.'));
            return Math.abs(valor - valorCorreto) <= tolerancia;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public String getTipo() {
        return "NUM";
    }

    @Override
    public String getRespostaCorreta() {
        return formatar(valorCorreto);
    }

    @Override
    public String gerarRespostaErrada(Random aleatorio) {
        return formatar(valorCorreto + tolerancia + 1 + aleatorio.nextInt(10));
    }

    @Override
    protected String extrasParaLinha() {
        return formatar(valorCorreto) + SEPARADOR + formatar(tolerancia);
    }

    private static String formatar(double v) {
        if (v == Math.rint(v) && Math.abs(v) < 1e15) {
            return String.valueOf((long) v);
        }
        return String.format(Locale.ROOT, "%s", v);
    }
}
