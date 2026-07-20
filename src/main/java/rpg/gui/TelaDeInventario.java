package rpg.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;

import rpg.controlador.ControladorDeJogo;
import rpg.excecao.JogoException;
import rpg.modelo.item.Arma;
import rpg.modelo.item.Inventario;
import rpg.modelo.item.Item;
import rpg.modelo.item.Usavel;
import rpg.modelo.personagem.GrupoDeHerois;
import rpg.modelo.personagem.Heroi;

/**
 * Hub entre batalhas: mostra o status dos três heróis, a listagem do
 * inventário compartilhado do grupo com Equipar/Usar/Descartar, e o botão
 * que abre a próxima descida à masmorra.
 */
public class TelaDeInventario extends JPanel {

    private final ControladorDeJogo controlador;
    private final Navegador navegador;

    private final List<PainelStatusPersonagem> paineisDeHerois = List.of(
            new PainelStatusPersonagem(), new PainelStatusPersonagem(), new PainelStatusPersonagem());

    private final DefaultListModel<Item> modeloDaLista = new DefaultListModel<>();
    private final JList<Item> lista = new JList<>(modeloDaLista);
    private final JLabel rotuloNomeDoItem = new JLabel();
    private final JLabel rotuloRaridade = new JLabel();
    private final JTextArea areaDeDescricao = new JTextArea();
    private final JButton botaoEquipar = new JButton("Equipar");
    private final JButton botaoUsar = new JButton("Usar");
    private final JButton botaoDescartar = new JButton("Descartar");
    private final JLabel rotuloEspacos = new JLabel();

    public TelaDeInventario(ControladorDeJogo controlador, Navegador navegador) {
        this.controlador = controlador;
        this.navegador = navegador;

        setLayout(new BorderLayout(16, 16));
        setBackground(Tema.BREU);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(construirTopo(), BorderLayout.NORTH);
        add(construirCentro(), BorderLayout.CENTER);
        add(construirRodape(), BorderLayout.SOUTH);
    }

    /** Recarrega heróis, itens e contagem de espaços a partir do grupo ativo. */
    public void atualizar() {
        GrupoDeHerois grupo = controlador.getGrupoAtivo();
        if (grupo == null) {
            return;
        }

        List<Heroi> herois = grupo.getHerois();
        for (int i = 0; i < paineisDeHerois.size(); i++) {
            PainelStatusPersonagem painel = paineisDeHerois.get(i);
            if (i < herois.size()) {
                painel.setVisible(true);
                painel.atualizar(herois.get(i));
            } else {
                painel.setVisible(false);
            }
        }

        Inventario inventario = grupo.getInventario();
        modeloDaLista.clear();
        for (Item item : inventario.listar()) {
            modeloDaLista.addElement(item);
        }
        rotuloEspacos.setText(inventario.quantidadeDeItens() + "/" + Inventario.CAPACIDADE + " espaços");

        lista.clearSelection();
        atualizarDetalhe();
    }

    private JPanel construirTopo() {
        JPanel topo = new JPanel(new BorderLayout(0, 12));
        topo.setOpaque(false);

        JLabel titulo = new JLabel("INVENTÁRIO DO GRUPO");
        titulo.setFont(Tema.TITULO);
        titulo.setForeground(Tema.TOCHA);

        JPanel linhaDeHerois = new JPanel(new GridLayout(1, paineisDeHerois.size(), 16, 0));
        linhaDeHerois.setOpaque(false);
        for (PainelStatusPersonagem painel : paineisDeHerois) {
            linhaDeHerois.add(painel);
        }

        topo.add(titulo, BorderLayout.NORTH);
        topo.add(linhaDeHerois, BorderLayout.CENTER);
        return topo;
    }

    private JPanel construirCentro() {
        JPanel centro = new JPanel(new GridLayout(1, 2, 16, 0));
        centro.setOpaque(false);
        centro.add(construirListaDeItens());
        centro.add(construirDetalheDoItem());
        return centro;
    }

