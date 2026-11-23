package rpg.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog.ModalityType;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/**
 * Diálogos modais do design system da masmorra — substituem o alerta
 * genérico do look-and-feel usado antes nas cinco telas, que destoava do
 * resto da interface.
 *
 * <p>Todo diálogo é um {@link JDialog} modal com fundo {@link Tema#PEDRA},
 * borda composta de 2px na cor {@link Tema#TOCHA} ({@link Tema#SANGUE} nos
 * diálogos de erro), título em {@link Tema#SUBTITULO} na cor {@link
 * Tema#TOCHA} e mensagem em {@link Tema#CORPO} sobre {@link
 * Tema#PERGAMINHO}, com quebra de linha automática. Centraliza sobre a
 * janela-pai; ESC cancela/fecha; Enter aciona o botão padrão; nenhum ícone
 * do look-and-feel é desenhado.</p>
 *
 * <p>Classe utilitária: só métodos estáticos, sem estado e sem instâncias.</p>
 */
public final class Dialogos {

    private static final int LARGURA_DO_TEXTO = 340;
    private static final int LARGURA_DO_TEXTO_LONGO = 560;
    private static final int LARGURA_MINIMA = 320;

    private Dialogos() {
    }

    /** Diálogo informativo com um único botão "OK". */
    public static void mensagem(Component pai, String titulo, String texto) {
        mensagem(pai, titulo, texto, LARGURA_DO_TEXTO);
    }

    /** Como {@link #mensagem}, mas mais largo — para textos longos, como a ajuda do jogo. */
    public static void mensagemLonga(Component pai, String titulo, String texto) {
        mensagem(pai, titulo, texto, LARGURA_DO_TEXTO_LONGO);
    }

    private static void mensagem(Component pai, String titulo, String texto, int larguraDoTexto) {
        JDialog dialogo = construirBase(pai, titulo, texto, null, Tema.TOCHA, larguraDoTexto);
        JButton botaoOk = criarBotao("OK", dialogo, null);
        finalizar(dialogo, botaoOk, botaoOk);
        dialogo.setVisible(true);
    }

    /** Diálogo de erro — título fixo "Algo deu errado", borda em {@link Tema#SANGUE}. */
    public static void erro(Component pai, String texto) {
        JDialog dialogo = construirBase(pai, "Algo deu errado", texto, null, Tema.SANGUE, LARGURA_DO_TEXTO);
        JButton botaoOk = criarBotao("OK", dialogo, null);
        finalizar(dialogo, botaoOk, botaoOk);
        dialogo.setVisible(true);
    }

    /** Diálogo de confirmação Sim/Não; devolve {@code true} somente se "Sim" for escolhido. */
    public static boolean confirmar(Component pai, String titulo, String pergunta) {
        AtomicBoolean resultado = new AtomicBoolean(false);
        JDialog dialogo = construirBase(pai, titulo, pergunta, null, Tema.TOCHA, LARGURA_DO_TEXTO);
        JButton botaoSim = criarBotao("Sim", dialogo, () -> resultado.set(true));
        JButton botaoNao = criarBotao("Não", dialogo, null);
        finalizar(dialogo, botaoSim, botaoSim, botaoNao);
        dialogo.setVisible(true);
        return resultado.get();
    }

    /**
     * Diálogo com um combo estilizado (fundo {@link Tema#PEDRA}, texto
     * {@link Tema#PERGAMINHO}) listando {@code opcoes}; devolve a opção
     * confirmada ou {@code null} se o jogador cancelar.
     */
    public static <T> T escolher(Component pai, String titulo, String texto, List<T> opcoes) {
        AtomicReference<T> resultado = new AtomicReference<>();
        JComboBox<T> combo = new JComboBox<>();
        opcoes.forEach(combo::addItem);
        estilizarCombo(combo);

        JDialog dialogo = construirBase(pai, titulo, texto, combo, Tema.TOCHA, LARGURA_DO_TEXTO);
        JButton botaoOk = criarBotao("OK", dialogo, () -> {
            @SuppressWarnings("unchecked")
            T selecionado = (T) combo.getSelectedItem();
            resultado.set(selecionado);
        });
        JButton botaoCancelar = criarBotao("Cancelar", dialogo, null);
        finalizar(dialogo, botaoOk, botaoOk, botaoCancelar);
        dialogo.setVisible(true);
        return resultado.get();
    }

