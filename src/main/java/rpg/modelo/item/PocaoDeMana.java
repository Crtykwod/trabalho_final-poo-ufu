package rpg.modelo.item;

import rpg.modelo.personagem.Mago;
import rpg.modelo.personagem.Personagem;

/**
 * Consumível que restaura mana — só faz efeito em quem canaliza mana.
 *
 * <p>Usar a poção em um Guerreiro ou Arqueiro <em>não</em> é erro: é uma
 * regra do jogo, respondida com uma mensagem de "sem efeito". Exceção aqui
 * seria usar exceção como controle de fluxo — contraste deliberado com
 * {@code InventarioCheioException}, que cobre uma situação excepcional.</p>
 */
public class PocaoDeMana extends Item implements Usavel {

    private final int potencia;

    public PocaoDeMana(String nome, Raridade raridade, int potencia) {
        super(nome, raridade);
        this.potencia = potencia;
    }

    public int getPotencia() {
        return potencia;
    }

    @Override
    public String usar(Personagem alvo) {
        if (alvo instanceof Mago mago) {
            int recuperado = mago.recuperarMana(potencia);
            return mago.getNome() + " bebe " + getNome() + " e recupera "
                    + recuperado + " de mana.";
        }
        return "A poção borbulha, mas nada acontece — "
                + alvo.getNome() + " não canaliza mana.";
    }

    @Override
    public String descricao() {
        return "Poção (restaura até " + potencia + " de mana; só afeta magos)";
    }
}
