package rpg.modelo.item;

import rpg.modelo.personagem.Personagem;

/**
 * Contrato dos itens consumíveis: podem ser usados em um personagem e narram
 * o resultado. Quem consome um {@code Usavel} não precisa saber se é uma
 * poção de cura, de mana ou qualquer consumível futuro.
 */
public interface Usavel {

    /** Aplica o efeito no alvo e devolve a linha narrativa do que aconteceu. */
    String usar(Personagem alvo);
}