    private static void estilizarCombo(JComboBox<?> combo) {
        combo.setFont(Tema.CORPO);
        combo.setBackground(Tema.PEDRA);
        combo.setForeground(Tema.PERGAMINHO);
        combo.setBorder(BorderFactory.createLineBorder(Tema.TOCHA, 1));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                    boolean selecionado, boolean temFoco) {
                JLabel rotulo = (JLabel) super.getListCellRendererComponent(
                        lista, valor, indice, selecionado, temFoco);
                rotulo.setFont(Tema.CORPO);
                rotulo.setBackground(selecionado ? Tema.TOCHA : Tema.PEDRA);
                rotulo.setForeground(selecionado ? Tema.BREU : Tema.PERGAMINHO);
                return rotulo;
            }
        });
    }

    /** Monta título, mensagem (com quebra automática) e o conteúdo extra opcional. */
    private static JDialog construirBase(Component pai, String titulo, String texto,
            JComponent conteudoExtra, Color corDaBorda, int larguraDoTexto) {
        Window janela = SwingUtilities.getWindowAncestor(pai);
        JDialog dialogo = new JDialog(janela, titulo, ModalityType.APPLICATION_MODAL);
        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialogo.setResizable(false);

        JPanel raiz = new JPanel(new BorderLayout(0, 16));
        raiz.setBackground(Tema.PEDRA);
        raiz.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(corDaBorda, 2),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)));

        JLabel rotuloTitulo = new JLabel(titulo);
        rotuloTitulo.setFont(Tema.SUBTITULO);
        rotuloTitulo.setForeground(Tema.TOCHA);

        JLabel rotuloMensagem = new JLabel(paraHtmlComQuebra(texto, larguraDoTexto));
        rotuloMensagem.setFont(Tema.CORPO);
        rotuloMensagem.setForeground(Tema.PERGAMINHO);
        rotuloMensagem.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.add(rotuloMensagem);
        if (conteudoExtra != null) {
            conteudoExtra.setAlignmentX(Component.LEFT_ALIGNMENT);
            Dimension tamanhoDoExtra = new Dimension(larguraDoTexto, conteudoExtra.getPreferredSize().height);
            conteudoExtra.setMaximumSize(tamanhoDoExtra);
            centro.add(Box.createVerticalStrut(14));
            centro.add(conteudoExtra);
        }

        raiz.add(rotuloTitulo, BorderLayout.NORTH);
        raiz.add(centro, BorderLayout.CENTER);
        dialogo.setContentPane(raiz);
        return dialogo;
    }

    private static JButton criarBotao(String texto, JDialog dialogo, Runnable aoConfirmar) {
        JButton botao = new JButton(texto);
        Tema.estilizarBotao(botao);
        botao.addActionListener(evento -> {
            if (aoConfirmar != null) {
                aoConfirmar.run();
            }
            dialogo.dispose();
        });
        return botao;
    }

    /** Acrescenta a barra de botões, liga ESC/Enter, ajusta o tamanho e centraliza sobre a janela-pai. */
    private static void finalizar(JDialog dialogo, JButton botaoPadrao, JButton... botoes) {
        JPanel painelDeBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        painelDeBotoes.setOpaque(false);
        for (JButton botao : botoes) {
            painelDeBotoes.add(botao);
        }
        JComponent raiz = (JComponent) dialogo.getContentPane();
        raiz.add(painelDeBotoes, BorderLayout.SOUTH);

        JRootPane raizDaJanela = dialogo.getRootPane();
        raizDaJanela.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "fecharDialogo");
        raizDaJanela.getActionMap().put("fecharDialogo", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                dialogo.dispose();
            }
        });
        raizDaJanela.setDefaultButton(botaoPadrao);

        dialogo.pack();
        if (dialogo.getWidth() < LARGURA_MINIMA) {
            dialogo.setSize(LARGURA_MINIMA, dialogo.getHeight());
        }
        dialogo.setLocationRelativeTo(dialogo.getOwner());
    }

    /** Escapa HTML básico e envolve o texto num corpo de largura fixa para quebrar linha automaticamente. */
    private static String paraHtmlComQuebra(String texto, int larguraDoTexto) {
        String escapado = texto == null ? "" : texto
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\n", "<br>");
        return "<html><body style='width:" + larguraDoTexto + "px'>" + escapado + "</body></html>";
    }
}
