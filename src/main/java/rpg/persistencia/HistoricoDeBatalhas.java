package rpg.persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import rpg.excecao.PersistenciaException;

/**
 * Histórico de batalhas concluídas, em texto simples — uma linha por
 * batalha, no formato {@code data;grupo;monstro;resultado;turnos}. Legível a
 * olho nu, sem qualquer parser: é aberto direto no editor durante a demo.
 */
public class HistoricoDeBatalhas {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Path arquivo;

    public HistoricoDeBatalhas(Path arquivo) {
        this.arquivo = arquivo;
    }

    /** Anexa uma linha ao histórico com o resultado da batalha. */
    public void registrar(String grupo, String monstro, String resultado, int turnos) throws PersistenciaException {
        String linha = FORMATO_DATA.format(LocalDateTime.now())
                + ";" + grupo + ";" + monstro + ";" + resultado + ";" + turnos + System.lineSeparator();
        try {
            Path diretorioPai = arquivo.getParent();
            if (diretorioPai != null) {
                Files.createDirectories(diretorioPai);
            }
            Files.writeString(arquivo, linha, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new PersistenciaException("Falha ao registrar o histórico de batalhas.", e);
        }
    }

    /** Lê todas as linhas do histórico; devolve lista vazia se o arquivo ainda não existe. */
    public List<String> lerLinhas() throws PersistenciaException {
        if (!Files.exists(arquivo)) {
            return List.of();
        }
        try {
            return Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("Falha ao ler o histórico de batalhas.", e);
        }
    }
}
