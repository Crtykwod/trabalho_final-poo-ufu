package rpg.modelo.combate;

/**
 * Uma linha imutável da {@link Cronica}: o texto narrado e o
 * {@link TipoDeEvento} que ele representa, usado pela GUI para colorir a
 * narração por tipo de evento.
 */
public final class LinhaDaCronica {

    private final String texto;
    private final TipoDeEvento tipo;

    public LinhaDaCronica(String texto, TipoDeEvento tipo) {
        this.texto = texto;
        this.tipo = tipo;
    }

    public String getTexto() {
        return texto;
    }

    public TipoDeEvento getTipo() {
        return tipo;
    }
}
