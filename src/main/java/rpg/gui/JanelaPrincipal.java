package rpg.gui;

import java.awt.CardLayout;
import java.awt.Dimension;

import javax.swing.JFrame;

import rpg.controlador.ControladorDeJogo;

/**
 * Janela única do jogo: um {@link JFrame} com {@link CardLayout} hospedando
 * as cinco telas, cada uma num card identificado pelo nome do valor de
 * {@link Tela}. Implementa {@link Navegador} para que as telas troquem de
 * card sem conhecer esta classe — só a interface e o enum.
 */
public class JanelaPrincipal extends JFrame implements Navegador {

    private static final int LARGURA = 1100;
    private static final int ALTURA = 720;
    private static final int LARGURA_MINIMA = 960;
    private static final int ALTURA_MINIMA = 640;

    private final CardLayout cardLayout;

    private final TelaInicial telaInicial;
    private final TelaCriacaoDeGrupo telaCriacaoDeGrupo;
    private final TelaDeInventario telaDeInventario;
    private final TelaDeBatalha telaDeBatalha;
    private final TelaDeHistorico telaDeHistorico;

    public JanelaPrincipal(ControladorDeJogo controlador) {
        super("A Crônica da Masmorra");

        telaInicial = new TelaInicial(controlador, this);
        telaCriacaoDeGrupo = new TelaCriacaoDeGrupo(controlador, this);
        telaDeInventario = new TelaDeInventario(controlador, this);
        telaDeBatalha = new TelaDeBatalha(controlador, this);
        telaDeHistorico = new TelaDeHistorico(controlador, this);

        cardLayout = new CardLayout();
        getContentPane().setLayout(cardLayout);
        getContentPane().setBackground(Tema.BREU);

        getContentPane().add(telaInicial, Tela.INICIAL.name());
        getContentPane().add(telaCriacaoDeGrupo, Tela.CRIACAO.name());
        getContentPane().add(telaDeInventario, Tela.INVENTARIO.name());
        getContentPane().add(telaDeBatalha, Tela.BATALHA.name());
        getContentPane().add(telaDeHistorico, Tela.HISTORICO.name());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(LARGURA, ALTURA);
        setMinimumSize(new Dimension(LARGURA_MINIMA, ALTURA_MINIMA));
        setLocationRelativeTo(null);

        mostrarTela(Tela.INICIAL);
    }

    /**
     * Atualiza os dados da tela-alvo e mostra seu card. Despacho pinado: um
     * {@code switch} sobre o enum acessando diretamente os cinco campos
     * concretos — nenhuma interface ou superclasse nova só para uniformizar
     * a chamada de {@code atualizar()}.
     */
    @Override
    public void mostrarTela(Tela tela) {
        switch (tela) {
            case INICIAL -> telaInicial.atualizar();
            case CRIACAO -> telaCriacaoDeGrupo.atualizar();
            case INVENTARIO -> telaDeInventario.atualizar();
            case BATALHA -> telaDeBatalha.atualizar();
            case HISTORICO -> telaDeHistorico.atualizar();
        }
        cardLayout.show(getContentPane(), tela.name());
    }
}
