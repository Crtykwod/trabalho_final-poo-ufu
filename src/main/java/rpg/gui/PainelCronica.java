package rpg.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Insets;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

import rpg.modelo.combate.Cronica;
import rpg.modelo.combate.LinhaDaCronica;
import rpg.modelo.combate.TipoDeEvento;

/**
 * Laje de pedra cinza-chumbo que narra a batalha — a assinatura visual do
 * jogo. Um {@link JTextPane} não-editável dentro de um {@link JScrollPane},
 * colorindo cada linha pelo {@link TipoDeEvento} que ela representa. Sem
 * efeito de digitação: cada linha nova aparece de uma vez só.
 */
public class PainelCronica extends JPanel {

    /** Cores por tipo de evento, recalibradas para leitura sobre {@link Tema#CHUMBO}. */
    private static final Color COR_ATAQUE = new Color(0xE08573);
    private static final Color COR_HABILIDADE = new Color(0x9DB8E3);
    private static final Color COR_ITEM = new Color(0xA9C08B);
    private static final Color COR_SISTEMA = new Color(0xB9B4A8);

    private final JTextPane texto = new JTextPane();
    private int ultimaLinhaExibida = 0;

    public PainelCronica() {
        super(new BorderLayout());
        texto.setEditable(false);
        texto.setBackground(Tema.CHUMBO);
        texto.setForeground(Tema.PERGAMINHO);
        texto.setFont(Tema.CRONICA);
        texto.setMargin(new Insets(10, 18, 10, 18));

        JScrollPane rolagem = new JScrollPane(texto);
        rolagem.setBorder(null);
        rolagem.getViewport().setBackground(Tema.CHUMBO);

        setOpaque(false);
        add(rolagem, BorderLayout.CENTER);
    }

    /** Acrescenta ao painel apenas as linhas da crônica ainda não exibidas. */
    public void exibir(Cronica cronica) {
        List<LinhaDaCronica> linhas = cronica.linhas();
        StyledDocument documento = texto.getStyledDocument();
        for (int i = ultimaLinhaExibida; i < linhas.size(); i++) {
            inserir(documento, linhas.get(i));
        }
        ultimaLinhaExibida = linhas.size();
        texto.setCaretPosition(documento.getLength());
    }

    /** Esvazia o painel e reinicia a contagem de linhas já exibidas. */
    public void limpar() {
        texto.setText("");
        ultimaLinhaExibida = 0;
    }

    private void inserir(StyledDocument documento, LinhaDaCronica linha) {
        SimpleAttributeSet estilo = new SimpleAttributeSet();
        StyleConstants.setForeground(estilo, corDoEvento(linha.getTipo()));
        if (linha.getTipo() == TipoDeEvento.SISTEMA) {
            // A fonte da Crônica já é itálica por padrão (Tema.CRONICA); a
            // marca explícita aqui garante que a linha de sistema continue
            // itálica mesmo se o padrão do painel mudar no futuro.
            StyleConstants.setItalic(estilo, true);
        }
        try {
            documento.insertString(documento.getLength(), linha.getTexto() + "\n", estilo);
        } catch (BadLocationException e) {
            throw new IllegalStateException("Falha ao escrever na crônica", e);
        }
    }

    private Color corDoEvento(TipoDeEvento tipo) {
        return switch (tipo) {
            case ATAQUE -> COR_ATAQUE;
            case HABILIDADE -> COR_HABILIDADE;
            case ITEM -> COR_ITEM;
            case RECOMPENSA -> Tema.TOCHA;
            case SISTEMA -> COR_SISTEMA;
        };
    }
}