    private JPanel construirListaDeItens() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);

        lista.setCellRenderer(new RenderizadorDeItem());
        lista.setBackground(Tema.PEDRA);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setFixedCellHeight(28);
        lista.addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                atualizarDetalhe();
            }
        });

        JScrollPane rolagem = new JScrollPane(lista);
        rolagem.setBorder(BorderFactory.createLineBorder(Tema.TOCHA, 1));
        // Com as fontes maiores, descrições longas nunca devem forçar rolagem
        // horizontal — o renderer trunca com reticências; a descrição
        // completa segue sempre visível no painel de detalhe à direita.
        rolagem.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        painel.add(rolagem, BorderLayout.CENTER);
        return painel;
    }

    private JPanel construirDetalheDoItem() {
        JPanel painel = new JPanel(new BorderLayout(0, 12));
        painel.setOpaque(true);
        painel.setBackground(Tema.PEDRA);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.TOCHA, 1),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        rotuloNomeDoItem.setFont(Tema.SUBTITULO);
        rotuloRaridade.setFont(Tema.CORPO);
        rotuloRaridade.setForeground(Tema.PERGAMINHO);

        JPanel cabecalho = new JPanel();
        cabecalho.setOpaque(false);
        cabecalho.setLayout(new BoxLayout(cabecalho, BoxLayout.Y_AXIS));
        cabecalho.add(rotuloNomeDoItem);
        cabecalho.add(rotuloRaridade);

        areaDeDescricao.setEditable(false);
        areaDeDescricao.setLineWrap(true);
        areaDeDescricao.setWrapStyleWord(true);
        areaDeDescricao.setOpaque(false);
        areaDeDescricao.setFont(Tema.CORPO);
        areaDeDescricao.setForeground(Tema.PERGAMINHO);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botoes.setOpaque(false);
        for (JButton botao : List.of(botaoEquipar, botaoUsar, botaoDescartar)) {
            Tema.estilizarBotao(botao);
            botoes.add(botao);
        }
        botaoEquipar.addActionListener(evento -> aoClicarEquipar());
        botaoUsar.addActionListener(evento -> aoClicarUsar());
        botaoDescartar.addActionListener(evento -> aoClicarDescartar());
        limparDetalhe();

        painel.add(cabecalho, BorderLayout.NORTH);
        painel.add(areaDeDescricao, BorderLayout.CENTER);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel construirRodape() {
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);

        rotuloEspacos.setFont(Tema.NUMEROS);
        rotuloEspacos.setForeground(Tema.PERGAMINHO);

        JButton botaoVoltar = new JButton("Voltar ao menu");
        JButton botaoDescer = new JButton("Descer à masmorra");
        Tema.estilizarBotao(botaoVoltar);
        Tema.estilizarBotao(botaoDescer);
        botaoVoltar.addActionListener(evento -> navegador.mostrarTela(Tela.INICIAL));
        botaoDescer.addActionListener(evento -> {
            if (!controlador.temGrupoAtivo()) {
                return;
            }
            controlador.iniciarProximaBatalha();
            navegador.mostrarTela(Tela.BATALHA);
        });

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        botoes.setOpaque(false);
        botoes.add(botaoVoltar);
        botoes.add(botaoDescer);

        rodape.add(rotuloEspacos, BorderLayout.WEST);
        rodape.add(botoes, BorderLayout.EAST);
        return rodape;
    }

    private void atualizarDetalhe() {
        Item selecionado = lista.getSelectedValue();
        if (selecionado == null) {
            limparDetalhe();
            return;
        }
        rotuloNomeDoItem.setText(selecionado.getNome());
        rotuloNomeDoItem.setForeground(Tema.corDaRaridade(selecionado.getRaridade()));
        rotuloRaridade.setText(selecionado.getRaridade().getRotulo());
        areaDeDescricao.setText(selecionado.descricao());

        botaoEquipar.setEnabled(selecionado instanceof Arma);
        botaoUsar.setEnabled(selecionado instanceof Usavel);
        botaoDescartar.setEnabled(true);
    }

    private void limparDetalhe() {
        rotuloNomeDoItem.setText("Selecione um item");
        rotuloNomeDoItem.setForeground(Tema.PERGAMINHO);
        rotuloRaridade.setText("");
        areaDeDescricao.setText("");
        botaoEquipar.setEnabled(false);
        botaoUsar.setEnabled(false);
        botaoDescartar.setEnabled(false);
    }

    private void aoClicarEquipar() {
        if (!(lista.getSelectedValue() instanceof Arma arma)) {
            return;
        }
        Heroi escolhido = escolherHeroi("Equipar " + arma.getNome() + " em qual herói?");
        if (escolhido == null) {
            return;
        }
        try {
            controlador.equiparArma(escolhido, arma);
            atualizar();
        } catch (JogoException e) {
            Dialogos.erro(this, e.getMessage());
        }
    }

    private void aoClicarUsar() {
        if (!(lista.getSelectedValue() instanceof Usavel usavel)) {
            return;
        }
        Item item = (Item) usavel;
        Heroi alvo = escolherHeroi("Usar " + item.getNome() + " em qual herói?");
        if (alvo == null) {
            return;
        }
        try {
            String narrativa = controlador.usarItemForaDeBatalha(usavel, alvo);
            atualizar();
            Dialogos.mensagem(this, "Item usado", narrativa);
        } catch (JogoException e) {
            Dialogos.erro(this, e.getMessage());
        }
    }

    private void aoClicarDescartar() {
        Item selecionado = lista.getSelectedValue();
        if (selecionado == null) {
            return;
        }
        boolean confirmado = Dialogos.confirmar(this, "Confirmar descarte",
                "Descartar " + selecionado.getNome() + "? Essa ação não pode ser desfeita.");
        if (!confirmado) {
            return;
        }
        try {
            controlador.descartarItem(selecionado);
            atualizar();
        } catch (JogoException e) {
            Dialogos.erro(this, e.getMessage());
        }
    }

    /** Diálogo com os heróis do grupo; {@code null} se o jogador cancelar. */
    private Heroi escolherHeroi(String titulo) {
        List<Heroi> herois = controlador.getGrupoAtivo().getHerois();
        return Dialogos.escolher(this, titulo, "Escolha o herói:", herois);
    }

    private static String paraHexadecimal(Color cor) {
        return String.format("#%06X", cor.getRGB() & 0xFFFFFF);
    }

    private static String escapar(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /**
     * Trunca {@code texto} com reticências ("…") até caber em
     * {@code larguraDisponivel}; devolve o texto original se já couber ou se
     * a largura ainda não for conhecida (primeira pintura, lista sem bounds).
     * A descrição completa nunca some — continua no painel de detalhe.
     */
    private static String truncarComReticencias(FontMetrics metricas, String texto, int larguraDisponivel) {
        if (larguraDisponivel <= 0 || metricas.stringWidth(texto) <= larguraDisponivel) {
            return texto;
        }
        String reticencias = "…";
        int larguraReticencias = metricas.stringWidth(reticencias);
        int fim = texto.length();
        while (fim > 0 && metricas.stringWidth(texto.substring(0, fim)) + larguraReticencias > larguraDisponivel) {
            fim--;
        }
        return texto.substring(0, fim) + reticencias;
    }

    /** Colore o nome pela raridade e a descrição em PERGAMINHO; seleção inverte para TOCHA/BREU. */
    private static final class RenderizadorDeItem extends DefaultListCellRenderer {

        /** Margem para as insets do renderer e uma folga de segurança contra o corte na borda. */
        private static final int FOLGA_HORIZONTAL = 16;

        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                boolean selecionado, boolean temFoco) {
            JLabel rotulo = (JLabel) super.getListCellRendererComponent(
                    lista, valor, indice, selecionado, temFoco);
            Item item = (Item) valor;
            rotulo.setFont(Tema.CORPO);
            rotulo.setOpaque(true);

            FontMetrics metricas = rotulo.getFontMetrics(Tema.CORPO);
            int larguraDisponivel = lista.getWidth() - FOLGA_HORIZONTAL;
            String prefixo = item.getNome() + " — ";
            int larguraParaDescricao = larguraDisponivel - metricas.stringWidth(prefixo);
            String descricao = truncarComReticencias(metricas, item.descricao(), larguraParaDescricao);

            if (selecionado) {
                rotulo.setBackground(Tema.TOCHA);
                rotulo.setForeground(Tema.BREU);
                rotulo.setText(item.getNome() + " — " + descricao);
            } else {
                rotulo.setBackground(Tema.PEDRA);
                rotulo.setForeground(Tema.PERGAMINHO);
                rotulo.setText("<html><span style='color:" + paraHexadecimal(Tema.corDaRaridade(item.getRaridade()))
                        + "'>" + escapar(item.getNome()) + "</span> — <span style='color:"
                        + paraHexadecimal(Tema.PERGAMINHO) + "'>" + escapar(descricao)
                        + "</span></html>");
            }
            return rotulo;
        }
    }
}
