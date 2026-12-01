package rpg.gui;

import java.awt.BorderLayout;
import java.util.Arrays;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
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
    private static final int COLUNA_RESULTADO = 3;
    private static final int COLUNA_RODADAS = 4;

    private final ControladorDeJogo controlador;
    private final Navegador navegador;
    private final DefaultTableModel modeloDaTabela;
    private final JLabel rotuloDeTotais = new JLabel(" ", SwingConstants.CENTER);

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

            /** Rodadas como número: o ordenador compara 9 antes de 10, não como texto. */
            @Override
            public Class<?> getColumnClass(int coluna) {
                return coluna == COLUNA_RODADAS ? Integer.class : String.class;
            }
        };
        JTable tabela = new JTable(modeloDaTabela);
        // Clicar no cabeçalho ordena; clicar de novo inverte a ordem.
        tabela.setAutoCreateRowSorter(true);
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

        rotuloDeTotais.setFont(Tema.CORPO);
        rotuloDeTotais.setForeground(Tema.PERGAMINHO);

        JPanel centro = new JPanel(new BorderLayout(0, 10));
        centro.setOpaque(false);
        centro.add(rolagem, BorderLayout.CENTER);
        centro.add(rotuloDeTotais, BorderLayout.SOUTH);

        JButton botaoVoltar = new JButton("Voltar");
        Tema.estilizarBotao(botaoVoltar);
        botaoVoltar.addActionListener(evento -> navegador.mostrarTela(Tela.INICIAL));

        JPanel painelDeBotoes = new JPanel();
        painelDeBotoes.setOpaque(false);
        painelDeBotoes.add(botaoVoltar);

        add(titulo, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(painelDeBotoes, BorderLayout.SOUTH);
    }

    /** Recarrega as linhas do histórico a partir do arquivo em texto, e os totais abaixo da tabela. */
    public void atualizar() {
        modeloDaTabela.setRowCount(0);
        int vitorias = 0;
        int derrotas = 0;
        int fugas = 0;
        try {
            List<String> linhas = controlador.lerHistorico();
            for (String linha : linhas) {
                String[] partes = linha.split(";", COLUNAS.length);
                if (partes.length < COLUNAS.length) {
                    continue; // linha incompleta: ignora em vez de quebrar a tela
                }
                // Cópia em Object[]: o String[] do split recusaria guardar um Integer.
                Object[] campos = Arrays.copyOf(partes, partes.length, Object[].class);
                try {
                    campos[COLUNA_RODADAS] = Integer.valueOf(partes[COLUNA_RODADAS].trim());
                } catch (NumberFormatException e) {
                    continue; // rodadas ilegíveis: ignora a linha
                }
                modeloDaTabela.addRow(campos);
                switch (partes[COLUNA_RESULTADO]) {
                    case "Vitória" -> vitorias++;
                    case "Derrota" -> derrotas++;
                    case "Fuga" -> fugas++;
                    default -> { }
                }
            }
        } catch (PersistenciaException e) {
            Dialogos.erro(this, e.getMessage());
        }
        rotuloDeTotais.setText("Vitórias: " + vitorias + " · Derrotas: " + derrotas + " · Fugas: " + fugas);
    }
}
