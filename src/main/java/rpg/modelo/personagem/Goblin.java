package rpg.modelo.personagem;

import rpg.modelo.item.Item;
import rpg.util.Sorte;

/**
 * Monstro mais fraco da masmorra: dano baixo, pouca variação. Implementação
 * curta e didática — o primeiro adversário do grupo.
 */
public class Goblin extends Monstro {

    public Goblin(Item... itensDeRecompensa) {
        super("Goblin", 40, 7, 60, itensDeRecompensa);
    }

    @Override
    public String atacar(Personagem alvo) {
        int dano = getForca() + Sorte.rolar(4);
        alvo.receberDano(dano);
        return getNome() + " ataca " + alvo.getNome() + " com uma adaga enferrujada — " + dano + " de dano.";
    }
}
