package monopoly.aluguel;

import monopoly.casa.Propriedade;

public class AluguelComMelhoria implements EstrategiaAluguel {

    // Retorna o aluguel base ou seu dobro caso a propriedade possua melhoria.
    @Override
    public int calcular(Propriedade propriedade) {
        if (propriedade.possuiMelhoria()) {
            return propriedade.getAluguelBase() * 2;
        }

        return propriedade.getAluguelBase();
    }
}
