package rpg.gui;

/**
 * Contrato de navegação entre telas. As telas conhecem apenas esta interface
 * e o enum {@link Tela} — nunca a implementação concreta ({@code
 * JanelaPrincipal}), o que mantém cada tela independente da janela que a
 * hospeda.
 */
public interface Navegador {

    /** Exibe a tela informada, atualizando seus dados antes de trocar o card. */
    void mostrarTela(Tela tela);

    /**
     * Pede confirmação ao jogador e encerra o jogo só se ele responder "Sim".
     * É a única porta de saída: o botão "Sair" e o X da janela chamam este
     * mesmo método, para que a pergunta nunca fique diferente entre os dois.
     */
    void sair();
}
