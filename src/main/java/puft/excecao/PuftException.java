package puft.excecao;

/**
 * Superclasse de todas as exceções próprias do Puft!.
 * É verificada (estende Exception), então o compilador obriga a tratá-la.
 */
public class PuftException extends Exception {
    private static final long serialVersionUID = 1L;

    public PuftException(String mensagem) {
        super(mensagem);
    }
}
