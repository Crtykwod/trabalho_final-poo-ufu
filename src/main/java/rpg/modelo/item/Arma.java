package rpg.modelo.item;

/**
 * Item equipável que aumenta o dano do herói. O bônus é lido no momento do
 * cálculo do ataque — a arma nunca altera os atributos de quem a equipa,
 * o que elimina o clássico bug de bônus aplicado duas vezes.
 */
public class Arma extends Item {

    private final int bonusDeDano;

    public Arma(String nome, Raridade raridade, int bonusDeDano) {
        super(nome, raridade);
        this.bonusDeDano = bonusDeDano;
    }

    public int getBonusDeDano() {
        return bonusDeDano;
    }

    @Override
    public String descricao() {
        return "Arma (+" + bonusDeDano + " de dano ao equipar)";
    }
}
