package monopoly.carta;

import monopoly.modelo.Jogador;
import monopoly.modelo.Partida;

public interface Carta {

    String getDescricao();

    // Executa o efeito da carta sobre o jogador.
    void executar(Jogador jogador, Partida partida);
}
