package rpg.modelo.personagem;

import rpg.excecao.JogoException;
import rpg.excecao.ManaInsuficienteException;
import rpg.util.Sorte;

/**
 * Herói de combate à distância que canaliza mana. Recurso próprio: mana,
 * gasta na Bola de Fogo e na Cura Arcana. Diferente do Guerreiro e do
 * Arqueiro, a Cura Arcana sem mana é uma situação excepcional de verdade —
 * lança {@link ManaInsuficienteException} preservando o turno.
 */
public class Mago extends Heroi {

    private int mana;
    private int manaMax;

    public Mago(String nome) {
        super(nome, 34, 4);
        this.manaMax = 20;
        this.mana = manaMax;
    }

    /** Recupera mana limitada ao máximo; devolve quanto foi efetivamente recuperado. */
    public int recuperarMana(int quantidade) {
        int recuperado = Math.min(quantidade, manaMax - mana);
        mana += recuperado;
        return recuperado;
    }

    @Override
    public String atacar(Personagem alvo) {
        if (mana >= 3) {
            mana -= 3;
            int dano = danoBase() + 6 + Sorte.rolar(6);
            alvo.receberDano(dano);
            return getNome() + " conjura uma Bola de Fogo em " + alvo.getNome() + " — " + dano + " de dano!";
        }
        int dano = Math.max(1, danoBase() / 2) + Sorte.rolar(2);
        alvo.receberDano(dano);
        return getNome() + " golpeia " + alvo.getNome() + " com o cajado — " + dano + " de dano.";
    }

    @Override
    public String usarHabilidadeEspecial(Personagem alvo) throws JogoException {
        if (mana < 6) {
            throw new ManaInsuficienteException(mana, 6);
        }
        mana -= 6;
        int curado = alvo.curar(15 + Sorte.rolar(6));
        return getNome() + " canaliza Cura Arcana em " + alvo.getNome() + " — recupera " + curado + " pontos de vida.";
    }

    @Override
    public boolean habilidadeMiraAliado() {
        return true;
    }

    @Override
    protected void aoSubirDeNivel() {
        definirAtributos(getPontosDeVida(), getPontosDeVidaMax() + 6, getForca() + 1);
        manaMax += 5;
    }

    @Override
    public TipoDeHeroi getTipo() {
        return TipoDeHeroi.MAGO;
    }

    @Override
    public String nomeDaHabilidade() {
        return "Cura Arcana";
    }

    @Override
    public String nomeDoRecurso() {
        return "Mana";
    }

    @Override
    public int getRecurso() {
        return mana;
    }

    @Override
    public int getRecursoMax() {
        return manaMax;
    }

    @Override
    public void restaurarRecurso() {
        mana = manaMax;
    }

    @Override
    protected void definirRecurso(int valor) {
        mana = Math.max(0, Math.min(valor, manaMax));
    }
}
