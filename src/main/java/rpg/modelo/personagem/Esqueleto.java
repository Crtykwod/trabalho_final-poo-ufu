package rpg.modelo.personagem;

import rpg.modelo.item.Item;
import rpg.util.Sorte;

/**
 * Segundo monstro da masmorra, entre o Goblin e o Golem: golpe médio, mas
 * com 25% de chance de os ossos estalarem e ele golpear de novo no mesmo
 * turno — um segundo golpe mais fraco, só com a rolagem do dado.
 */
public class Esqueleto extends Monstro {

    public Esqueleto(Item... itensDeRecompensa) {
        super("Esqueleto", 55, 8, 75, itensDeRecompensa);
    }

    @Override
    public String atacar(Personagem alvo) {
        int dano = getForca() + Sorte.rolar(4);
        String narrativa = getNome() + " acerta " + alvo.getNome() + " com uma espada de osso — " + dano + " de dano.";
        if (Sorte.chance(0.25)) {
            int extra = Sorte.rolar(4);
            dano += extra;
            narrativa += " Os ossos estalam e ele golpeia de novo — mais " + extra + " de dano!";
        }
        alvo.receberDano(dano);
        return narrativa;
    }
}
