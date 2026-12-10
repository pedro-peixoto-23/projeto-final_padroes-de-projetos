package monopoly.carta;

import monopoly.modelo.Jogador;
import monopoly.modelo.Partida;

public class CartaRecompensa implements Carta {

    private final String descricao;
    private final int valor;

    public CartaRecompensa(String descricao, int valor) {
        this.descricao = descricao;
        this.valor = valor;
    }

    @Override
    public String getDescricao() {
        return descricao;
    }

    // Adiciona o valor da recompensa ao saldo do jogador.
    @Override
    public void executar(Jogador jogador, Partida partida) {
        jogador.receber(valor);
    }
}
