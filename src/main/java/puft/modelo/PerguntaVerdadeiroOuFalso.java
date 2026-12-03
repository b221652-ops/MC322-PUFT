package puft.modelo;

import java.util.Random;
import puft.excecao.PerguntaInvalidaException;

/** Pergunta de verdadeiro ou falso. */
public class PerguntaVerdadeiroOuFalso extends Pergunta {
    public static final String VERDADEIRO = "Verdadeiro";
    public static final String FALSO = "Falso";

    private final boolean gabarito;

    public PerguntaVerdadeiroOuFalso(int id, String enunciado, Categoria categoria, Dificuldade dificuldade,
            int pontosBase, boolean gabarito) throws PerguntaInvalidaException {
        super(id, enunciado, categoria, dificuldade, pontosBase);
        this.gabarito = gabarito;
    }

    @Override
    public boolean verificar(String resposta) {
        if (resposta == null) {
            return false;
        }
        String r = resposta.trim().toLowerCase();
        boolean disseVerdadeiro = r.equals("verdadeiro") || r.equals("v") || r.equals("true");
        boolean disseFalso = r.equals("falso") || r.equals("f") || r.equals("false");
        if (!disseVerdadeiro && !disseFalso) {
            return false;
        }
        return disseVerdadeiro == gabarito;
    }

    @Override
    public String getTipo() {
        return "VF";
    }

    @Override
    public String getRespostaCorreta() {
        return gabarito ? VERDADEIRO : FALSO;
    }

    @Override
    public String gerarRespostaErrada(Random aleatorio) {
        return gabarito ? FALSO : VERDADEIRO;
    }

    @Override
    protected String extrasParaLinha() {
        return gabarito ? "V" : "F";
    }
}
