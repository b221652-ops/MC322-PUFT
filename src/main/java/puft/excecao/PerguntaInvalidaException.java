package puft.excecao;

/** Lançada em caso de pergunta mal formada ou inválida. */
public class PerguntaInvalidaException extends PuftException {
    private static final long serialVersionUID = 1L;

    public PerguntaInvalidaException(String mensagem) {
        super(mensagem);
    }
}
