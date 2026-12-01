package rpg.servico;

import rpg.excecao.InventarioCheioException;
import rpg.excecao.JogoException;
import rpg.modelo.combate.AcaoDeTurno;
import rpg.modelo.combate.Batalha;
import rpg.modelo.combate.EstadoBatalha;
import rpg.modelo.combate.TipoDeEvento;
import rpg.modelo.item.Item;
import rpg.modelo.item.Usavel;
import rpg.modelo.personagem.GrupoDeHerois;
import rpg.modelo.personagem.Heroi;
import rpg.modelo.personagem.Monstro;
import rpg.modelo.personagem.Personagem;

/**
 * Regras de uma batalha em andamento: aplica a ação escolhida pelo herói da
 * vez por meio de chamadas polimórficas ({@code atacar}, {@code
 * usarHabilidadeEspecial}, {@code usar}), avança a fila de turno e, fechada a
 * rodada, executa o turno do monstro. Na vitória, distribui experiência e
 * prepara o loot pendente.
 */
public class ServicoDeBatalha {

    /** Prepara o grupo para a descida, abre a batalha e narra sua abertura. */
    public Batalha iniciar(GrupoDeHerois grupo, Monstro monstro) {
        grupo.prepararParaProximaBatalha();
        Batalha batalha = new Batalha(grupo, monstro);
        batalha.getCronica().adicionar(monstro.getNome() + " surge das sombras!", TipoDeEvento.SISTEMA);
        batalha.getCronica().adicionar("— Rodada 1 —", TipoDeEvento.SISTEMA);
        return batalha;
    }

    /**
     * Executa a ação do herói da vez e avança o estado da batalha: se o
     * monstro morrer, fecha em vitória; senão passa a vez e, ao fechar a
     * rodada, executa o turno do monstro.
     */
    public void executarAcaoDoHeroi(Batalha batalha, AcaoDeTurno acao, Usavel itemOpcional) throws JogoException {
        if (batalha.getEstado() != EstadoBatalha.EM_ANDAMENTO) {
            return;
        }
        Heroi heroi = batalha.heroiDaVez();
        switch (acao) {
            case ATACAR ->
                batalha.getCronica().adicionar(heroi.atacar(batalha.getMonstro()), TipoDeEvento.ATAQUE);
            case HABILIDADE -> {
                Personagem alvo = heroi.habilidadeMiraAliado()
                        ? batalha.getGrupo().heroiMaisFerido()
                        : batalha.getMonstro();
                batalha.getCronica().adicionar(heroi.usarHabilidadeEspecial(alvo), TipoDeEvento.HABILIDADE);
            }
            case USAR_ITEM -> {
                batalha.getCronica().adicionar(itemOpcional.usar(heroi), TipoDeEvento.ITEM);
                batalha.getGrupo().getInventario().remover((Item) itemOpcional);
            }
            case FUGIR -> {
                batalha.definirEstado(EstadoBatalha.FUGA);
                batalha.getCronica().adicionar("O grupo foge da batalha!", TipoDeEvento.SISTEMA);
                reerguerCaidos(batalha);
                return;
            }
        }

        if (!batalha.getMonstro().estaVivo()) {
            concluirVitoria(batalha);
            return;
        }

        batalha.concluirAcaoDoHeroiDaVez();
        if (batalha.rodadaTerminou()) {
            batalha.getCronica().adicionar(
                    batalha.getMonstro().agir(batalha.getGrupo().heroisVivos()), TipoDeEvento.ATAQUE);
            if (batalha.getGrupo().estaDerrotado()) {
                batalha.definirEstado(EstadoBatalha.DERROTA);
                batalha.getCronica().adicionar("O grupo foi derrotado...", TipoDeEvento.SISTEMA);
            } else {
                batalha.novaRodada();
                batalha.getCronica().adicionar("— Rodada " + batalha.getRodada() + " —", TipoDeEvento.SISTEMA);
            }
        }
    }

    /** Fecha a batalha em vitória: XP para o grupo, loot pendente e caídos reerguidos. */
    private void concluirVitoria(Batalha batalha) {
        Monstro monstro = batalha.getMonstro();
        GrupoDeHerois grupo = batalha.getGrupo();

        batalha.definirEstado(EstadoBatalha.VITORIA);
        batalha.getCronica().adicionar(monstro.getNome() + " foi derrotado!", TipoDeEvento.RECOMPENSA);
        grupo.registrarVitoria();

        for (String narrativa : grupo.distribuirExperiencia(monstro.getRecompensaXp())) {
            batalha.getCronica().adicionar(narrativa, TipoDeEvento.RECOMPENSA);
        }

        batalha.definirLootPendente(monstro.getItensDeRecompensa());
        for (Item loot : monstro.getItensDeRecompensa()) {
            batalha.getCronica().adicionar(
                    monstro.getNome() + " deixou cair: " + loot.getNome() + ".", TipoDeEvento.RECOMPENSA);
        }

        reerguerCaidos(batalha);
    }

    /** Reergue cada herói morto com um quarto da vida máxima, narrando o resgate. */
    private void reerguerCaidos(Batalha batalha) {
        for (Heroi heroi : batalha.getGrupo().getHerois()) {
            if (!heroi.estaVivo()) {
                heroi.reviverCom(Math.max(1, heroi.getPontosDeVidaMax() / 4));
                batalha.getCronica().adicionar(
                        heroi.getNome() + " se reergue com a ajuda dos companheiros.", TipoDeEvento.SISTEMA);
            }
        }
    }

    /**
     * Guarda o próximo item de loot pendente no inventário do grupo. Sem loot
     * pendente, devolve string vazia sem alterar nada — protege contra chamada dupla.
     */
    public String coletarLoot(Batalha batalha) throws InventarioCheioException {
        Item loot = batalha.getLootPendente();
        if (loot == null) {
            return "";
        }
        batalha.getGrupo().getInventario().adicionar(loot);
        batalha.removerLootPendente();
        batalha.registrarLootColetado(loot);
        String narrativa = loot.getNome() + " guardado no inventário.";
        batalha.getCronica().adicionar(narrativa, TipoDeEvento.ITEM);
        return narrativa;
    }

    /** Descarta o próximo item de loot pendente sem guardá-lo no inventário. */
    public void abandonarLoot(Batalha batalha) {
        Item loot = batalha.getLootPendente();
        if (loot == null) {
            return;
        }
        batalha.removerLootPendente();
        batalha.getCronica().adicionar(loot.getNome() + " ficou para trás.", TipoDeEvento.SISTEMA);
    }
}
