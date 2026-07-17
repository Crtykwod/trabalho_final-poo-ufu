package rpg.modelo.personagem;

import rpg.excecao.JogoException;
import rpg.modelo.item.Arma;

/**
 * Personagem controlado pelo jogador. Acrescenta nível, experiência, arma
 * equipada e um recurso próprio de classe (vigor, mana ou flechas
 * encantadas) à raiz {@link Personagem}.
 *
 * <p>O recurso de cada classe é declarado aqui só como contrato abstrato —
 * cada subclasse guarda seu próprio campo e inicia CHEIO no construtor.
 * {@link #aoSubirDeNivel()} é o método-gancho que cada classe usa para
 * evoluir seus máximos à própria maneira (herança + polimorfismo).</p>
 */
public abstract class Heroi extends Personagem {

    private int nivel = 1;
    private int experiencia = 0;
    private Arma armaEquipada;

    protected Heroi(String nome, int pontosDeVidaMax, int forca) {
        super(nome, pontosDeVidaMax, forca);
    }

    public int getNivel() {
        return nivel;
    }

    public int getExperiencia() {
        return experiencia;
    }

    public Arma getArmaEquipada() {
        return armaEquipada;
    }

    /** Experiência necessária para sair do nível atual para o próximo. */
    public int experienciaParaProximoNivel() {
        return 100 * nivel;
    }

    /** Dano base do próximo ataque: força somada ao bônus da arma equipada. */
    public int danoBase() {
        return getForca() + (armaEquipada == null ? 0 : armaEquipada.getBonusDeDano());
    }

    /** Equipa a arma nova e devolve a anterior (ou {@code null} se não havia). */
    public Arma equipar(Arma nova) {
        Arma anterior = armaEquipada;
        armaEquipada = nova;
        return anterior;
    }

    /**
     * Acumula experiência e sobe de nível quantas vezes o total acumulado
     * permitir. A subida cura a vida ao máximo, mas <em>não</em> restaura o
     * recurso da classe — o recurso só volta ao preparar a próxima batalha.
     *
     * @return a linha narrativa do ganho de experiência, com uma frase extra
     *         por nível conquistado
     */
    public String ganharExperiencia(int xp) {
        experiencia += xp;
        StringBuilder narrativa = new StringBuilder(getNome() + " ganha " + xp + " de experiência.");
        while (experiencia >= experienciaParaProximoNivel()) {
            experiencia -= experienciaParaProximoNivel();
            nivel++;
            aoSubirDeNivel();
            curar(getPontosDeVidaMax());
            narrativa.append(" ").append(getNome()).append(" sobe para o nível ").append(nivel).append("!");
        }
        return narrativa.toString();
    }

    /**
     * Gancho de subida de nível: cada classe reforça seus máximos e sua
     * força à própria maneira. DETERMINÍSTICO — não usa {@link rpg.util.Sorte}
     * — para que {@link #restaurarEstado} possa recompô-lo em réplay.
     */
    protected abstract void aoSubirDeNivel();

    /** Executa a habilidade especial da classe, aplicando o efeito e narrando. */
    public abstract String usarHabilidadeEspecial(Personagem alvo) throws JogoException;

    public abstract TipoDeHeroi getTipo();

    public abstract String nomeDaHabilidade();

    public abstract String nomeDoRecurso();

    public abstract int getRecurso();

    public abstract int getRecursoMax();

    /** Restaura o recurso da classe ao máximo (preparo para a próxima batalha). */
    public abstract void restaurarRecurso();

    /** Uso restrito às subclasses: fixa o recurso, limitado a {@code [0, getRecursoMax()]}. */
    protected abstract void definirRecurso(int valor);

    /** {@code true} apenas para classes cuja habilidade mira um aliado (o Mago). */
    public boolean habilidadeMiraAliado() {
        return false;
    }

    /** Se estiver morto, reergue-se com a vida dada (limitada ao máximo). */
    public void reviverCom(int vida) {
        if (!estaVivo()) {
            curar(vida);
        }
    }

    /**
     * Reconstrói o estado do herói a partir do save. Premissa que sustenta o
     * método: os ganchos {@link #aoSubirDeNivel()} são determinísticos, o que
     * permite recompor os máximos derivados de nível (vida, força, recurso)
     * sem persisti-los no arquivo — só o nível salvo é necessário.
     *
     * <p>Ordem obrigatória: (1) repete {@code aoSubirDeNivel()} exatamente
     * {@code nivel - 1} vezes para recompor os máximos; (2) fixa nível e
     * experiência; (3) sobrescreve vida, vida máxima e força com os valores
     * salvos, que prevalecem sobre os recomputados; (4) fixa o recurso,
     * limitado ao máximo já recomposto no passo 1.</p>
     */
    public void restaurarEstado(int nivel, int experiencia, int vida, int vidaMax, int forca, int recurso) {
        for (int i = 1; i < nivel; i++) {
            aoSubirDeNivel();
        }
        this.nivel = nivel;
        this.experiencia = experiencia;
        definirAtributos(vida, vidaMax, forca);
        definirRecurso(recurso);
    }
}
