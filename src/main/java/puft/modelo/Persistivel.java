package puft.modelo;

/**
 * Objeto que pode ser gravado em arquivo de texto como uma linha.
 * A leitura é feita pelas fábricas estáticas de cada classe (por exemplo, {@code Pergunta.deLinha}).
 */
public interface Persistivel {
    String paraLinha();
}
