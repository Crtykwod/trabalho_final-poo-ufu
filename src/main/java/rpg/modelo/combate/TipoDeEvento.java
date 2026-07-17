package rpg.modelo.combate;

/**
 * Categoriza cada linha da {@link Cronica} para que a GUI colora a narração
 * de acordo com o tipo de evento — ataque, habilidade, item, recompensa ou
 * mensagem de sistema.
 */
public enum TipoDeEvento {
    ATAQUE,
    HABILIDADE,
    ITEM,
    RECOMPENSA,
    SISTEMA
}
