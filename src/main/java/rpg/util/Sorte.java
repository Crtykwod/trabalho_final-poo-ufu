package rpg.util;

import java.util.Random;

/**
 * Fonte única de aleatoriedade do jogo.
 *
 * <p>Concentrar o {@link Random} aqui permite fixar a semente com o argumento
 * de linha de comando {@code --demo}, tornando as rolagens reprodutíveis
 * durante a apresentação.</p>
 */
public final class Sorte {

    private static Random random = new Random();

    private Sorte() {
    }

    /** Fixa a semente das rolagens (usado pelo modo demonstração). */
    public static void fixarSemente(long semente) {
        random = new Random(semente);
    }

    /** Rola um dado de {@code faces} faces: resultado entre 1 e {@code faces}. */
    public static int rolar(int faces) {
        return 1 + random.nextInt(faces);
    }

    /** Sorteia um índice válido para uma coleção de {@code tamanho} elementos. */
    public static int indice(int tamanho) {
        return random.nextInt(tamanho);
    }

    /** Devolve {@code true} com a probabilidade dada (entre 0.0 e 1.0). */
    public static boolean chance(double probabilidade) {
        return random.nextDouble() < probabilidade;
    }
}
