package rpg.modelo.combate;

/**
 * Estado corrente de uma {@link Batalha}, substituindo flags booleanas
 * soltas como "acabou" ou "venceu".
 */
public enum EstadoBatalha {
    EM_ANDAMENTO,
    VITORIA,
    DERROTA,
    FUGA
}
