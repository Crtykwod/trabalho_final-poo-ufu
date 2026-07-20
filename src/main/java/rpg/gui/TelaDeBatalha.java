package rpg.gui;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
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

        // Gaps e borda ligeiramente mais enxutos que os demais telas: com as
        // fontes maiores (Tema), os cinco status de personagem no topo já
        // ocupam mais altura — sem este ajuste, a Crônica (o elemento
        // assinatura do jogo) fica espremida contra o rodapé de botões.
        setLayout(new BorderLayout(16, 10));
        setBackground(Tema.BREU);
        setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));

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

    /**
     * Os três heróis lado a lado (horizontal, não mais empilhados) ocupando
     * ~2/3 da largura à esquerda; o monstro nos outros ~1/3, à direita. Um
     * empilhamento vertical dos três triplicava a altura do topo e espremia
     * a Crônica contra o rodapé — ela é o elemento assinatura da tela e
     * precisa da maior fatia de altura disponível.
     */
    private JPanel construirTopo() {
        JPanel topo = new JPanel(new BorderLayout(0, 8));
        topo.setOpaque(false);

        JPanel linhaDeHerois = new JPanel(new GridLayout(1, paineisDeHerois.size(), 10, 0));
        linhaDeHerois.setOpaque(false);
        for (PainelStatusPersonagem painel : paineisDeHerois) {
            linhaDeHerois.add(painel);
        }

        // GridBagLayout em vez de GridLayout: a proporção é 2:1 (heróis :
        // monstro), não a divisão 50/50 que um GridLayout de 2 colunas daria.
        JPanel linha = new JPanel(new GridBagLayout());
        linha.setOpaque(false);

        GridBagConstraints restricaoHerois = new GridBagConstraints();
        restricaoHerois.gridx = 0;
        restricaoHerois.gridy = 0;
        restricaoHerois.weightx = 2;
        restricaoHerois.weighty = 1;
        restricaoHerois.fill = GridBagConstraints.BOTH;
        linha.add(linhaDeHerois, restricaoHerois);

        GridBagConstraints restricaoMonstro = new GridBagConstraints();
        restricaoMonstro.gridx = 1;
        restricaoMonstro.gridy = 0;
        restricaoMonstro.weightx = 1;
        restricaoMonstro.weighty = 1;
        restricaoMonstro.fill = GridBagConstraints.BOTH;
        restricaoMonstro.insets = new Insets(0, 16, 0, 0);
        linha.add(painelDoMonstro, restricaoMonstro);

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
                        "O grupo foi derrotado, mas um andarilho os resgata e os leva de volta ao acampamento.");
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
            Dialogos.erro(this, e.getMessage());
        }
        finalizarVitoria();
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
        if (controlador.venceuOJogo()) {
            Dialogos.mensagem(this, "Vitória final!",
                    "O Dragão Ancestral foi derrotado! A masmorra está em paz — a crônica do grupo "
                            + "termina aqui, vitoriosa.");
            navegador.mostrarTela(Tela.INICIAL);
        } else {
            Dialogos.mensagem(this, "Vitória", "Vitória! O grupo se prepara para a próxima descida.");
            navegador.mostrarTela(Tela.INVENTARIO);
        }
    }
}
