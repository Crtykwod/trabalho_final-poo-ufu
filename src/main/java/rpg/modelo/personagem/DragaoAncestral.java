package rpg.modelo.personagem;

import java.util.List;

import rpg.modelo.item.Item;
import rpg.util.Sorte;

/**
 * O chefe da masmorra. Conta os próprios turnos: a cada 3º turno, em vez do
 * ataque normal, solta a Baforada Flamejante — uma rolagem de dano
 * independente para CADA herói vivo (sem dobrar o dano individual).
 */
public class DragaoAncestral extends Monstro {

    private int turnos = 0;

    public DragaoAncestral(Item... itensDeRecompensa) {
        super("Dragão Ancestral", 120, 10, 150, itensDeRecompensa);
    }

    @Override
    public String atacar(Personagem alvo) {
        int dano = getForca() + Sorte.rolar(6);
        alvo.receberDano(dano);
        return getNome() + " rasga " + alvo.getNome() + " com suas garras — " + dano + " de dano!";
    }

    @Override
    public String agir(List<Heroi> heroisVivos) {
        turnos++;
        if (turnos % 3 != 0) {
            return super.agir(heroisVivos);
        }
        StringBuilder narrativa = new StringBuilder(getNome() + " inspira fundo e solta uma Baforada Flamejante sobre o grupo!");
        for (Heroi heroi : heroisVivos) {
            int dano = getForca() + Sorte.rolar(6);
            heroi.receberDano(dano);
            narrativa.append("\n").append(heroi.getNome()).append(" é queimado pelas chamas — ").append(dano).append(" de dano!");
        }
        return narrativa.toString();
    }
}
