package puft.excecao;

/** Lançada em caso de partida ou ação inválida. */
public class PartidaInvalidaException extends PuftException {
    private static final long serialVersionUID = 1L;

    public PartidaInvalidaException(String mensagem) {
        super(mensagem);
    }
}
