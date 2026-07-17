package rpg.modelo.combate;

import java.util.ArrayList;
import java.util.List;

/**
 * Log narrativo central de uma batalha: acumula a linha que cada ação
 * devolve, alimentando o painel de crônica da GUI e o histórico de
 * batalhas.
 *
 * <p>Faz parte da <strong>composição</strong> de {@link Batalha} — nasce no
 * construtor da batalha e não existe fora dela.</p>
 */
public class Cronica {

    private final List<LinhaDaCronica> linhas = new ArrayList<>();

    /**
     * Acrescenta uma narrativa à crônica. Um texto com quebras de linha
     * (como a Baforada Flamejante, que narra um alvo por linha) vira uma
     * {@link LinhaDaCronica} por segmento, todas do mesmo {@code tipo}.
     */
    public void adicionar(String texto, TipoDeEvento tipo) {
        for (String segmento : texto.split("\n")) {
            linhas.add(new LinhaDaCronica(segmento, tipo));
        }
    }

    /** Todas as linhas narradas até agora, em ordem — lista imutável. */
    public List<LinhaDaCronica> linhas() {
        return List.copyOf(linhas);
    }

    public int quantidade() {
        return linhas.size();
    }
}
