package rpg.modelo.personagem;

import rpg.excecao.JogoException;
import rpg.util.Sorte;

/**
 * Herói de combate à distância com chance de acerto crítico. Recurso
 * próprio: flechas encantadas, gastas na Flecha Certeira — sem flechas, a
 * habilidade degrada para um tiro comum com aviso (regra do jogo, não
 * exceção).
 */
public class Arqueiro extends Heroi {

    private int flechasEncantadas;
    private int flechasEncantadasMax;

    public Arqueiro(String nome) {
        super(nome, 40, 6);
        this.flechasEncantadasMax = 3;
        this.flechasEncantadas = flechasEncantadasMax;
    }

    @Override
    public String atacar(Personagem alvo) {
        int dano = danoBase() + Sorte.rolar(4);
        if (Sorte.chance(0.2)) {
            dano *= 2;
            alvo.receberDano(dano);
            return getNome() + " acerta um tiro crítico em " + alvo.getNome() + " — " + dano + " de dano!";
        }
        alvo.receberDano(dano);
        return getNome() + " dispara uma flecha em " + alvo.getNome() + " — " + dano + " de dano.";
    }

    @Override
    public String usarHabilidadeEspecial(Personagem alvo) throws JogoException {
        if (flechasEncantadas > 0) {
            flechasEncantadas--;
            int dano = 2 * danoBase() + 4;
            alvo.receberDano(dano);
            return getNome() + " dispara a Flecha Certeira em " + alvo.getNome() + " — " + dano + " de dano!";
        }
        return atacar(alvo) + " (sem flechas encantadas)";
    }

    @Override
    protected void aoSubirDeNivel() {
        definirAtributos(getPontosDeVida(), getPontosDeVidaMax() + 8, getForca() + 2);
        flechasEncantadasMax++;
    }

    @Override
    public TipoDeHeroi getTipo() {
        return TipoDeHeroi.ARQUEIRO;
    }

    @Override
    public String nomeDaHabilidade() {
        return "Flecha Certeira";
    }

    @Override
    public String nomeDoRecurso() {
        return "Flechas Encantadas";
    }

    @Override
    public int getRecurso() {
        return flechasEncantadas;
    }

    @Override
    public int getRecursoMax() {
        return flechasEncantadasMax;
    }

    @Override
    public void restaurarRecurso() {
        flechasEncantadas = flechasEncantadasMax;
    }

    @Override
    protected void definirRecurso(int valor) {
        flechasEncantadas = Math.max(0, Math.min(valor, flechasEncantadasMax));
    }
}
