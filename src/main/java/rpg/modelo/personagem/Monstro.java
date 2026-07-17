package rpg.modelo.personagem;

import java.util.List;

import rpg.modelo.item.Item;
import rpg.util.Sorte;

/**
 * Raiz dos inimigos da masmorra. Além dos atributos de {@link Personagem},
 * todo monstro carrega a recompensa que entrega ao grupo que o derrota: XP
 * e, opcionalmente, um item de loot.
 *
 * <p>{@link #agir(List)} é o comportamento de turno do monstro fora de
 * batalha manual — por padrão sorteia um alvo entre os heróis vivos e
 * ataca; o {@link DragaoAncestral} sobrescreve para intercalar a Baforada
 * Flamejante.</p>
 */
public abstract class Monstro extends Personagem {

    private final int recompensaXp;
    private final Item itemDeRecompensa;

    protected Monstro(String nome, int pvMax, int forca, int recompensaXp, Item itemDeRecompensa) {
        super(nome, pvMax, forca);
        this.recompensaXp = recompensaXp;
        this.itemDeRecompensa = itemDeRecompensa;
    }

    public int getRecompensaXp() {
        return recompensaXp;
    }

    public Item getItemDeRecompensa() {
        return itemDeRecompensa;
    }

    /** Sorteia um alvo entre os heróis vivos e devolve a narrativa do ataque. */
    public String agir(List<Heroi> heroisVivos) {
        Heroi alvo = heroisVivos.get(Sorte.indice(heroisVivos.size()));
        return atacar(alvo);
    }
}
