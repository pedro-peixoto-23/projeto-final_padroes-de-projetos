package monopoly.casa;

import monopoly.carta.Carta;
import monopoly.modelo.Jogador;
import monopoly.modelo.Partida;

import java.util.List;
import java.util.Random;

public class CasaSorteReves extends Casa {

    private final List<Carta> cartas;
    private final Random random;

    public CasaSorteReves(List<Carta> cartas) {
        this(cartas, new Random());
    }

    public CasaSorteReves(List<Carta> cartas, Random random) {
        super("Sorte ou Revés");
        this.cartas = List.copyOf(cartas);
        this.random = random;
    }

    // Sorteia uma carta, exibe sua descrição e executa seu efeito.
    @Override
    public void executarAcao(Jogador jogador, Partida partida) {
        int indice = random.nextInt(cartas.size());

        Carta carta = cartas.get(indice);

        partida.exibirMensagem(carta.getDescricao());

        carta.executar(jogador, partida);
    }
}
