package rpg.excecao;

/**
 * Especialização de {@link PersistenciaException} para arquivos de save que
 * existem mas não podem ser interpretados: linha mal formada, campo
 * obrigatório ausente ou valor inválido. A mensagem sempre aponta o arquivo
 * e o motivo exato, para o problema ser localizável no editor de texto.
 */
public class ArquivoCorrompidoException extends PersistenciaException {

    public ArquivoCorrompidoException(String arquivo, String motivo) {
        super("Arquivo de save corrompido (" + arquivo + "): " + motivo);
    }
}
