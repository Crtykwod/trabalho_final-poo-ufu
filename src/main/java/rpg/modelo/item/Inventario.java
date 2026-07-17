package rpg.modelo.item;

import java.util.ArrayList;
import java.util.List;

import rpg.excecao.InventarioCheioException;

/**
 * Inventário compartilhado do grupo, com capacidade fixa de espaços.
 *
 * <p>Relação de <strong>agregação</strong>: o inventário guarda itens criados
 * fora dele (o loot nasce com o monstro e migra para cá) — os itens existem
 * independentemente do inventário. Já o inventário em si é
 * <strong>composto</strong> pelo grupo, que o cria no próprio construtor.</p>
 */
public class Inventario {

    public static final int CAPACIDADE = 8;

    private final List<Item> itens = new ArrayList<>();

    /**
     * Guarda um item no inventário.
     *
     * @throws InventarioCheioException se todos os espaços estiverem ocupados
     */
    public void adicionar(Item item) throws InventarioCheioException {
        if (estaCheio()) {
            throw new InventarioCheioException(item.getNome(), CAPACIDADE);
        }
        itens.add(item);
    }

    public void remover(Item item) {
        itens.remove(item);
    }

    /** Lista imutável dos itens — ninguém altera o inventário por fora. */
    public List<Item> listar() {
        return List.copyOf(itens);
    }

    public boolean estaCheio() {
        return itens.size() >= CAPACIDADE;
    }

    public int quantidadeDeItens() {
        return itens.size();
    }
}
