package rpg.modelo.personagem;

/**
 * Raiz da hierarquia de personagens: tudo que luta na masmorra — heróis e
 * monstros — é um {@code Personagem}.
 *
 * <p>Os atributos são privados e só mudam pelas operações do próprio
 * personagem ({@link #receberDano(int)}, {@link #curar(int)}) — encapsulamento:
 * ninguém de fora escreve na vida de um personagem diretamente.</p>
 *
 * <p>{@link #atacar(Personagem)} é abstrato: cada classe concreta ataca de um
 * jeito e narra o golpe com suas palavras. É a chamada polimórfica central do
 * jogo — o serviço de batalha invoca {@code atacar()} sem saber se quem age é
 * um Guerreiro, um Mago ou um Dragão.</p>
 */
public abstract class Personagem {

    private final String nome;
    private int pontosDeVida;
    private int pontosDeVidaMax;
    private int forca;

    protected Personagem(String nome, int pontosDeVidaMax, int forca) {
        this.nome = nome;
        this.pontosDeVidaMax = pontosDeVidaMax;
        this.pontosDeVida = pontosDeVidaMax;
        this.forca = forca;
    }

    /**
     * Executa um ataque no alvo, aplicando o dano, e devolve a linha
     * narrativa do que aconteceu — cada subclasse conta a própria história.
     */
    public abstract String atacar(Personagem alvo);

    /** Sofre o dano informado, sem deixar a vida ficar negativa. */
    public void receberDano(int dano) {
        pontosDeVida = Math.max(0, pontosDeVida - dano);
    }

    /** Recupera vida limitada ao máximo; devolve quanto foi efetivamente curado. */
    public int curar(int quantidade) {
        int curado = Math.min(quantidade, pontosDeVidaMax - pontosDeVida);
        pontosDeVida += curado;
        return curado;
    }

    public boolean estaVivo() {
        return pontosDeVida > 0;
    }

    public String getNome() {
        return nome;
    }

    public int getPontosDeVida() {
        return pontosDeVida;
    }

    public int getPontosDeVidaMax() {
        return pontosDeVidaMax;
    }

    public int getForca() {
        return forca;
    }

    /** Uso restrito às subclasses (subida de nível e restauração de save). */
    protected void definirAtributos(int pontosDeVida, int pontosDeVidaMax, int forca) {
        this.pontosDeVidaMax = pontosDeVidaMax;
        this.pontosDeVida = Math.min(pontosDeVida, pontosDeVidaMax);
        this.forca = forca;
    }

    @Override
    public String toString() {
        return nome + " (" + pontosDeVida + "/" + pontosDeVidaMax + " PV)";
    }
}
