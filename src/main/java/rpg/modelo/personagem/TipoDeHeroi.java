package rpg.modelo.personagem;

/**
 * As três classes jogáveis. O enum elimina Strings mágicas entre a tela de
 * criação, o serviço e o arquivo de save.
 */
public enum TipoDeHeroi {

    GUERREIRO("Guerreiro"),
    MAGO("Mago"),
    ARQUEIRO("Arqueiro");

    private final String rotulo;

    TipoDeHeroi(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
