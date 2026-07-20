package rpg.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.border.Border;

import rpg.modelo.item.Raridade;
import rpg.modelo.personagem.TipoDeHeroi;

/**
 * Paleta, tipografia e helpers visuais da masmorra — os valores fixados em
 * {@code docs/design-visual.md}, concentrados aqui para que nenhuma tela
 * espalhe cor ou fonte solta pelo código.
 *
 * <p>Classe utilitária: só constantes e métodos estáticos, sem estado e sem
 * instâncias.</p>
 */
public final class Tema {

    /** Fundo geral — marrom-negro quente, nunca preto puro. */
    public static final Color BREU = new Color(0x191310);
    /** Painéis e superfícies elevadas. */
    public static final Color PEDRA = new Color(0x2B2119);
    /** Fundo da Crônica: cinza-chumbo simulando pedra gravada, mais frio que {@link #PEDRA}. */
    public static final Color CHUMBO = new Color(0x3F4145);
    /** Acento primário: botões de ação, foco, títulos. */
    public static final Color TOCHA = new Color(0xD98E32);
    /** Texto principal sobre fundo escuro — não é mais o fundo da Crônica (ver {@link #CHUMBO}). */
    public static final Color PERGAMINHO = new Color(0xEADFC4);
    /** Texto sobre o pergaminho. */
    public static final Color TINTA = new Color(0x33241B);
    /** HP, dano — e cor de classe do Guerreiro. */
    public static final Color SANGUE = new Color(0xA63D33);
    /** MP, magia — e cor de classe do Mago. */
    public static final Color ARCANO = new Color(0x4C6FA5);
    /** Cura/XP — e cor de classe do Arqueiro. */
    public static final Color MATA = new Color(0x667B44);

    private static final Color COR_RARO = new Color(0x7C9CC9);

    /** Títulos de tela em caixa-alta com tracking largo; nomes de personagens. */
    public static final Font TITULO = new Font(Font.SERIF, Font.BOLD, 42);
    /** Subtítulos e nomes de personagem em destaque. */
    public static final Font SUBTITULO = new Font(Font.SERIF, Font.BOLD, 26);
    /** Botões, rótulos, formulários. */
    public static final Font CORPO = new Font(Font.SANS_SERIF, Font.PLAIN, 18);
    /** Narração dos turnos na Crônica. */
    public static final Font CRONICA = new Font(Font.SERIF, Font.ITALIC, 19);
    /** Dano, HP/MP, atributos — sempre monoespaçado, para alinhar e "pesar". */
    public static final Font NUMEROS = new Font(Font.MONOSPACED, Font.BOLD, 17);

    private static final Border BORDA_NORMAL = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(TOCHA, 1),
            BorderFactory.createEmptyBorder(6, 20, 6, 20));

    /** Borda dupla: acessível e visível do fundo de uma sala de aula. */
    private static final Border BORDA_FOCO = BorderFactory.createCompoundBorder(
            BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(TOCHA, 1),
                    BorderFactory.createLineBorder(PEDRA, 2)),
            BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(TOCHA, 1),
                    BorderFactory.createEmptyBorder(4, 18, 4, 18)));

    private Tema() {
    }

    /** Cor de classe: aparece no card de criação, na moldura e no nome do herói. */
    public static Color corDaClasse(TipoDeHeroi tipo) {
        return switch (tipo) {
            case GUERREIRO -> SANGUE;
            case MAGO -> ARCANO;
            case ARQUEIRO -> MATA;
        };
    }

    /** Cor de raridade, usada para colorir a listagem do inventário. */
    public static Color corDaRaridade(Raridade raridade) {
        return switch (raridade) {
            case COMUM -> PERGAMINHO;
            case RARO -> COR_RARO;
            case LENDARIO -> TOCHA;
        };
    }

    /**
     * Aplica a identidade visual do botão de ação: fundo {@link #PEDRA}, texto
     * {@link #PERGAMINHO}, borda 1px {@link #TOCHA}; hover inverte (fundo
     * {@link #TOCHA}, texto {@link #BREU}); foco de teclado ganha borda dupla,
     * visível mesmo num projetor.
     */
    public static void estilizarBotao(JButton botao) {
        botao.setFont(CORPO);
        botao.setBackground(PEDRA);
        botao.setForeground(PERGAMINHO);
        botao.setBorder(BORDA_NORMAL);
        botao.setOpaque(true);
        botao.setFocusPainted(false);
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        botao.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evento) {
                botao.setBackground(TOCHA);
                botao.setForeground(BREU);
            }

            @Override
            public void mouseExited(MouseEvent evento) {
                botao.setBackground(PEDRA);
                botao.setForeground(PERGAMINHO);
            }
        });

        botao.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent evento) {
                botao.setBorder(BORDA_FOCO);
            }

            @Override
            public void focusLost(FocusEvent evento) {
                botao.setBorder(BORDA_NORMAL);
            }
        });
    }
}
