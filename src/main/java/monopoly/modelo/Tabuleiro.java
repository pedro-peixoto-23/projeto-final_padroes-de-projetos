
package monopoly.modelo;

import monopoly.aluguel.AluguelComMelhoria;
import monopoly.aluguel.AluguelFixo;
import monopoly.carta.Carta;
import monopoly.carta.CartaRecompensa;
import monopoly.carta.CartaPenalidade;
import monopoly.casa.Casa;
import monopoly.casa.CasaInicio;
import monopoly.casa.CasaDescanso;
import monopoly.casa.CasaImposto;
import monopoly.casa.CasaPrisao;
import monopoly.casa.CasaSorteReves;
import monopoly.casa.Propriedade;

import java.util.ArrayList;
import java.util.List;

public class Tabuleiro {

    private final List<Casa> casas;

    public Tabuleiro(List<Casa> casas) {
        this.casas = List.copyOf(casas);
    }

    public Casa getCasa(int posicao) {
        return casas.get(posicao);
    }

    public List<Casa> getCasas() {
        return casas;
    }

    public int getQuantidadeCasas() {
        return casas.size();
    }

    // Movimenta o jogador e retorna a quantidade de voltas completadas.
    public int movimentar(Jogador jogador, int passos) {
        int deslocamento = jogador.getPosicao() + passos;

        int voltas = deslocamento / casas.size();
        int novaPosicao = deslocamento % casas.size();

        jogador.alterarPosicao(novaPosicao);

        return voltas;
    }

    // Retorna uma lista contendo todas as propriedades do tabuleiro.
    public List<Propriedade> getPropriedades() {
        List<Propriedade> propriedades = new ArrayList<>();

        for (Casa casa : casas) {
            if (casa instanceof Propriedade) {
                Propriedade propriedade = (Propriedade) casa;
                propriedades.add(propriedade);
            }
        }

        return propriedades;
    }

    // Retorna uma lista contendo as propriedades pertencentes ao jogador informado.
    public List<Propriedade> getPropriedadesDoJogador(Jogador jogador) {
        List<Propriedade> propriedades = new ArrayList<>();

        for (Propriedade propriedade : getPropriedades()) {
            if (propriedade.pertenceAo(jogador)) {
                propriedades.add(propriedade);
            }
        }

        return propriedades;
    }

    // Cria e retorna o tabuleiro padrão com suas 12 casas e cartas.
    public static Tabuleiro criarPadrao() {
        List<Carta> cartas = List.of(
                new CartaRecompensa("Você recebeu uma herança de R$ 150.", 150),
                new CartaRecompensa("Você ganhou um prêmio de R$ 100.", 100),
                new CartaPenalidade("Pague R$ 100 de despesas médicas.", 100),
                new CartaPenalidade("Você recebeu uma multa de R$ 50.", 50)
        );

        List<Casa> casas = List.of(
                new CasaInicio(),

                new Propriedade(
                        "Terreno A",
                        TipoPropriedade.TERRENO,
                        200,
                        40,
                        true,
                        new AluguelComMelhoria()
                ),

                new CasaSorteReves(cartas),

                new Propriedade(
                        "Bairro A",
                        TipoPropriedade.BAIRRO,
                        300,
                        60,
                        true,
                        new AluguelComMelhoria()
                ),

                new CasaImposto(100),

                new Propriedade(
                        "Comércio",
                        TipoPropriedade.COMERCIO,
                        350,
                        70,
                        false,
                        new AluguelFixo()
                ),

                new CasaDescanso(),

                new Propriedade(
                        "Empresa",
                        TipoPropriedade.EMPRESA,
                        400,
                        80,
                        false,
                        new AluguelFixo()
                ),

                new Propriedade(
                        "Terreno B",
                        TipoPropriedade.TERRENO,
                        250,
                        50,
                        true,
                        new AluguelComMelhoria()
                ),

                new CasaPrisao(),

                new CasaSorteReves(cartas),

                new Propriedade(
                        "Bairro B",
                        TipoPropriedade.BAIRRO,
                        300,
                        60,
                        true,
                        new AluguelComMelhoria()
                )
        );

        return new Tabuleiro(casas);
    }
}
