package rpg.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import rpg.controlador.ControladorDeJogo;
import rpg.excecao.PersistenciaException;

/**
 * Tela de abertura do jogo: título, subtítulo e o menu principal — Nova
 * aventura, Continuar, Crônicas passadas e Sair.
 */
public class TelaInicial extends JPanel {

    private static final Dimension TAMANHO_BOTAO = new Dimension(320, 52);

    private final ControladorDeJogo controlador;
    private final Navegador navegador;

    public TelaInicial(ControladorDeJogo controlador, Navegador navegador) {
        this.controlador = controlador;
        this.navegador = navegador;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Tema.BREU);

        JLabel titulo = new JLabel("A CRÔNICA DA MASMORRA");
        titulo.setFont(Tema.TITULO);
        titulo.setForeground(Tema.TOCHA);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitulo = new JLabel("um RPG por turnos");
        subtitulo.setFont(Tema.CORPO);
        subtitulo.setForeground(new Color(
                Tema.PERGAMINHO.getRed(), Tema.PERGAMINHO.getGreen(), Tema.PERGAMINHO.getBlue(), 153));
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton botaoNovaAventura = criarBotao("Nova aventura", this::aoClicarEmNovaAventura);
        JButton botaoContinuar = criarBotao("Continuar", this::aoClicarEmContinuar);
        JButton botaoHistorico = criarBotao("Crônicas passadas", this::aoClicarEmHistorico);
        JButton botaoSair = criarBotao("Sair", evento -> System.exit(0));

        add(Box.createVerticalGlue());
        add(titulo);
        add(Box.createVerticalStrut(8));
        add(subtitulo);
        add(Box.createVerticalStrut(40));
        add(botaoNovaAventura);
        add(Box.createVerticalStrut(12));
        add(botaoContinuar);
        add(Box.createVerticalStrut(12));
        add(botaoHistorico);
        add(Box.createVerticalStrut(12));
        add(botaoSair);
        add(Box.createVerticalGlue());
    }

    private JButton criarBotao(String texto, ActionListener acao) {
        JButton botao = new JButton(texto);
        Tema.estilizarBotao(botao);
        botao.setAlignmentX(Component.CENTER_ALIGNMENT);
        botao.setMaximumSize(TAMANHO_BOTAO);
        botao.setPreferredSize(TAMANHO_BOTAO);
        botao.addActionListener(acao);
        return botao;
    }

    private void aoClicarEmNovaAventura(ActionEvent evento) {
        navegador.mostrarTela(Tela.CRIACAO);
    }

    private void aoClicarEmContinuar(ActionEvent evento) {
        try {
            List<String> gruposSalvos = controlador.listarGruposSalvos();
            if (gruposSalvos.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nenhum grupo salvo ainda. Comece uma nova aventura.",
                        "Continuar", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            JComboBox<String> selecaoDeGrupo = new JComboBox<>(gruposSalvos.toArray(new String[0]));
            int escolha = JOptionPane.showConfirmDialog(this, selecaoDeGrupo, "Escolha o grupo",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (escolha == JOptionPane.OK_OPTION) {
                controlador.carregarGrupo((String) selecaoDeGrupo.getSelectedItem());
                navegador.mostrarTela(Tela.INVENTARIO);
            }
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aoClicarEmHistorico(ActionEvent evento) {
        navegador.mostrarTela(Tela.HISTORICO);
    }

    /** Tela sem estado dependente de dados salvos; nada a recarregar ao ser exibida. */
    public void atualizar() {
    }
}
