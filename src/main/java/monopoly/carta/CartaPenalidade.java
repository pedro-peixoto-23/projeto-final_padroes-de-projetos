package monopoly.carta;

import monopoly.modelo.Jogador;
import monopoly.modelo.Partida;

public class CartaPenalidade implements Carta {

    private final String descricao;
    private final int valor;

    public CartaPenalidade(String descricao, int valor) {
        this.descricao = descricao;
        this.valor = valor;
    }

    @Override
    public String getDescricao() {
        return descricao;
    }

    // Solicita à partida a cobrança obrigatória da penalidade.
    @Override
    public void executar(Jogador jogador, Partida partida) {
        partida.cobrar(jogador, valor);
    }
}
