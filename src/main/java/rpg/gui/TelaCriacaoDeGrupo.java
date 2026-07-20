package rpg.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import rpg.controlador.ControladorDeJogo;
import rpg.excecao.JogoException;
import rpg.excecao.NomeDeHeroiInvalidoException;
import rpg.modelo.personagem.TipoDeHeroi;

/**
 * Tela de criação do grupo: nome do grupo e um card por classe, cada um com
 * atributos e habilidade típica à vista — a herança fica visível antes mesmo
 * da primeira batalha.
 */
public class TelaCriacaoDeGrupo extends JPanel {

    private static final String NOME_DO_GRUPO_PADRAO = "Os Intrépidos";
    private static final String NOME_GUERREIRO_PADRAO = "Brutus";
    private static final String NOME_MAGO_PADRAO = "Merlin";
    private static final String NOME_ARQUEIRO_PADRAO = "Sylvan";

    private final ControladorDeJogo controlador;
    private final Navegador navegador;

    private final JTextField campoNomeDoGrupo = new JTextField(NOME_DO_GRUPO_PADRAO, 20);
    private final JTextField campoNomeGuerreiro = new JTextField(NOME_GUERREIRO_PADRAO, 12);
    private final JTextField campoNomeMago = new JTextField(NOME_MAGO_PADRAO, 12);
    private final JTextField campoNomeArqueiro = new JTextField(NOME_ARQUEIRO_PADRAO, 12);

    public TelaCriacaoDeGrupo(ControladorDeJogo controlador, Navegador navegador) {
        this.controlador = controlador;
        this.navegador = navegador;

        setLayout(new BorderLayout(0, 16));
        setBackground(Tema.BREU);
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        add(construirTopo(), BorderLayout.NORTH);
        add(construirCards(), BorderLayout.CENTER);
        add(construirBotoes(), BorderLayout.SOUTH);
    }

    private JPanel construirTopo() {
        JLabel titulo = new JLabel("ESCOLHA SEU HERÓI", SwingConstants.CENTER);
        titulo.setFont(Tema.TITULO);
        titulo.setForeground(Tema.TOCHA);

        JLabel rotuloNomeDoGrupo = new JLabel("Nome do grupo:");
        rotuloNomeDoGrupo.setFont(Tema.CORPO);
        rotuloNomeDoGrupo.setForeground(Tema.PERGAMINHO);
        campoNomeDoGrupo.setFont(Tema.CORPO);

        JPanel linhaDeNomeDoGrupo = new JPanel();
        linhaDeNomeDoGrupo.setOpaque(false);
        linhaDeNomeDoGrupo.add(rotuloNomeDoGrupo);
        linhaDeNomeDoGrupo.add(campoNomeDoGrupo);

        JPanel painelDoTopo = new JPanel(new BorderLayout());
        painelDoTopo.setOpaque(false);
        painelDoTopo.add(titulo, BorderLayout.NORTH);
        painelDoTopo.add(linhaDeNomeDoGrupo, BorderLayout.SOUTH);
        return painelDoTopo;
    }

    private JPanel construirCards() {
        JPanel painelDeCards = new JPanel(new GridLayout(1, 3, 20, 0));
        painelDeCards.setOpaque(false);
        painelDeCards.add(construirCard(TipoDeHeroi.GUERREIRO, "PV 50 · Força 8 · Vigor 3",
                "Golpe Furioso", campoNomeGuerreiro));
        painelDeCards.add(construirCard(TipoDeHeroi.MAGO, "PV 34 · Força 4 · Mana 20",
                "Cura Arcana", campoNomeMago));
        painelDeCards.add(construirCard(TipoDeHeroi.ARQUEIRO, "PV 40 · Força 6 · Flechas 3",
                "Flecha Certeira", campoNomeArqueiro));
        return painelDeCards;
    }

    private JPanel construirCard(TipoDeHeroi tipo, String atributos, String habilidade, JTextField campoNome) {
        Color corDaClasse = Tema.corDaClasse(tipo);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Tema.PEDRA);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(corDaClasse, 2),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));

        JLabel rotuloClasse = new JLabel(tipo.getRotulo().toUpperCase());
        rotuloClasse.setFont(Tema.SUBTITULO);
        rotuloClasse.setForeground(corDaClasse);
        rotuloClasse.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Tema.NUMEROS (Monospaced Bold) tem um "M" maiúsculo com glifo
        // quebrado neste JDK ("Mana" renderiza como "Hana"); esta linha é
        // texto corrido, não dígitos de barra, então usa CORPO em negrito —
        // Tema.NUMEROS continua reservado para os números das barras.
        JLabel rotuloAtributos = new JLabel(atributos);
        rotuloAtributos.setFont(Tema.CORPO.deriveFont(Font.BOLD));
        rotuloAtributos.setForeground(Tema.PERGAMINHO);
        rotuloAtributos.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel rotuloHabilidade = new JLabel("Habilidade: " + habilidade);
        rotuloHabilidade.setFont(Tema.CORPO);
        rotuloHabilidade.setForeground(Tema.PERGAMINHO);
        rotuloHabilidade.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel rotuloNome = new JLabel("Nome:");
        rotuloNome.setFont(Tema.CORPO);
        rotuloNome.setForeground(Tema.PERGAMINHO);
        rotuloNome.setAlignmentX(Component.CENTER_ALIGNMENT);

        campoNome.setFont(Tema.CORPO);
        campoNome.setMaximumSize(new Dimension(200, 34));
        campoNome.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(rotuloClasse);
        card.add(Box.createVerticalStrut(10));
        card.add(rotuloAtributos);
        card.add(Box.createVerticalStrut(10));
        card.add(rotuloHabilidade);
        card.add(Box.createVerticalStrut(16));
        card.add(rotuloNome);
        card.add(Box.createVerticalStrut(4));
        card.add(campoNome);

        return card;
    }

    private JPanel construirBotoes() {
        JButton botaoForjar = new JButton("Forjar o grupo");
        Tema.estilizarBotao(botaoForjar);
        botaoForjar.addActionListener(this::aoClicarEmForjar);

        JButton botaoVoltar = new JButton("Voltar");
        Tema.estilizarBotao(botaoVoltar);
        botaoVoltar.addActionListener(evento -> navegador.mostrarTela(Tela.INICIAL));

        JPanel painelDeBotoes = new JPanel();
        painelDeBotoes.setOpaque(false);
        painelDeBotoes.add(botaoForjar);
        painelDeBotoes.add(botaoVoltar);
        return painelDeBotoes;
    }

    private void aoClicarEmForjar(ActionEvent evento) {
        try {
            controlador.criarGrupo(campoNomeDoGrupo.getText(), campoNomeGuerreiro.getText(),
                    campoNomeMago.getText(), campoNomeArqueiro.getText());
            navegador.mostrarTela(Tela.INVENTARIO);
        } catch (NomeDeHeroiInvalidoException e) {
            Dialogos.erro(this, e.getMessage());
        } catch (JogoException e) {
            Dialogos.erro(this, e.getMessage());
        }
    }

    /** Restaura os campos aos valores pré-preenchidos toda vez que a tela é exibida. */
    public void atualizar() {
        campoNomeDoGrupo.setText(NOME_DO_GRUPO_PADRAO);
        campoNomeGuerreiro.setText(NOME_GUERREIRO_PADRAO);
        campoNomeMago.setText(NOME_MAGO_PADRAO);
        campoNomeArqueiro.setText(NOME_ARQUEIRO_PADRAO);
    }
}
