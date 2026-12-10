package monopoly.casa;

import monopoly.modelo.Jogador;
import monopoly.modelo.Partida;

public class CasaPrisao extends Casa {

    public CasaPrisao() {
        super("Prisão");
    }

    // Aplica a penalidade de perder o próximo turno.
    @Override
    public void executarAcao(Jogador jogador, Partida partida) {
        jogador.aplicarPenalidade();
    }
}
