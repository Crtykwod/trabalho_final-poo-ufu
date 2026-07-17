package rpg.modelo.item;

import rpg.modelo.personagem.Personagem;

/** Consumível que restaura pontos de vida, limitado ao máximo do alvo. */
public class PocaoDeCura extends Item implements Usavel {

    private final int potencia;

    public PocaoDeCura(String nome, Raridade raridade, int potencia) {
        super(nome, raridade);
        this.potencia = potencia;
    }

    public int getPotencia() {
        return potencia;
    }

    @Override
    public String usar(Personagem alvo) {
        int curado = alvo.curar(potencia);
        if (curado == 0) {
            return alvo.getNome() + " bebe " + getNome() + ", mas já está com a vida cheia.";
        }
        return alvo.getNome() + " bebe " + getNome() + " e recupera "
                + curado + " pontos de vida.";
    }

    @Override
    public String descricao() {
        return "Poção (restaura até " + potencia + " de vida)";
    }
}
