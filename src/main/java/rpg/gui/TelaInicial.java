package rpg.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import rpg.controlador.ControladorDeJogo;
import rpg.excecao.PersistenciaException;

/**
 * Tela de abertura do jogo: título, subtítulo e o menu principal — Nova
 * aventura, Continuar, Crônicas passadas, Ajuda e Sair.
 */
public class TelaInicial extends JPanel {

    private static final Dimension TAMANHO_BOTAO = new Dimension(320, 52);

    private static final String TEXTO_DA_AJUDA = """
            OBJETIVO
            Atravesse a masmorra vencendo, em ordem, o Goblin, o Esqueleto, o Golem e o chefe, \
            o Dragão Ancestral. Cada vitória dá experiência (os heróis sobem de nível) e itens de loot.

            OS HERÓIS
            • Guerreiro — muita vida. Golpe Furioso: dano dobrado, gasta 1 de Vigor.
            • Mago — ataca com Bola de Fogo (gasta mana). Cura Arcana: cura o aliado mais ferido.
            • Arqueiro — pode acertar críticos. Flecha Certeira: dano alto garantido, gasta 1 flecha encantada.

            NA BATALHA, cada herói escolhe uma ação por rodada:
            • Atacar — ataque comum no monstro.
            • Habilidade — a habilidade especial do herói.
            • Usar item — bebe uma poção do inventário.
            • Fugir — encerra a batalha, sem recompensa.

            SALVAMENTO
            O jogo salva sozinho ao fim de cada batalha e a cada mudança no inventário. \
            Use "Continuar" para retomar o seu grupo.""";

    private final ControladorDeJogo controlador;
    private final Navegador navegador;

    public TelaInicial(ControladorDeJogo controlador, Navegador navegador) {
        this.controlador = controlador;
        this.navegador = navegador;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Tema.BREU);

        JLabel titulo = new JLabel("A CRÔNICA DA MASMORRA");
        titulo.setFont(Tema.TITULO);
        titulo.setForeground(Tema.TOCHA);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitulo = new JLabel("um RPG por turnos");
        subtitulo.setFont(Tema.CORPO);
        subtitulo.setForeground(new Color(
                Tema.PERGAMINHO.getRed(), Tema.PERGAMINHO.getGreen(), Tema.PERGAMINHO.getBlue(), 153));
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton botaoNovaAventura = criarBotao("Nova aventura", this::aoClicarEmNovaAventura);
        JButton botaoContinuar = criarBotao("Continuar", this::aoClicarEmContinuar);
        JButton botaoHistorico = criarBotao("Crônicas passadas", this::aoClicarEmHistorico);
        JButton botaoAjuda = criarBotao("Ajuda",
                evento -> Dialogos.mensagemLonga(this, "Como jogar", TEXTO_DA_AJUDA));
        JButton botaoSair = criarBotao("Sair", evento -> navegador.sair());

        add(Box.createVerticalGlue());
        add(titulo);
        add(Box.createVerticalStrut(8));
        add(subtitulo);
        add(Box.createVerticalStrut(40));
        add(botaoNovaAventura);
        add(Box.createVerticalStrut(12));
        add(botaoContinuar);
        add(Box.createVerticalStrut(12));
        add(botaoHistorico);
        add(Box.createVerticalStrut(12));
        add(botaoAjuda);
        add(Box.createVerticalStrut(12));
        add(botaoSair);
        add(Box.createVerticalGlue());
    }

    private JButton criarBotao(String texto, ActionListener acao) {
        JButton botao = new JButton(texto);
        Tema.estilizarBotao(botao);
        botao.setAlignmentX(Component.CENTER_ALIGNMENT);
        botao.setMaximumSize(TAMANHO_BOTAO);
        botao.setPreferredSize(TAMANHO_BOTAO);
        botao.addActionListener(acao);
        return botao;
    }

    private void aoClicarEmNovaAventura(ActionEvent evento) {
        navegador.mostrarTela(Tela.CRIACAO);
    }

    private void aoClicarEmContinuar(ActionEvent evento) {
        try {
            List<String> gruposSalvos = controlador.listarGruposSalvos();
            if (gruposSalvos.isEmpty()) {
                Dialogos.mensagem(this, "Continuar", "Nenhum grupo salvo ainda. Comece uma nova aventura.");
                return;
            }
            String grupoEscolhido = Dialogos.escolher(this, "Escolha o grupo", "Qual grupo continuar?",
                    gruposSalvos);
            if (grupoEscolhido != null) {
                controlador.carregarGrupo(grupoEscolhido);
                navegador.mostrarTela(Tela.INVENTARIO);
            }
        } catch (PersistenciaException e) {
            Dialogos.erro(this, e.getMessage());
        }
    }

    private void aoClicarEmHistorico(ActionEvent evento) {
        navegador.mostrarTela(Tela.HISTORICO);
    }

    /** Tela sem estado dependente de dados salvos; nada a recarregar ao ser exibida. */
    public void atualizar() {
    }
}
