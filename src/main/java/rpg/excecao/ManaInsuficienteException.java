package rpg.excecao;

/**
 * Lançada quando o Mago tenta usar a Cura Arcana sem mana suficiente.
 * O turno do herói não é consumido: a tela avisa e o jogador escolhe outra ação.
 */
public class ManaInsuficienteException extends JogoException {

    public ManaInsuficienteException(int manaAtual, int custo) {
        super("Mana insuficiente: a Cura Arcana exige " + custo
                + " de mana, mas restam apenas " + manaAtual + ".");
    }
}
