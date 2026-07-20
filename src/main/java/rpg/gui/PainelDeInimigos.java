package rpg.gui;

import java.awt.Dimension;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

import rpg.modelo.personagem.Monstro;

/**
 * Slot de interação à direita da tela de batalha — hoje mostra o(s)
 * inimigo(s) da rodada como um {@link PainelStatusPersonagem} por monstro,
 * mas o desenho já comporta N inimigos de propósito: está preparado para
 * hordas em futuros níveis da masmorra, e o próprio slot pode vir a
 * hospedar outros tipos de painel além de status de inimigo, se o jogo
 * crescer nessa direção.
 *
 * <p>Distribui os painéis com espaço igual acima, entre e abaixo — o
 * equivalente do {@code space-around} do CSS: com um único inimigo ele fica
 * centralizado verticalmente; com vários, o espaço se divide em partes
 * iguais entre eles.</p>
 */
public class PainelDeInimigos extends JPanel {

    /** Largura fixa da coluna — simétrica à coluna de heróis, no outro flanco da Crônica. */
    public static final int LARGURA_PREFERIDA = 300;

    public PainelDeInimigos() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        setPreferredSize(new Dimension(LARGURA_PREFERIDA, 0));
    }

    /** Limpa a coluna e reconstrói um {@link PainelStatusPersonagem} por inimigo, com cola "space-around". */
    public void exibir(List<Monstro> inimigos) {
        removeAll();
        add(Box.createVerticalGlue());
        for (Monstro inimigo : inimigos) {
            PainelStatusPersonagem painel = new PainelStatusPersonagem();
            painel.atualizar(inimigo);
            add(painel);
            add(Box.createVerticalGlue());
        }
        revalidate();
        repaint();
    }
}
