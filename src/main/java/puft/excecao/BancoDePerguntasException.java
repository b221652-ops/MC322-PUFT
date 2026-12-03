package puft.excecao;

/** Lançada em caso de arquivo ausente, ilegível ou corrompido. */
public class BancoDePerguntasException extends PuftException {
    private static final long serialVersionUID = 1L;

    public BancoDePerguntasException(String mensagem) {
        super(mensagem);
    }
}
