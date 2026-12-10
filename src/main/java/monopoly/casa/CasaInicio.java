package monopoly.casa;

import monopoly.modelo.Jogador;
import monopoly.modelo.Partida;

public class CasaInicio extends Casa {

    public CasaInicio() {
        super("Início");
    }

    // Não realiza ações adicionais, pois a recompensa é concedida na movimentação.
    @Override
    public void executarAcao(Jogador jogador, Partida partida) {
    }
}
