package rpg.gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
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
 * Tela principal do jogo: os três heróis contra o monstro da rodada, a
 * Crônica narrando cada ação e os quatro botões de turno. Cada chamada ao
 * controlador que declara {@code throws} é envolvida em try/catch com
 * diálogo — nenhuma regra de combate mora aqui.
 */
public class TelaDeBatalha extends JPanel {

    private final ControladorDeJogo controlador;
    private final Navegador navegador;

    private final List<PainelStatusPersonagem> paineisDeHerois = List.of(
            new PainelStatusPersonagem(), new PainelStatusPersonagem(), new PainelStatusPersonagem());
    private final PainelStatusPersonagem painelDoMonstro = new PainelStatusPersonagem();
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

        setLayout(new BorderLayout(16, 16));
        setBackground(Tema.BREU);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(construirTopo(), BorderLayout.NORTH);
        add(painelCronica, BorderLayout.CENTER);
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
        painelDoMonstro.atualizar(batalha.getMonstro());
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

    private JPanel construirTopo() {
        JPanel topo = new JPanel(new BorderLayout(0, 12));
        topo.setOpaque(false);

        JPanel colunaHerois = new JPanel(new GridLayout(paineisDeHerois.size(), 1, 0, 8));
        colunaHerois.setOpaque(false);
        for (PainelStatusPersonagem painel : paineisDeHerois) {
            colunaHerois.add(painel);
        }

        JPanel linha = new JPanel(new GridLayout(1, 2, 16, 0));
        linha.setOpaque(false);
        linha.add(colunaHerois);
        linha.add(painelDoMonstro);

        rotuloVezDe.setFont(Tema.SUBTITULO);
        rotuloVezDe.setForeground(Tema.TOCHA);
        rotuloVezDe.setHorizontalAlignment(SwingConstants.CENTER);

        topo.add(linha, BorderLayout.NORTH);
        topo.add(rotuloVezDe, BorderLayout.SOUTH);
        return topo;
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
            JOptionPane.showMessageDialog(this, "Não há itens utilizáveis.", "Usar item",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JComboBox<Usavel> combo = new JComboBox<>(usaveis.toArray(new Usavel[0]));
        int opcao = JOptionPane.showConfirmDialog(this, combo, "Qual item usar?",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcao != JOptionPane.OK_OPTION) {
            return;
        }
        executar(AcaoDeTurno.USAR_ITEM, (Usavel) combo.getSelectedItem());
    }

    private void aoClicarFugir() {
        int confirmacao = JOptionPane.showConfirmDialog(this, "Fugir da batalha agora?",
                "Confirmar fuga", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirmacao == JOptionPane.YES_OPTION) {
            executar(AcaoDeTurno.FUGIR, null);
        }
    }

    /** Handler comum das quatro ações: executa, trata as exceções de regra e o fim de batalha. */
    private void executar(AcaoDeTurno acao, Usavel item) {
        try {
            controlador.executarAcao(acao, item);
        } catch (ManaInsuficienteException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Mana insuficiente", JOptionPane.WARNING_MESSAGE);
            return;
        } catch (JogoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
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
                JOptionPane.showMessageDialog(this,
                        "O grupo foi derrotado, mas um andarilho os resgata e os leva de volta ao acampamento.",
                        "Derrota", JOptionPane.INFORMATION_MESSAGE);
                navegador.mostrarTela(Tela.INVENTARIO);
            }
            case FUGA -> navegador.mostrarTela(Tela.INVENTARIO);
            case EM_ANDAMENTO -> {
            }
        }
    }

    /**
     * Coleta o loot pendente. Inventário cheio oferece descartar um item e
     * tenta coletar de novo, uma única vez; cancelar qualquer diálogo
     * abandona o loot. Ao final, sempre exibe o diálogo de vitória e navega.
     */
    private void tratarVitoria() {
        try {
            controlador.coletarLoot();
        } catch (InventarioCheioException e) {
            tratarInventarioCheio(e);
        } catch (JogoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro ao salvar", JOptionPane.ERROR_MESSAGE);
        }
        finalizarVitoria();
    }

    private void tratarInventarioCheio(InventarioCheioException excecaoOriginal) {
        int resposta = JOptionPane.showConfirmDialog(this,
                excecaoOriginal.getMessage() + "\nDescartar um item para abrir espaço?",
                "Inventário cheio", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (resposta != JOptionPane.YES_OPTION) {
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
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Item escolherItemParaDescarte() {
        List<Item> itens = controlador.getGrupoAtivo().getInventario().listar();
        JComboBox<Item> combo = new JComboBox<>(itens.toArray(new Item[0]));
        int opcao = JOptionPane.showConfirmDialog(this, combo, "Escolha o item a descartar",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return opcao == JOptionPane.OK_OPTION ? (Item) combo.getSelectedItem() : null;
    }

    private void finalizarVitoria() {
        if (controlador.venceuOJogo()) {
            JOptionPane.showMessageDialog(this,
                    "O Dragão Ancestral foi derrotado! A masmorra está em paz — a crônica do grupo "
                            + "termina aqui, vitoriosa.",
                    "Vitória final!", JOptionPane.INFORMATION_MESSAGE);
            navegador.mostrarTela(Tela.INICIAL);
        } else {
            JOptionPane.showMessageDialog(this, "Vitória! O grupo se prepara para a próxima descida.",
                    "Vitória", JOptionPane.INFORMATION_MESSAGE);
            navegador.mostrarTela(Tela.INVENTARIO);
        }
    }
}
