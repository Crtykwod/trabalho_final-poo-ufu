package rpg.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.Box;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

import rpg.modelo.item.Arma;
import rpg.modelo.personagem.Heroi;
import rpg.modelo.personagem.Personagem;

/**
 * Painel reutilizável de status de um personagem: nome, classe e nível
 * (heróis), barra de vida, barra de recurso e arma equipada. Reaproveitado
 * na tela de batalha e na de inventário — reuso por composição na GUI.
 */
public class PainelStatusPersonagem extends JPanel {

    private final JLabel rotuloNome = new JLabel();
    private final JLabel rotuloClasseNivel = new JLabel();
    private final JLabel rotuloArma = new JLabel();
    private final JLabel rotuloRecurso = new JLabel();
    private final JPanel linhaDeRecurso = new JPanel(new BorderLayout(6, 0));
    private final BarraDeRecurso barraDeVida = new BarraDeRecurso(Tema.SANGUE);
    private BarraDeRecurso barraDeRecurso;

    public PainelStatusPersonagem() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Tema.PEDRA);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.TOCHA, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));

        rotuloNome.setFont(Tema.SUBTITULO);
        rotuloNome.setForeground(Tema.PERGAMINHO);
        rotuloClasseNivel.setFont(Tema.CORPO);
        rotuloClasseNivel.setForeground(Tema.PERGAMINHO);
        rotuloArma.setFont(Tema.CORPO);
        rotuloArma.setForeground(Tema.PERGAMINHO);
        rotuloRecurso.setFont(Tema.CORPO);
        rotuloRecurso.setForeground(Tema.PERGAMINHO);

        linhaDeRecurso.setOpaque(false);
        // BorderLayout estica seu componente CENTER para preencher a altura
        // da linha, ignorando o max size da barra — sem este teto aqui, a
        // barra de recurso do herói também esticaria como a de vida chegava
        // a esticar antes da correção em BarraDeRecurso.
        linhaDeRecurso.setMaximumSize(new Dimension(Integer.MAX_VALUE, BarraDeRecurso.ALTURA_PREFERIDA));
        linhaDeRecurso.add(rotuloRecurso, BorderLayout.WEST);

        add(rotuloNome);
        add(rotuloClasseNivel);
        add(barraDeVida);
        add(linhaDeRecurso);
        add(rotuloArma);
        // Cola vertical: em layouts que ainda forçam uma célula mais alta
        // que o conteúdo (ex.: GridLayout em TelaDeInventario), o espaço
        // sobrando vai para cá — conteúdo fica alinhado ao topo.
        add(Box.createVerticalGlue());
    }

    /**
     * Mesma lógica do teto de altura de {@link BarraDeRecurso}: sem isso,
     * este painel (um {@code JPanel} sem UI própria) herda altura máxima
     * efetivamente ilimitada. Dentro das colunas de heróis/inimigos da
     * batalha (BoxLayout vertical com cola "space-around" entre os
     * painéis), isso faria o painel — e não a cola ao redor dele — absorver
     * o espaço sobrando. A largura continua livre para preencher a coluna.
     */
    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    /**
     * Atualiza todos os campos a partir do personagem informado: heróis
     * mostram classe, nível, barra de recurso e arma; monstros mostram
     * apenas a barra de vida.
     */
    public void atualizar(Personagem personagem) {
        rotuloNome.setText(personagem.getNome());
        barraDeVida.definirValores(personagem.getPontosDeVida(), personagem.getPontosDeVidaMax());

        if (personagem instanceof Heroi heroi) {
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Tema.corDaClasse(heroi.getTipo()), 1),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)));
            rotuloClasseNivel.setText(heroi.getTipo().getRotulo() + " · nível " + heroi.getNivel());
            rotuloClasseNivel.setVisible(true);

            if (barraDeRecurso == null) {
                barraDeRecurso = new BarraDeRecurso(Tema.corDaClasse(heroi.getTipo()));
                linhaDeRecurso.add(barraDeRecurso, BorderLayout.CENTER);
            }
            rotuloRecurso.setText(heroi.nomeDoRecurso());
            barraDeRecurso.definirValores(heroi.getRecurso(), heroi.getRecursoMax());
            linhaDeRecurso.setVisible(true);

            Arma arma = heroi.getArmaEquipada();
            rotuloArma.setText(arma == null
                    ? "Arma: —"
                    : "Arma: " + arma.getNome() + " (+" + arma.getBonusDeDano() + ")");
            rotuloArma.setVisible(true);
        } else {
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Tema.TOCHA, 1),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)));
            rotuloClasseNivel.setVisible(false);
            linhaDeRecurso.setVisible(false);
            rotuloArma.setVisible(false);
        }
    }
}
