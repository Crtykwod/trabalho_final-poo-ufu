package rpg.servico;

import rpg.modelo.item.Arma;
import rpg.modelo.item.Raridade;
import rpg.modelo.personagem.DragaoAncestral;
import rpg.modelo.personagem.Goblin;
import rpg.modelo.personagem.Golem;
import rpg.modelo.personagem.Monstro;

/**
 * Fábrica dos monstros da masmorra, um por batalha vencida do grupo: Goblin,
 * Golem e, a partir da terceira batalha, o Dragão Ancestral. Cada monstro já
 * nasce equipado com o item de loot que entrega ao grupo vencedor.
 */
public class GeradorDeMonstros {

    /**
     * Gera o monstro da próxima batalha a partir do número de batalhas já
     * vencidas pelo grupo. O loot da primeira batalha é determinístico
     * (Espada Curta) — a demo nunca depende de sorte no primeiro loot.
     */
    public Monstro gerarParaBatalha(int batalhasVencidas) {
        return switch (batalhasVencidas) {
            case 0 -> new Goblin(new Arma("Espada Curta", Raridade.COMUM, 3));
            case 1 -> new Golem(new Arma("Cajado Rúnico", Raridade.RARO, 5));
            default -> new DragaoAncestral(new Arma("Lâmina Dracônica", Raridade.LENDARIO, 8));
        };
    }
}
