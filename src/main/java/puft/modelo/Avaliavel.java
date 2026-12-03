package puft.modelo;

/** Algo que sabe conferir se uma resposta está certa. */
public interface Avaliavel {
    boolean verificar(String resposta);
}
