package puft.modelo;

import java.util.Collection;
import java.util.Random;
import puft.excecao.PerguntaInvalidaException;

/**
 * Classe abstrata base de todas as perguntas. O jogo sempre fala com {@code Pergunta},
 * e cada subclasse decide como conferir a resposta (polimorfismo).
 */
public abstract class Pergunta implements Avaliavel, Persistivel {
    /** Separador de campos nas linhas dos arquivos. */
    public static final String SEPARADOR = "|";

    private final int id;
    private final String enunciado;
    private final Categoria categoria;
    private final Dificuldade dificuldade;
    private final int pontosBase;

    protected Pergunta(int id, String enunciado, Categoria categoria, Dificuldade dificuldade, int pontosBase)
            throws PerguntaInvalidaException {
        if (enunciado == null || enunciado.isBlank()) {
            throw new PerguntaInvalidaException("O enunciado da pergunta não pode ser vazio.");
        }
        validarTexto(enunciado, "enunciado");
        if (categoria == null || dificuldade == null) {
            throw new PerguntaInvalidaException("A pergunta precisa de categoria e dificuldade.");
        }
        if (pontosBase <= 0) {
            throw new PerguntaInvalidaException("Os pontos base da pergunta devem ser positivos.");
        }
        this.id = id;
        this.enunciado = enunciado.trim();
        this.categoria = categoria;
        this.dificuldade = dificuldade;
        this.pontosBase = pontosBase;
    }

    /** Recusa textos com os caracteres usados como separadores nos arquivos. */
    protected static void validarTexto(String texto, String campo) throws PerguntaInvalidaException {
        if (texto.contains("|") || texto.contains("~") || texto.contains("\n") || texto.contains("\r")) {
            throw new PerguntaInvalidaException(
                    "O campo \"" + campo + "\" não pode conter os caracteres | ou ~ nem quebra de linha.");
        }
    }

    public int getId() {
        return id;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public Dificuldade getDificuldade() {
        return dificuldade;
    }

    public int getPontosBase() {
        return pontosBase;
    }

    /** Pontos que a pergunta vale para um acerto simples: base vezes o multiplicador da dificuldade. */
    public int getPontos() {
        return pontosBase * dificuldade.getMultiplicador();
    }

    @Override
    public abstract boolean verificar(String resposta);

    /** Código curto do tipo da pergunta, usado nos arquivos (MC, VF, NUM). */
    public abstract String getTipo();

    /** Resposta certa em texto, no mesmo formato que {@link #verificar(String)} aceita. */
    public abstract String getRespostaCorreta();

    /** Uma resposta errada plausível; usada pelo computador quando "erra" de propósito. */
    public abstract String gerarRespostaErrada(Random aleatorio);

    /** Campos extras específicos do tipo, já separados por {@link #SEPARADOR}. */
    protected abstract String extrasParaLinha();

    /**
     * Elimina uma alternativa errada ainda visível (poder do Chef).
     * Só faz sentido em múltipla escolha; nos outros tipos devolve -1.
     *
     * @return índice eliminado, ou -1 se não for possível eliminar
     */
    public int eliminarAlternativaErrada(Collection<Integer> jaEliminadas, Random aleatorio) {
        return -1;
    }

    @Override
    public String paraLinha() {
        return String.join(SEPARADOR, getTipo(), String.valueOf(id), categoria.name(), dificuldade.name(),
                String.valueOf(pontosBase), enunciado, extrasParaLinha());
    }

    /** Fábrica: lê uma pergunta a partir de uma linha de arquivo. */
    public static Pergunta deLinha(String linha) throws PerguntaInvalidaException {
        if (linha == null) {
            throw new PerguntaInvalidaException("Linha de pergunta ausente.");
        }
        String[] c = linha.split("\\|", -1);
        if (c.length < 7) {
            throw new PerguntaInvalidaException("Linha de pergunta incompleta: \"" + linha + "\"");
        }
        try {
            int id = Integer.parseInt(c[1].trim());
            Categoria cat = Categoria.valueOf(c[2].trim());
            Dificuldade dif = Dificuldade.valueOf(c[3].trim());
            int pontos = Integer.parseInt(c[4].trim());
            String enunciado = c[5];
            switch (c[0].trim()) {
                case "MC":
                    if (c.length < 8) {
                        throw new PerguntaInvalidaException("Pergunta de múltipla escolha sem gabarito.");
                    }
                    return new PerguntaMultiplaEscolha(id, enunciado, cat, dif, pontos,
                            java.util.Arrays.asList(c[6].split("~", -1)), Integer.parseInt(c[7].trim()));
                case "VF":
                    return new PerguntaVerdadeiroOuFalso(id, enunciado, cat, dif, pontos, c[6].trim().equals("V"));
                case "NUM":
                    if (c.length < 8) {
                        throw new PerguntaInvalidaException("Pergunta numérica sem tolerância.");
                    }
                    return new PerguntaNumerica(id, enunciado, cat, dif, pontos,
                            Double.parseDouble(c[6].trim()), Double.parseDouble(c[7].trim()));
                default:
                    throw new PerguntaInvalidaException("Tipo de pergunta desconhecido: \"" + c[0] + "\"");
            }
        } catch (IllegalArgumentException e) {
            throw new PerguntaInvalidaException("Linha de pergunta com valor inválido: \"" + linha + "\"");
        }
    }
}
