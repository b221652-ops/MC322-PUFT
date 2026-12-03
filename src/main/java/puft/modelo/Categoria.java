package puft.modelo;

/** Categorias de perguntas do jogo. */
public enum Categoria {
    FUTEBOL("Futebol"),
    ROBOTICA("Robótica"),
    FORMULA_SAE("Fórmula SAE"),
    CULTURA_GERAL("Cultura geral");

    private final String rotulo;

    Categoria(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
