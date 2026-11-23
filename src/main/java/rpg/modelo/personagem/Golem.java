package rpg.modelo.personagem;

import rpg.modelo.item.Item;
import rpg.util.Sorte;

/**
 * Segundo monstro da masmorra: golpes pesados, mas com 30% de chance de
 * errar o alvo por completo.
 */
public class Golem extends Monstro {

    public Golem(Item... itensDeRecompensa) {
        super("Golem de Pedra", 70, 12, 90, itensDeRecompensa);
    }

    @Override
    public String atacar(Personagem alvo) {
        if (Sorte.chance(0.3)) {
            return getNome() + " golpeia com força, mas " + alvo.getNome()
                    + " esquiva — o chão se fende onde o golpe caiu.";
        }
        int dano = getForca() + Sorte.rolar(6);
        alvo.receberDano(dano);
        return getNome() + " esmaga " + alvo.getNome() + " com um punho de pedra — " + dano + " de dano.";
    }
}
