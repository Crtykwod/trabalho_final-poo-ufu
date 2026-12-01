package rpg.modelo.combate;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import rpg.modelo.item.Item;
import rpg.modelo.personagem.GrupoDeHerois;
import rpg.modelo.personagem.Heroi;
import rpg.modelo.personagem.Monstro;

/**
 * Estado de uma batalha em andamento: o grupo e o monstro envolvidos, a
 * rodada corrente, a fila de heróis aguardando ação e o estado do combate.
 * Guarda apenas estado — nenhuma regra de combate mora aqui; as regras são
 * responsabilidade do serviço de batalha.
 *
 * <p>Relação de <strong>agregação</strong> com {@link GrupoDeHerois} e
 * {@link Monstro}: ambos já existem antes da batalha começar e sobrevivem a
 * ela. Já a {@link Cronica} é <strong>composta</strong> aqui — nasce no
 * próprio construtor e não existe fora da batalha.</p>
 */
public class Batalha {

    private final GrupoDeHerois grupo;
    private final Monstro monstro;
    private final Cronica cronica = new Cronica();
    private final List<Heroi> aguardandoAcao = new ArrayList<>();

    private int rodada = 1;
    private EstadoBatalha estado = EstadoBatalha.EM_ANDAMENTO;
    private final Deque<Item> lootPendente = new ArrayDeque<>();
    private final List<Item> lootColetado = new ArrayList<>();

    public Batalha(GrupoDeHerois grupo, Monstro monstro) {
        this.grupo = grupo;
        this.monstro = monstro;
        aguardandoAcao.addAll(grupo.heroisVivos());
    }

    public GrupoDeHerois getGrupo() {
        return grupo;
    }

    public Monstro getMonstro() {
        return monstro;
    }

    public Cronica getCronica() {
        return cronica;
    }

    public int getRodada() {
        return rodada;
    }

    public EstadoBatalha getEstado() {
        return estado;
    }

    public void definirEstado(EstadoBatalha estado) {
        this.estado = estado;
    }

    /**
     * Descarta os heróis mortos da frente da fila de espera e devolve o
     * primeiro herói vivo que ainda aguarda ação nesta rodada, ou
     * {@code null} se a fila esvaziou.
     */
    public Heroi heroiDaVez() {
        while (!aguardandoAcao.isEmpty() && !aguardandoAcao.get(0).estaVivo()) {
            aguardandoAcao.remove(0);
        }
        return aguardandoAcao.isEmpty() ? null : aguardandoAcao.get(0);
    }

    /** Remove o herói da vez da fila — sua ação nesta rodada foi concluída. */
    public void concluirAcaoDoHeroiDaVez() {
        if (!aguardandoAcao.isEmpty()) {
            aguardandoAcao.remove(0);
        }
    }

    /** {@code true} quando não sobra herói vivo aguardando ação na rodada. */
    public boolean rodadaTerminou() {
        return heroiDaVez() == null;
    }

    /** Avança para a próxima rodada, refazendo a fila com os heróis vivos. */
    public void novaRodada() {
        rodada++;
        aguardandoAcao.clear();
        aguardandoAcao.addAll(grupo.heroisVivos());
    }

    /** Próximo item de loot a coletar, ou {@code null} quando não sobrou nenhum. */
    public Item getLootPendente() {
        return lootPendente.peek();
    }

    public void definirLootPendente(List<Item> itens) {
        lootPendente.addAll(itens);
    }

    /** Tira o próximo item da fila — foi coletado ou abandonado. */
    public void removerLootPendente() {
        lootPendente.poll();
    }

    /** Itens que de fato entraram no inventário nesta batalha (loot abandonado fica de fora). */
    public List<Item> getLootColetado() {
        return List.copyOf(lootColetado);
    }

    public void registrarLootColetado(Item item) {
        lootColetado.add(item);
    }
}
