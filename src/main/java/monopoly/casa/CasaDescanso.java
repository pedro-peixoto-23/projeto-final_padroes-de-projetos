package monopoly.casa;

import monopoly.modelo.Jogador;
import monopoly.modelo.Partida;

public class CasaDescanso extends Casa {

    public CasaDescanso() {
        super("Descanso");
    }

    // Não aplica efeitos financeiros ou penalidades ao jogador.
    @Override
    public void executarAcao(Jogador jogador, Partida partida) {
    }
}
