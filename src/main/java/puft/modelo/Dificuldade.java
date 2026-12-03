package puft.modelo;

/** Nível de dificuldade de uma pergunta; o multiplicador vale sobre os pontos base. */
public enum Dificuldade {
    FACIL("Fácil", 1),
    MEDIO("Médio", 2),
    DIFICIL("Difícil", 3);

    private final String rotulo;
    private final int multiplicador;

    Dificuldade(String rotulo, int multiplicador) {
        this.rotulo = rotulo;
        this.multiplicador = multiplicador;
    }

    public int getMultiplicador() {
        return multiplicador;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
