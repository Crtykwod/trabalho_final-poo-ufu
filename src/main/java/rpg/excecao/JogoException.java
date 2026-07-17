package rpg.excecao;

/**
 * Base de todas as exceções de regra do jogo.
 *
 * <p>É checked ({@code extends Exception}) de propósito: obriga as camadas
 * superiores a decidir o que fazer quando uma regra do jogo é violada, e
 * permite às telas um catch genérico de segurança.</p>
 */
public abstract class JogoException extends Exception {

    protected JogoException(String mensagem) {
        super(mensagem);
    }

    protected JogoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
