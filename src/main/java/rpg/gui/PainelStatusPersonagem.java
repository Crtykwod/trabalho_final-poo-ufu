package rpg.gui;

import java.awt.BorderLayout;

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
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        rotuloNome.setFont(Tema.SUBTITULO);
        rotuloNome.setForeground(Tema.PERGAMINHO);
        rotuloClasseNivel.setFont(Tema.CORPO);
        rotuloClasseNivel.setForeground(Tema.PERGAMINHO);
        rotuloArma.setFont(Tema.CORPO);
        rotuloArma.setForeground(Tema.PERGAMINHO);
        rotuloRecurso.setFont(Tema.CORPO);
        rotuloRecurso.setForeground(Tema.PERGAMINHO);

        linhaDeRecurso.setOpaque(false);
        linhaDeRecurso.add(rotuloRecurso, BorderLayout.WEST);

        add(rotuloNome);
        add(rotuloClasseNivel);
        add(barraDeVida);
        add(linhaDeRecurso);
        add(rotuloArma);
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
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)));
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
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            rotuloClasseNivel.setVisible(false);
            linhaDeRecurso.setVisible(false);
            rotuloArma.setVisible(false);
        }
    }
}
