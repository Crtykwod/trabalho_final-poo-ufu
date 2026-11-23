package rpg.servico;

import java.util.List;
import java.util.function.Supplier;

import rpg.modelo.item.Arma;
import rpg.modelo.item.PocaoDeCura;
import rpg.modelo.item.Raridade;
import rpg.modelo.personagem.DragaoAncestral;
import rpg.modelo.personagem.Esqueleto;
import rpg.modelo.personagem.Goblin;
import rpg.modelo.personagem.Golem;
import rpg.modelo.personagem.Monstro;

/**
 * Fábrica dos monstros da masmorra, um por batalha vencida do grupo: Goblin,
 * Esqueleto, Golem e, por fim, o Dragão Ancestral. Cada monstro já nasce
 * equipado com os itens de loot que entrega ao grupo vencedor.
 *
 * <p>A lista {@link #SEQUENCIA} é a única fonte da verdade sobre a masmorra:
 * o fim de jogo ({@link #totalDeBatalhas()}) é o tamanho dela, então
 * acrescentar um monstro aqui ajusta o fim de jogo sozinho.</p>
 */
public class GeradorDeMonstros {

    /**
     * Receitas, não instâncias: cada batalha precisa de um monstro novo (com
     * PV cheio e contadores zerados). O loot é determinístico — a demo nunca
     * depende de sorte nos itens.
     */
    private static final List<Supplier<Monstro>> SEQUENCIA = List.of(
            () -> new Goblin(new Arma("Espada Curta", Raridade.COMUM, 3)),
            () -> new Esqueleto(new Arma("Arco de Osso", Raridade.RARO, 4),
                    new PocaoDeCura("Poção de Cura Maior", Raridade.RARO, 50)),
            () -> new Golem(new Arma("Cajado Rúnico", Raridade.RARO, 5),
                    new Arma("Espada de Fogo", Raridade.RARO, 7)),
            () -> new DragaoAncestral(new Arma("Lâmina Dracônica", Raridade.LENDARIO, 8)));

    /**
     * Gera o monstro da próxima batalha a partir do número de batalhas já
     * vencidas pelo grupo. Depois do último, repete o chefe.
     */
    public Monstro gerarParaBatalha(int batalhasVencidas) {
        int indice = Math.min(batalhasVencidas, SEQUENCIA.size() - 1);
        return SEQUENCIA.get(indice).get();
    }

    /** Quantas vitórias o grupo precisa para zerar a masmorra (vencer o chefe). */
    public int totalDeBatalhas() {
        return SEQUENCIA.size();
    }
}
