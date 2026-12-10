package monopoly.modelo;

import java.util.Random;

public class Dados {

    private final Random random;

    public Dados() {
        this(new Random());
    }

    public Dados(Random random) {
        this.random = random;
    }

    // Lança dois dados e retorna um vetor com os resultados de 1 a 6.
    public int[] lancar() {
        int dado1 = random.nextInt(6) + 1;
        int dado2 = random.nextInt(6) + 1;

        return new int[]{dado1, dado2};
    }
}
