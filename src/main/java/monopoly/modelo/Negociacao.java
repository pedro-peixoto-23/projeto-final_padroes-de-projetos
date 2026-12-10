package monopoly.modelo;

import monopoly.casa.Propriedade;

public class Negociacao {

    private final Jogador comprador;
    private final Jogador vendedor;
    private final Propriedade propriedade;
    private final int valor;

    public Negociacao(Jogador comprador, Jogador vendedor,
                      Propriedade propriedade, int valor) {
        this.comprador = comprador;
        this.vendedor = vendedor;
        this.propriedade = propriedade;
        this.valor = valor;
    }

    // Retorna true se a negociação for válida.
    public boolean ehValida() {
        return comprador != vendedor
                && !comprador.isFalido()
                && !vendedor.isFalido()
                && propriedade.pertenceAo(vendedor)
                && valor > 0
                && comprador.possuiSaldoSuficiente(valor);
    }

    // Executa a negociação e retorna true se a transferência for concluída.
    public boolean executar(boolean aceiteComprador, boolean aceiteVendedor) {
        if (!aceiteComprador || !aceiteVendedor || !ehValida()) {
            return false;
        }

        if (!comprador.pagar(valor)) {
            return false;
        }

        if (!propriedade.transferirPara(comprador)) {
            comprador.receber(valor);
            return false;
        }

        vendedor.receber(valor);

        return true;
    }
}
