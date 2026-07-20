package rpg.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;

import javax.swing.JPanel;

/**
 * Barra de vida/mana/recurso pintada à mão — nunca {@code JProgressBar}
 * default. Sobrescreve {@link #paintComponent(Graphics)}: herança e
 * polimorfismo aplicados dentro da própria GUI.
 *
 * <p>Retângulo chanfrado (cantos cortados, não arredondados), preenchimento
 * proporcional ao valor atual, entalhes verticais a cada 25% e o valor
 * numérico à direita.</p>
 */
public class BarraDeRecurso extends JPanel {

    /** Altura fixa da barra — visível também para {@link PainelStatusPersonagem}. */
    static final int ALTURA_PREFERIDA = 26;
    private static final int CHANFRO = 6;

    private final Color corDePreenchimento;
    private int atual;
    private int max = 1;

    public BarraDeRecurso(Color corDePreenchimento) {
        this.corDePreenchimento = corDePreenchimento;
        setOpaque(false);
        setPreferredSize(new Dimension(160, ALTURA_PREFERIDA));
    }

    /** Atualiza os valores exibidos e repinta a barra. */
    public void definirValores(int atual, int max) {
        this.atual = atual;
        this.max = Math.max(1, max);
        repaint();
    }

    /**
     * Sem esta sobrescrita, {@link JPanel#getMaximumSize()} devolve um valor
     * efetivamente ilimitado quando nenhuma UI define preferredSize — dentro
     * de um {@code BoxLayout} vertical, isso faz a barra herdar todo o
     * espaço sobrando e virar um bloco enorme (caso do monstro, cujo painel
     * de status recebe uma célula de grade bem mais alta que a de um herói).
     * A largura continua livre para esticar; só a altura fica travada.
     */
    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int largura = getWidth();
        int altura = getHeight();
        Polygon contorno = contornoChanfrado(largura, altura);

        g2.setColor(Tema.PEDRA);
        g2.fillPolygon(contorno);

        double proporcao = Math.max(0.0, Math.min(1.0, (double) atual / max));
        int larguraPreenchida = (int) Math.round((largura - 2) * proporcao);
        if (larguraPreenchida > 0) {
            g2.setClip(contorno);
            g2.setColor(corDePreenchimento);
            g2.fillRect(1, 1, larguraPreenchida, altura - 2);
            g2.setClip(null);
        }

        g2.setColor(Tema.BREU);
        for (int marca = 1; marca < 4; marca++) {
            int x = largura * marca / 4;
            g2.drawLine(x, 1, x, altura - 2);
        }

        g2.setColor(Tema.TOCHA);
        g2.drawPolygon(contorno);

        String texto = atual + "/" + max;
        g2.setFont(Tema.NUMEROS);
        FontMetrics metricas = g2.getFontMetrics();
        int textoX = largura - metricas.stringWidth(texto) - CHANFRO;
        int textoY = (altura - metricas.getHeight()) / 2 + metricas.getAscent();
        g2.setColor(Tema.PERGAMINHO);
        g2.drawString(texto, textoX, textoY);

        g2.dispose();
    }

    /** Retângulo com os cantos superior-direito e inferior-esquerdo cortados. */
    private Polygon contornoChanfrado(int largura, int altura) {
        Polygon poligono = new Polygon();
        poligono.addPoint(0, 0);
        poligono.addPoint(Math.max(0, largura - 1 - CHANFRO), 0);
        poligono.addPoint(largura - 1, CHANFRO);
        poligono.addPoint(largura - 1, altura - 1);
        poligono.addPoint(CHANFRO, altura - 1);
        poligono.addPoint(0, Math.max(0, altura - 1 - CHANFRO));
        return poligono;
    }
}
