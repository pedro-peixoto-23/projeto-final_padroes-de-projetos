package monopoly.aluguel;

import monopoly.casa.Propriedade;

public class AluguelFixo implements EstrategiaAluguel {

    // Retorna o valor base do aluguel da propriedade.
    @Override
    public int calcular(Propriedade propriedade) {
        return propriedade.getAluguelBase();
    }
}
