package rpg.excecao;

/**
 * Lançada ao tentar guardar um item com todos os espaços do inventário
 * ocupados — por exemplo, ao coletar a recompensa de uma batalha.
 */
public class InventarioCheioException extends JogoException {

    public InventarioCheioException(String nomeDoItem, int capacidade) {
        super("O inventário está cheio (" + capacidade
                + " espaços): não há lugar para " + nomeDoItem + ".");
    }
}
