package monopoly.casa;

import monopoly.modelo.Jogador;
import monopoly.modelo.Partida;

public class CasaImposto extends Casa {

    private final int valorImposto;

    public CasaImposto(int valorImposto) {
        super("Impostos");
        this.valorImposto = valorImposto;
    }

    // Solicita a cobrança obrigatória do imposto.
    @Override
    public void executarAcao(Jogador jogador, Partida partida) {
        partida.cobrar(jogador, valorImposto);
    }
}
