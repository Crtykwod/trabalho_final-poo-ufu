package rpg.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import rpg.controlador.ControladorDeJogo;
import rpg.excecao.InventarioCheioException;
import rpg.excecao.JogoException;
import rpg.excecao.ManaInsuficienteException;
import rpg.modelo.combate.AcaoDeTurno;
import rpg.modelo.combate.Batalha;
import rpg.modelo.combate.EstadoBatalha;
import rpg.modelo.item.Item;
import rpg.modelo.item.Usavel;
import rpg.modelo.personagem.Heroi;

/**
 * Tela principal do jogo: dois flancos "space-around" ladeando a Crônica —
 * a coluna de heróis à esquerda, o {@link PainelDeInimigos} (slot de
 * interação) à direita — com a faixa "vez de" no topo e os botões de turno
 * no rodapé. A Crônica é o elemento assinatura da tela e domina o centro,
 * de longe a maior área. Cada chamada ao controlador que declara
 * {@code throws} é envolvida em try/catch com diálogo — nenhuma regra de
 * combate mora aqui.
 */
public class TelaDeBatalha extends JPanel {

    private final ControladorDeJogo controlador;
    private final Navegador navegador;

    private final List<PainelStatusPersonagem> paineisDeHerois = List.of(
            new PainelStatusPersonagem(), new PainelStatusPersonagem(), new PainelStatusPersonagem());
    private final PainelDeInimigos painelDeInimigos = new PainelDeInimigos();
    private final PainelCronica painelCronica = new PainelCronica();
    private final JLabel rotuloVezDe = new JLabel();
    private final JButton botaoAtacar = new JButton("Atacar");
    private final JButton botaoHabilidade = new JButton("Habilidade");
    private final JButton botaoUsarItem = new JButton("Usar item");
    private final JButton botaoFugir = new JButton("Fugir");

    /** Batalha exibida na última chamada de {@link #atualizar()} — detecta troca de batalha. */
    private Batalha ultimaBatalhaExibida;

