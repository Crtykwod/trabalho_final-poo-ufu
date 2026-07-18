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
 * Faixa de pergaminho que narra a batalha — a assinatura visual do jogo.
 * Um {@link JTextPane} não-editável dentro de um {@link JScrollPane},
 * colorindo cada linha pelo {@link TipoDeEvento} que ela representa. Sem
 * efeito de digitação: cada linha nova aparece de uma vez só.
 */
public class PainelCronica extends JPanel {

    /** Tocha escurecida, para manter contraste de leitura sobre o pergaminho. */
    private static final Color RECOMPENSA = new Color(0x8A5A1E);

    private final JTextPane texto = new JTextPane();
    private int ultimaLinhaExibida = 0;

    public PainelCronica() {
        super(new BorderLayout());
        texto.setEditable(false);
        texto.setBackground(Tema.PERGAMINHO);
        texto.setForeground(Tema.TINTA);
        texto.setFont(Tema.CRONICA);
        texto.setMargin(new Insets(16, 20, 16, 20));

        JScrollPane rolagem = new JScrollPane(texto);
        rolagem.setBorder(null);
        rolagem.getViewport().setBackground(Tema.PERGAMINHO);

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
        try {
            documento.insertString(documento.getLength(), linha.getTexto() + "\n", estilo);
        } catch (BadLocationException e) {
            throw new IllegalStateException("Falha ao escrever na crônica", e);
        }
    }

    private Color corDoEvento(TipoDeEvento tipo) {
        return switch (tipo) {
            case ATAQUE -> Tema.SANGUE;
            case HABILIDADE -> Tema.ARCANO;
            case ITEM -> Tema.MATA;
            case RECOMPENSA -> RECOMPENSA;
            case SISTEMA -> Tema.TINTA;
        };
    }
}
