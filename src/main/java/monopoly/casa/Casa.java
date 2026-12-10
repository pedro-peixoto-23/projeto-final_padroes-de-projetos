package monopoly.casa;

import monopoly.modelo.Jogador;
import monopoly.modelo.Partida;

public abstract class Casa {

    private final String nome;

    public Casa(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    public abstract void executarAcao(Jogador jogador, Partida partida);
}
