package rpg.modelo.personagem;

import rpg.excecao.JogoException;
import rpg.util.Sorte;

/**
 * Herói de combate corpo a corpo. Recurso próprio: vigor, gasto no Golpe
 * Furioso — sem vigor, a habilidade degrada para um ataque comum com aviso
 * (regra do jogo, não exceção).
 */
public class Guerreiro extends Heroi {

    private int vigor;
    private int vigorMax;

    public Guerreiro(String nome) {
        super(nome, 50, 8);
        this.vigorMax = 3;
        this.vigor = vigorMax;
    }

    @Override
    public String atacar(Personagem alvo) {
        int dano = danoBase() + Sorte.rolar(4);
        alvo.receberDano(dano);
        return getNome() + " desfere um golpe de espada em " + alvo.getNome() + " — " + dano + " de dano!";
    }

    @Override
    public String usarHabilidadeEspecial(Personagem alvo) throws JogoException {
        if (vigor > 0) {
            vigor--;
            int dano = 2 * danoBase() + Sorte.rolar(4);
            alvo.receberDano(dano);
            return getNome() + " concentra sua fúria e desfere o Golpe Furioso em "
                    + alvo.getNome() + " — " + dano + " de dano!";
        }
        return atacar(alvo) + " (sem vigor, o golpe sai comum)";
    }

    @Override
    protected void aoSubirDeNivel() {
        definirAtributos(getPontosDeVida(), getPontosDeVidaMax() + 10, getForca() + 2);
        vigorMax++;
    }

    @Override
    public TipoDeHeroi getTipo() {
        return TipoDeHeroi.GUERREIRO;
    }

    @Override
    public String nomeDaHabilidade() {
        return "Golpe Furioso";
    }

    @Override
    public String nomeDoRecurso() {
        return "Vigor";
    }

    @Override
    public int getRecurso() {
        return vigor;
    }

    @Override
    public int getRecursoMax() {
        return vigorMax;
    }

    @Override
    public void restaurarRecurso() {
        vigor = vigorMax;
    }

    @Override
    protected void definirRecurso(int valor) {
        vigor = Math.max(0, Math.min(valor, vigorMax));
    }
}