    public TelaDeBatalha(ControladorDeJogo controlador, Navegador navegador) {
        this.controlador = controlador;
        this.navegador = navegador;

        setLayout(new BorderLayout(16, 10));
        setBackground(Tema.BREU);
        setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));

        rotuloVezDe.setFont(Tema.SUBTITULO);
        rotuloVezDe.setForeground(Tema.TOCHA);
        rotuloVezDe.setHorizontalAlignment(SwingConstants.CENTER);

        add(rotuloVezDe, BorderLayout.NORTH);
        add(construirColunaDeHerois(), BorderLayout.WEST);
        add(painelCronica, BorderLayout.CENTER);
        add(painelDeInimigos, BorderLayout.EAST);
        add(construirRodape(), BorderLayout.SOUTH);
    }

    /**
     * Recarrega status, crônica e a faixa "vez de" a partir da batalha
     * corrente. Se a batalha corrente for uma instância nova (troca de
     * batalha), limpa a Crônica antes de exibir — sem isso, o índice
     * incremental do painel aponta além do fim da crônica nova e a batalha
     * seguinte aparece vazia.
     */
    public void atualizar() {
        Batalha batalha = controlador.getBatalhaCorrente();
        if (batalha == null) {
            return;
        }
        if (batalha != ultimaBatalhaExibida) {
            painelCronica.limpar();
            ultimaBatalhaExibida = batalha;
        }

        List<Heroi> herois = batalha.getGrupo().getHerois();
        for (int i = 0; i < paineisDeHerois.size(); i++) {
            PainelStatusPersonagem painel = paineisDeHerois.get(i);
            if (i < herois.size()) {
                painel.setVisible(true);
                painel.atualizar(herois.get(i));
            } else {
                painel.setVisible(false);
            }
        }
        painelDeInimigos.exibir(List.of(batalha.getMonstro()));
        painelCronica.exibir(batalha.getCronica());

        Heroi heroiDaVez = batalha.getEstado() == EstadoBatalha.EM_ANDAMENTO ? batalha.heroiDaVez() : null;
        boolean emAndamento = heroiDaVez != null;
        if (emAndamento) {
            rotuloVezDe.setText("VEZ DE: " + heroiDaVez.getNome().toUpperCase()
                    + " (" + heroiDaVez.getTipo().getRotulo() + ")");
            botaoHabilidade.setText(heroiDaVez.nomeDaHabilidade());
        } else {
            rotuloVezDe.setText("—");
        }
        botaoAtacar.setEnabled(emAndamento);
        botaoHabilidade.setEnabled(emAndamento);
        botaoUsarItem.setEnabled(emAndamento);
        botaoFugir.setEnabled(emAndamento);
    }

    /**
     * Os três heróis empilhados verticalmente numa coluna de largura fixa
     * (simétrica à largura de {@link PainelDeInimigos}, no flanco oposto),
     * com espaço igual acima, entre e abaixo de cada painel — o equivalente
     * do {@code space-around} do CSS: cada herói "respira" o mesmo tanto de
     * espaço, e a Crônica no centro fica com a maior fatia de altura e
     * largura disponível, como convém ao elemento assinatura da tela.
     */
    private JPanel construirColunaDeHerois() {
        JPanel coluna = new JPanel();
        coluna.setLayout(new BoxLayout(coluna, BoxLayout.Y_AXIS));
        coluna.setOpaque(false);
        coluna.setPreferredSize(new Dimension(PainelDeInimigos.LARGURA_PREFERIDA, 0));

        coluna.add(Box.createVerticalGlue());
        for (PainelStatusPersonagem painel : paineisDeHerois) {
            coluna.add(painel);
            coluna.add(Box.createVerticalGlue());
        }
        return coluna;
    }

    private JPanel construirRodape() {
        JPanel rodape = new JPanel(new GridLayout(1, 4, 12, 0));
        rodape.setOpaque(false);
        for (JButton botao : List.of(botaoAtacar, botaoHabilidade, botaoUsarItem, botaoFugir)) {
            Tema.estilizarBotao(botao);
            rodape.add(botao);
        }
        botaoAtacar.addActionListener(evento -> executar(AcaoDeTurno.ATACAR, null));
        botaoHabilidade.addActionListener(evento -> executar(AcaoDeTurno.HABILIDADE, null));
        botaoUsarItem.addActionListener(evento -> aoClicarUsarItem());
        botaoFugir.addActionListener(evento -> aoClicarFugir());
        return rodape;
    }

    private void aoClicarUsarItem() {
        List<Usavel> usaveis = new ArrayList<>();
        for (Item item : controlador.getGrupoAtivo().getInventario().listar()) {
            if (item instanceof Usavel usavel) {
                usaveis.add(usavel);
            }
        }
        if (usaveis.isEmpty()) {
            Dialogos.mensagem(this, "Usar item", "Não há itens utilizáveis.");
            return;
        }
        Usavel escolhido = Dialogos.escolher(this, "Usar item", "Qual item usar?", usaveis);
        if (escolhido == null) {
            return;
        }
        executar(AcaoDeTurno.USAR_ITEM, escolhido);
    }

    private void aoClicarFugir() {
        if (Dialogos.confirmar(this, "Confirmar fuga", "Fugir da batalha agora?")) {
            executar(AcaoDeTurno.FUGIR, null);
        }
    }

    /** Handler comum das quatro ações: executa, trata as exceções de regra e o fim de batalha. */
    private void executar(AcaoDeTurno acao, Usavel item) {
        try {
            controlador.executarAcao(acao, item);
        } catch (ManaInsuficienteException e) {
            Dialogos.mensagem(this, "Mana insuficiente", e.getMessage());
            return;
        } catch (JogoException e) {
            Dialogos.erro(this, e.getMessage());
            return;
        }
        atualizar();
        tratarFimDeBatalha();
    }

    private void tratarFimDeBatalha() {
        Batalha batalha = controlador.getBatalhaCorrente();
        switch (batalha.getEstado()) {
            case VITORIA -> tratarVitoria();
            case DERROTA -> {
                Dialogos.mensagem(this, "Derrota",
                        "O grupo resistiu " + rodadas(batalha.getRodada()) + " contra "
                                + batalha.getMonstro().getNome() + ", mas foi derrotado.\n\n"
                                + "Um andarilho os resgata e os leva de volta ao acampamento.");
                navegador.mostrarTela(Tela.INVENTARIO);
            }
            case FUGA -> navegador.mostrarTela(Tela.INVENTARIO);
            case EM_ANDAMENTO -> {
            }
        }
    }

    /**
     * Coleta o loot pendente, um item por vez. Inventário cheio oferece
     * descartar um item e tenta coletar de novo, uma única vez; cancelar
     * qualquer diálogo abandona aquele item. Ao final, sempre exibe o diálogo
     * de vitória e navega.
     */
    private void tratarVitoria() {
        while (controlador.getBatalhaCorrente().getLootPendente() != null) {
            coletarProximoLoot();
        }
        atualizar(); // a Crônica na tela mostra os itens guardados antes do resumo
        finalizarVitoria();
    }

    private void coletarProximoLoot() {
        try {
            controlador.coletarLoot();
        } catch (InventarioCheioException e) {
            tratarInventarioCheio(e);
        } catch (JogoException e) {
            Dialogos.erro(this, e.getMessage());
        }
    }

    private void tratarInventarioCheio(InventarioCheioException excecaoOriginal) {
        boolean confirmado = Dialogos.confirmar(this, "Inventário cheio",
                excecaoOriginal.getMessage() + "\nDescartar um item para abrir espaço?");
        if (!confirmado) {
            controlador.abandonarLoot();
            return;
        }
        Item itemParaDescartar = escolherItemParaDescarte();
        if (itemParaDescartar == null) {
            controlador.abandonarLoot();
            return;
        }
        try {
            controlador.descartarItem(itemParaDescartar);
            controlador.coletarLoot();
        } catch (JogoException e) {
            Dialogos.erro(this, e.getMessage());
        }
    }

    private Item escolherItemParaDescarte() {
        List<Item> itens = controlador.getGrupoAtivo().getInventario().listar();
        return Dialogos.escolher(this, "Escolha o item a descartar", "Qual item descartar?", itens);
    }

    private void finalizarVitoria() {
        String resumo = resumoDaVitoria(controlador.getBatalhaCorrente());
        if (controlador.venceuOJogo()) {
            Dialogos.mensagem(this, "Vitória final!", resumo + "\n\n"
                    + "A masmorra está em paz — a crônica do grupo termina aqui, vitoriosa.");
            navegador.mostrarTela(Tela.INICIAL);
        } else {
            Dialogos.mensagem(this, "Vitória", resumo + "\n\nO grupo se prepara para a próxima descida.");
            navegador.mostrarTela(Tela.INVENTARIO);
        }
    }

    /**
     * Resumo da vitória com os mesmos números da Crônica: rodadas do contador
     * que narra "— Rodada N —", XP da recompensa do monstro e os itens que
     * de fato entraram no inventário.
     */
    private static String resumoDaVitoria(Batalha batalha) {
        List<String> nomes = new ArrayList<>();
        for (Item item : batalha.getLootColetado()) {
            nomes.add(item.getNome());
        }
        return batalha.getMonstro().getNome() + " foi derrotado em " + rodadas(batalha.getRodada()) + ".\n"
                + "XP ganho: " + batalha.getMonstro().getRecompensaXp() + " por herói de pé.\n"
                + "Itens obtidos: " + (nomes.isEmpty() ? "nenhum" : String.join(", ", nomes)) + ".";
    }

    private static String rodadas(int quantidade) {
        return quantidade + (quantidade == 1 ? " rodada" : " rodadas");
    }
}
