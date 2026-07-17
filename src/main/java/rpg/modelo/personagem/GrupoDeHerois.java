package rpg.modelo.personagem;

import java.util.ArrayList;
import java.util.List;

import rpg.modelo.item.Inventario;

/**
 * Grupo de aventureiros do jogador: de 1 a 3 heróis, um inventário
 * compartilhado e o placar de batalhas vencidas.
 *
 * <p>Relação de <strong>composição</strong>: o {@link Inventario} nasce aqui,
 * no próprio construtor, e não existe fora do grupo — contraste com a
 * <strong>agregação</strong> entre o grupo e os heróis, que são recebidos já
 * prontos de fora.</p>
 */
public class GrupoDeHerois {

    private final String nome;
    private final List<Heroi> herois;
    private final Inventario inventario = new Inventario();
    private int batalhasVencidas = 0;

    public GrupoDeHerois(String nome, List<Heroi> herois) {
        if (herois.isEmpty() || herois.size() > 3) {
            throw new IllegalArgumentException("O grupo deve ter entre 1 e 3 heróis.");
        }
        this.nome = nome;
        this.herois = new ArrayList<>(herois);
    }

    public String getNome() {
        return nome;
    }

    /** Lista imutável dos heróis do grupo. */
    public List<Heroi> getHerois() {
        return List.copyOf(herois);
    }

    public Inventario getInventario() {
        return inventario;
    }

    public int getBatalhasVencidas() {
        return batalhasVencidas;
    }

    /** Heróis ainda vivos, na ordem original do grupo. */
    public List<Heroi> heroisVivos() {
        List<Heroi> vivos = new ArrayList<>();
        for (Heroi heroi : herois) {
            if (heroi.estaVivo()) {
                vivos.add(heroi);
            }
        }
        return vivos;
    }

    /** {@code true} quando todos os heróis do grupo estão mortos. */
    public boolean estaDerrotado() {
        return heroisVivos().isEmpty();
    }

    /**
     * Entre os heróis vivos, devolve o mais ferido — o de menor razão
     * vida/vidaMax. A comparação evita divisão inteira: compara os produtos
     * cruzados {@code vidaA * vidaMaxB < vidaB * vidaMaxA}. Em caso de
     * empate, prevalece o primeiro da lista.
     */
    public Heroi heroiMaisFerido() {
        List<Heroi> vivos = heroisVivos();
        Heroi maisFerido = vivos.get(0);
        for (Heroi candidato : vivos) {
            int vidaA = candidato.getPontosDeVida();
            int vidaMaxA = candidato.getPontosDeVidaMax();
            int vidaB = maisFerido.getPontosDeVida();
            int vidaMaxB = maisFerido.getPontosDeVidaMax();
            if (vidaA * vidaMaxB < vidaB * vidaMaxA) {
                maisFerido = candidato;
            }
        }
        return maisFerido;
    }

    public void registrarVitoria() {
        batalhasVencidas++;
    }

    /** Distribui XP a cada herói vivo; devolve a narrativa de cada um. */
    public List<String> distribuirExperiencia(int xp) {
        List<String> narrativas = new ArrayList<>();
        for (Heroi heroi : herois) {
            if (heroi.estaVivo()) {
                narrativas.add(heroi.ganharExperiencia(xp));
            }
        }
        return narrativas;
    }

    /**
     * Prepara o grupo para a próxima descida à masmorra: restaura o recurso
     * de cada herói e reergue quem morreu na batalha anterior com um quarto
     * da vida máxima.
     */
    public void prepararParaProximaBatalha() {
        for (Heroi heroi : herois) {
            heroi.restaurarRecurso();
            if (!heroi.estaVivo()) {
                heroi.reviverCom(Math.max(1, heroi.getPontosDeVidaMax() / 4));
            }
        }
    }

    /**
     * Usado após uma derrota (todos os heróis mortos): o grupo desperta no
     * acampamento com metade da vida máxima e o recurso restaurado.
     */
    public void despertarNoAcampamento() {
        for (Heroi heroi : herois) {
            heroi.reviverCom(Math.max(1, heroi.getPontosDeVidaMax() / 2));
            heroi.restaurarRecurso();
        }
    }

    /** Uso restrito à persistência, ao recarregar o grupo salvo. */
    public void restaurarBatalhasVencidas(int batalhasVencidas) {
        this.batalhasVencidas = batalhasVencidas;
    }
}
