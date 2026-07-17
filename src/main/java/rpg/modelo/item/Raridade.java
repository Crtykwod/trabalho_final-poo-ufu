package rpg.modelo.item;

/** Classificação dos itens; a GUI usa a raridade para colorir a listagem. */
public enum Raridade {

    COMUM("Comum"),
    RARO("Raro"),
    LENDARIO("Lendário");

    private final String rotulo;

    Raridade(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
