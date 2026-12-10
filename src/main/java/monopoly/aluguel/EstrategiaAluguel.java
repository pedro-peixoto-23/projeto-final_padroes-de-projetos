package monopoly.aluguel;

import monopoly.casa.Propriedade;

public interface EstrategiaAluguel {

    // Calcula e retorna o valor do aluguel da propriedade.
    int calcular(Propriedade propriedade);
}
