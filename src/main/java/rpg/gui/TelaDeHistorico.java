package rpg.gui;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import rpg.controlador.ControladorDeJogo;
import rpg.excecao.PersistenciaException;

/**
 * Lista as batalhas já concluídas — data, grupo, monstro, resultado e
 * rodadas — lidas do histórico em texto pelo controlador.
 */
public class TelaDeHistorico extends JPanel {

    private static final String[] COLUNAS = {"Data", "Grupo", "Monstro", "Resultado", "Rodadas"};

    private final ControladorDeJogo controlador;
    private final Navegador navegador;
    private final DefaultTableModel modeloDaTabela;

    public TelaDeHistorico(ControladorDeJogo controlador, Navegador navegador) {
        this.controlador = controlador;
        this.navegador = navegador;

        setLayout(new BorderLayout(0, 16));
        setBackground(Tema.BREU);
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel titulo = new JLabel("CRÔNICAS PASSADAS", SwingConstants.CENTER);
        titulo.setFont(Tema.TITULO);
        titulo.setForeground(Tema.TOCHA);

        modeloDaTabela = new DefaultTableModel(COLUNAS, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        JTable tabela = new JTable(modeloDaTabela);
        tabela.setFont(Tema.CORPO);
        tabela.setBackground(Tema.PEDRA);
        tabela.setForeground(Tema.PERGAMINHO);
        tabela.setGridColor(Tema.BREU);
        tabela.setSelectionBackground(Tema.TOCHA);
        tabela.setSelectionForeground(Tema.BREU);
        tabela.setRowHeight(24);
        tabela.getTableHeader().setFont(Tema.CORPO);
        tabela.getTableHeader().setBackground(Tema.PEDRA);
        tabela.getTableHeader().setForeground(Tema.TOCHA);

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.getViewport().setBackground(Tema.PEDRA);

        JButton botaoVoltar = new JButton("Voltar");
        Tema.estilizarBotao(botaoVoltar);
        botaoVoltar.addActionListener(evento -> navegador.mostrarTela(Tela.INICIAL));

        JPanel painelDeBotoes = new JPanel();
        painelDeBotoes.setOpaque(false);
        painelDeBotoes.add(botaoVoltar);

        add(titulo, BorderLayout.NORTH);
        add(rolagem, BorderLayout.CENTER);
        add(painelDeBotoes, BorderLayout.SOUTH);
    }

    /** Recarrega as linhas do histórico a partir do arquivo em texto. */
    public void atualizar() {
        modeloDaTabela.setRowCount(0);
        try {
            List<String> linhas = controlador.lerHistorico();
            for (String linha : linhas) {
                modeloDaTabela.addRow(linha.split(";", COLUNAS.length));
            }
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
