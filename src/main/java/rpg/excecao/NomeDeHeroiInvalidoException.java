package rpg.excecao;

/**
 * Lançada na criação do grupo quando um nome informado é vazio, curto demais
 * ou já existe um grupo salvo com o mesmo nome.
 */
public class NomeDeHeroiInvalidoException extends JogoException {

    public NomeDeHeroiInvalidoException(String mensagem) {
        super(mensagem);
    }
}
