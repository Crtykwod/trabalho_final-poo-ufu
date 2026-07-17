package rpg.excecao;

/**
 * Falha de gravação ou leitura dos arquivos do jogo. Sempre encadeia a causa
 * original ({@code IOException} etc.) para diagnóstico, mas a mensagem é
 * amigável — é ela que chega ao jogador num diálogo.
 */
public class PersistenciaException extends JogoException {

    public PersistenciaException(String mensagem) {
        super(mensagem);
    }

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
