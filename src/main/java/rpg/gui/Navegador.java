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
}
