package rpg.modelo.personagem;

import java.util.List;

import rpg.modelo.item.Item;
import rpg.util.Sorte;

/**
 * Raiz dos inimigos da masmorra. Além dos atributos de {@link Personagem},
 * todo monstro carrega a recompensa que entrega ao grupo que o derrota: XP
 * e zero ou mais itens de loot.
 *
 * <p>{@link #agir(List)} é o comportamento de turno do monstro fora de
 * batalha manual — por padrão sorteia um alvo entre os heróis vivos e
 * ataca; o {@link DragaoAncestral} sobrescreve para intercalar a Baforada
 * Flamejante.</p>
 */
public abstract class Monstro extends Personagem {

    private final int recompensaXp;
    private final List<Item> itensDeRecompensa;

    protected Monstro(String nome, int pvMax, int forca, int recompensaXp, Item... itensDeRecompensa) {
        super(nome, pvMax, forca);
        this.recompensaXp = recompensaXp;
        this.itensDeRecompensa = List.of(itensDeRecompensa);
    }

    public int getRecompensaXp() {
        return recompensaXp;
    }

    public List<Item> getItensDeRecompensa() {
        return itensDeRecompensa;
    }

    /** Sorteia um alvo entre os heróis vivos e devolve a narrativa do ataque. */
    public String agir(List<Heroi> heroisVivos) {
        Heroi alvo = heroisVivos.get(Sorte.indice(heroisVivos.size()));
        return atacar(alvo);
    }
}
