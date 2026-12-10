package monopoly.servico;

import monopoly.casa.Propriedade;
import monopoly.modelo.Jogador;
import monopoly.modelo.Partida;
import monopoly.modelo.Tabuleiro;
import monopoly.ui.InterfaceJogo;

import java.util.ArrayList;
import java.util.List;

public class ServicoFinanceiro {

    private final Tabuleiro tabuleiro;
    private final InterfaceJogo interfaceJogo;

    public ServicoFinanceiro(Tabuleiro tabuleiro, InterfaceJogo interfaceJogo) {
        this.tabuleiro = tabuleiro;
        this.interfaceJogo = interfaceJogo;
    }

    // Realiza uma cobrança obrigatória e retorna true se a dívida for quitada.
    public boolean cobrar(Jogador devedor, Jogador credor,
                          int valor, Partida partida) {
        if (valor < 0 || devedor.isFalido()) {
            return false;
        }

        if (!devedor.possuiSaldoSuficiente(valor)) {
            interfaceJogo.exibirMensagem(
                    devedor.getNome() + " não possui saldo suficiente."
            );

            levantarRecursos(devedor, valor, partida);
        }

        int valorPago = Math.min(devedor.getSaldo(), valor);

        devedor.pagar(valorPago);

        if (credor != null) {
            credor.receber(valorPago);
        }

        if (valorPago == valor) {
            interfaceJogo.exibirMensagem(
                    "Pagamento de R$ " + valor + " realizado por "
                            + devedor.getNome() + "."
            );

            return true;
        }

        devedor.declararFalencia();

        interfaceJogo.exibirMensagem(
                devedor.getNome() + " não conseguiu quitar a dívida e declarou falência."
        );

        return false;
    }

    // Permite negociar ou vender propriedades até obter o saldo necessário.
    private void levantarRecursos(Jogador devedor, int valor, Partida partida) {
        while (!devedor.possuiSaldoSuficiente(valor)) {
            List<Propriedade> propriedades =
                    tabuleiro.getPropriedadesDoJogador(devedor);

            if (propriedades.isEmpty()) {
                return;
            }

            interfaceJogo.exibirMensagem(
                    "Valor da dívida: R$ " + valor
            );

            interfaceJogo.exibirMensagem(
                    "Saldo atual: R$ " + devedor.getSaldo()
            );

            interfaceJogo.exibirMensagem(
                    "Valor restante: R$ " + (valor - devedor.getSaldo())
            );

            List<String> opcoes = new ArrayList<>();

            opcoes.add("Negociar uma propriedade com outro jogador");

            for (Propriedade propriedade : propriedades) {
                opcoes.add(
                        "Vender " + propriedade.getNome() + " ao banco por R$ "
                                + propriedade.getValorVendaAoBanco()
                );
            }

            int escolha = interfaceJogo.escolherOpcao(
                    "Escolha como levantar recursos.\n"
                            + "A opção 0 cancela a escolha manual e inicia a venda automática.",
                    opcoes
            );

            if (escolha == 0) {
                venderPropriedadesAoBanco(devedor, valor);
                return;
            }

            if (escolha == 1) {
                partida.tentarNegociacao(devedor);
            } else {
                Propriedade propriedade = propriedades.get(escolha - 2);

                if (propriedade.venderAoBanco(devedor)) {
                    interfaceJogo.exibirMensagem(
                            propriedade.getNome() + " foi vendida ao banco."
                    );
                }
            }
        }
    }

    // Vende propriedades ao banco até quitar a necessidade de recursos ou esgotar os bens.
    private void venderPropriedadesAoBanco(Jogador devedor, int valor) {
        List<Propriedade> propriedades =
                tabuleiro.getPropriedadesDoJogador(devedor);

        for (Propriedade propriedade : propriedades) {
            if (devedor.possuiSaldoSuficiente(valor)) {
                return;
            }

            if (propriedade.venderAoBanco(devedor)) {
                interfaceJogo.exibirMensagem(
                        propriedade.getNome() + " foi vendida ao banco."
                );
            }
        }
    }
}
