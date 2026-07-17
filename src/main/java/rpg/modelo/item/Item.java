package rpg.modelo.item;

/**
 * Raiz da hierarquia de itens do jogo.
 *
 * <p>Todo item sabe se descrever ({@link #descricao()}); o inventário e as
 * telas exibem essa descrição sem precisar conhecer o tipo concreto —
 * polimorfismo na listagem de itens.</p>
 */
public abstract class Item {

    private final String nome;
    private final Raridade raridade;

    protected Item(String nome, Raridade raridade) {
        this.nome = nome;
        this.raridade = raridade;
    }

    public String getNome() {
        return nome;
    }

    public Raridade getRaridade() {
        return raridade;
    }

    /** Descrição do efeito do item, exibida no inventário. */
    public abstract String descricao();

    @Override
    public String toString() {
        return nome;
    }
}
