package monopoly.modelo;

import monopoly.casa.Casa;
import monopoly.casa.Propriedade;
import monopoly.servico.ServicoFinanceiro;
import monopoly.ui.InterfaceJogo;

import java.util.ArrayList;
import java.util.List;

public class Partida {

    private static final int RECOMPENSA_VOLTA = 200;
    private static final int LIMITE_RODADAS = 20;

    private final List<Jogador> jogadores;
    private final Tabuleiro tabuleiro;
    private final Dados dados;
    private final InterfaceJogo interfaceJogo;
    private final ServicoFinanceiro servicoFinanceiro;

    private int indiceJogadorAtual;
    private int rodadaAtual;

    public Partida(List<Jogador> jogadores, Tabuleiro tabuleiro,
                   Dados dados, InterfaceJogo interfaceJogo) {
        this.jogadores = List.copyOf(jogadores);
        this.tabuleiro = tabuleiro;
        this.dados = dados;
        this.interfaceJogo = interfaceJogo;
        this.servicoFinanceiro = new ServicoFinanceiro(tabuleiro, interfaceJogo);
        this.indiceJogadorAtual = 0;
        this.rodadaAtual = 1;
    }

    public void iniciar() {
        while (!estaEncerrada()) {
            executarTurno();

            if (!estaEncerrada()) {
                avancarTurno();
            }
        }

        exibirResultado();
    }

    public Jogador getJogadorAtual() {
        return jogadores.get(indiceJogadorAtual);
    }

    public int getRodadaAtual() {
        return rodadaAtual;
    }

    public List<Jogador> getJogadoresAtivos() {
        List<Jogador> ativos = new ArrayList<>();

        for (Jogador jogador : jogadores) {
            if (!jogador.isFalido()) {
                ativos.add(jogador);
            }
        }

        return ativos;
    }

    public void executarTurno() {
        Jogador jogador = getJogadorAtual();

        if (jogador.isFalido()) {
            return;
        }

        if (jogador.devePerderTurno()) {
            exibirMensagem(
                    jogador.getNome() + " perdeu o turno devido à penalidade da prisão."
            );

            jogador.consumirPenalidade();
            return;
        }

        List<String> opcoes = List.of(
                "Lançar dados",
                "Consultar tabuleiro",
                "Consultar minhas propriedades",
                "Melhorar propriedade",
                "Negociar propriedade"
        );

        while (true) {
            exibirInformacoesTurno(jogador);

            int escolha = interfaceJogo.escolherOpcao(
                    "Escolha uma ação:",
                    opcoes
            );

            switch (escolha) {
                case 1:
                    realizarJogada(jogador);
                    return;

                case 2:
                    exibirTabuleiro();
                    break;

                case 3:
                    exibirPropriedades(jogador);
                    break;

                case 4:
                    melhorarPropriedade(jogador);
                    break;

                case 5:
                    tentarNegociacao(jogador);
                    break;

                case 0:
                    exibirMensagem("Lance os dados para concluir seu turno.");
                    break;
            }
        }
    }

    // Lança os dados, movimenta o jogador, concede recompensas e executa a ação da casa.
    public void realizarJogada(Jogador jogador) {
        int[] resultado = dados.lancar();

        int passos = resultado[0] + resultado[1];

        exibirMensagem("\nDado 1: " + resultado[0]);
        exibirMensagem("Dado 2: " + resultado[1]);
        exibirMensagem("Total de passos: " + passos);

        int voltas = tabuleiro.movimentar(jogador, passos);

        if (voltas > 0) {
            int recompensa = voltas * RECOMPENSA_VOLTA;

            jogador.receber(recompensa);

            exibirMensagem("Recompensa por completar volta: R$ " + recompensa);
        }

        Casa casa = tabuleiro.getCasa(jogador.getPosicao());

        exibirMensagem("Nova posição: " + jogador.getPosicao()
                + " - " + casa.getNome());

        casa.executarAcao(jogador, this);

        exibirMensagem("Saldo final: R$ " + jogador.getSaldo());
        exibirMensagem("Turno encerrado.");
    }

    public void exibirMensagem(String mensagem) {
        interfaceJogo.exibirMensagem(mensagem);
    }

    // Oferece a compra de uma propriedade disponível ao jogador.
    public void oferecerCompra(Jogador jogador, Propriedade propriedade) {
        if (!jogador.possuiSaldoSuficiente(propriedade.getValorAquisicao())) {
            interfaceJogo.exibirMensagem("Saldo insuficiente para comprar a propriedade.");
            return;
        }

        String mensagem = jogador.getNome() + ", deseja comprar "
                + propriedade.getNome() + " por R$ "
                + propriedade.getValorAquisicao() + "?";

        if (interfaceJogo.confirmar(mensagem)) {
            if (propriedade.comprar(jogador)) {
                interfaceJogo.exibirMensagem("Propriedade adquirida com sucesso!");
            }
        }
    }

    // Solicita os dados de uma negociação e retorna true se ela for concluída.
    public boolean tentarNegociacao(Jogador vendedor) {
        if (vendedor.isFalido()) {
            return false;
        }

        List<Propriedade> propriedades =
                tabuleiro.getPropriedadesDoJogador(vendedor);

        if (propriedades.isEmpty()) {
            exibirMensagem("Você não possui propriedades para negociar.");
            return false;
        }

        List<Jogador> compradores = getJogadoresAtivos();

        compradores.remove(vendedor);

        if (compradores.isEmpty()) {
            exibirMensagem("Não existem jogadores disponíveis para negociar.");
            return false;
        }

        List<String> opcoesPropriedades = new ArrayList<>();

        for (Propriedade propriedade : propriedades) {
            opcoesPropriedades.add(propriedade.getNome());
        }

        int escolhaPropriedade = interfaceJogo.escolherOpcao(
                "Escolha a propriedade que deseja vender:",
                opcoesPropriedades
        );

        if (escolhaPropriedade == 0) {
            return false;
        }

        Propriedade propriedade = propriedades.get(escolhaPropriedade - 1);

        List<String> opcoesCompradores = new ArrayList<>();

        for (Jogador comprador : compradores) {
            opcoesCompradores.add(
                    comprador.getNome() + " - Saldo: R$ " + comprador.getSaldo()
            );
        }

        int escolhaComprador = interfaceJogo.escolherOpcao(
                "Escolha o comprador:",
                opcoesCompradores
        );

        if (escolhaComprador == 0) {
            return false;
        }

        Jogador comprador = compradores.get(escolhaComprador - 1);

        int valor = interfaceJogo.lerInteiro("Informe o valor da venda: ");

        return executarNegociacao(comprador, vendedor, propriedade, valor);
    }

    // Solicita o consentimento dos participantes e retorna true se a negociação ocorrer.
    public boolean executarNegociacao(Jogador comprador, Jogador vendedor,
                                      Propriedade propriedade, int valor) {
        Negociacao negociacao = new Negociacao(
                comprador,
                vendedor,
                propriedade,
                valor
        );

        if (!negociacao.ehValida()) {
            exibirMensagem("Negociação inválida.");
            return false;
        }

        boolean aceiteVendedor = interfaceJogo.confirmar(
                vendedor.getNome() + ", aceita vender "
                        + propriedade.getNome() + " por R$ " + valor + "?"
        );

        if (!aceiteVendedor) {
            exibirMensagem("Negociação recusada pelo vendedor.");
            return false;
        }

        boolean aceiteComprador = interfaceJogo.confirmar(
                comprador.getNome() + ", aceita comprar "
                        + propriedade.getNome() + " por R$ " + valor + "?"
        );

        if (!aceiteComprador) {
            exibirMensagem("Negociação recusada pelo comprador.");
            return false;
        }

        if (negociacao.executar(aceiteComprador, aceiteVendedor)) {
            exibirMensagem("Negociação realizada com sucesso!");
            return true;
        }

        exibirMensagem("Não foi possível concluir a negociação.");

        return false;
    }

    // Realiza uma cobrança destinada ao banco e retorna true se for quitada.
    public boolean cobrar(Jogador jogador, int valor) {
        return cobrar(jogador, null, valor);
    }

    // Delega a cobrança ao serviço financeiro e retorna true se for quitada.
    public boolean cobrar(Jogador devedor, Jogador credor, int valor) {
        return servicoFinanceiro.cobrar(devedor, credor, valor, this);
    }

    // Avança para o próximo jogador ativo e atualiza a rodada quando necessário.
    public void avancarTurno() {
        if (getJogadoresAtivos().isEmpty()) {
            return;
        }

        do {
            indiceJogadorAtual++;

            if (indiceJogadorAtual == jogadores.size()) {
                indiceJogadorAtual = 0;
                rodadaAtual++;
            }

        } while (getJogadorAtual().isFalido());
    }

    // Retorna true se restar no máximo um jogador ativo ou se o limite de rodadas for ultrapassado.
    public boolean estaEncerrada() {
        return getJogadoresAtivos().size() <= 1
                || rodadaAtual > LIMITE_RODADAS;
    }

    // Retorna o patrimônio total do jogador, considerando saldo, propriedades e melhorias.
    public int calcularPatrimonio(Jogador jogador) {
        int patrimonio = jogador.getSaldo();

        for (Propriedade propriedade : tabuleiro.getPropriedadesDoJogador(jogador)) {
            patrimonio += propriedade.getValorPatrimonial();
        }

        return patrimonio;
    }

    public Jogador determinarVencedor() {
        Jogador vencedor = null;
        int maiorPatrimonio = 0;

        for (Jogador jogador : getJogadoresAtivos()) {
            int patrimonio = calcularPatrimonio(jogador);

            if (vencedor == null
                    || patrimonio > maiorPatrimonio
                    || (patrimonio == maiorPatrimonio
                    && jogador.getSaldo() > vencedor.getSaldo())) {

                vencedor = jogador;
                maiorPatrimonio = patrimonio;
            }
        }

        return vencedor;
    }

    public void exibirResultado() {
        exibirMensagem("\n================================");
        exibirMensagem("         FIM DA PARTIDA");
        exibirMensagem("================================");

        if (getJogadoresAtivos().size() <= 1) {
            exibirMensagem("Motivo: encerramento por falência dos jogadores.");
        } else {
            exibirMensagem("Motivo: limite de rodadas atingido.");
        }

        exibirMensagem("Rodada de encerramento: "
                + Math.min(rodadaAtual, LIMITE_RODADAS));

        exibirMensagem("\nResumo dos jogadores:");

        for (Jogador jogador : jogadores) {
            exibirMensagem("\nJogador: " + jogador.getNome());
            exibirMensagem("Personagem: " + jogador.getPersonagem());
            exibirMensagem("Saldo: R$ " + jogador.getSaldo());

            exibirMensagem("Quantidade de propriedades: "
                    + tabuleiro.getPropriedadesDoJogador(jogador).size());

            exibirMensagem("Patrimônio total: R$ "
                    + calcularPatrimonio(jogador));

            if (jogador.isFalido()) {
                exibirMensagem("Situação: Falido");
            } else {
                exibirMensagem("Situação: Ativo");
            }
        }

        Jogador vencedor = determinarVencedor();

        exibirMensagem("\n================================");

        if (vencedor != null) {
            exibirMensagem("Vencedor: " + vencedor.getNome());
            exibirMensagem("Patrimônio: R$ " + calcularPatrimonio(vencedor));
        } else {
            exibirMensagem("A partida terminou sem vencedor.");
        }

        exibirMensagem("================================");
    }

    // Exibe a rodada, os dados do jogador e sua posição atual.
    private void exibirInformacoesTurno(Jogador jogador) {
        exibirMensagem("\n================================");
        exibirMensagem("RODADA " + rodadaAtual + " DE " + LIMITE_RODADAS);
        exibirMensagem("================================");

        exibirMensagem("Jogador: " + jogador.getNome());
        exibirMensagem("Personagem: " + jogador.getPersonagem());
        exibirMensagem("Saldo: R$ " + jogador.getSaldo());

        Casa casa = tabuleiro.getCasa(jogador.getPosicao());

        exibirMensagem("Posição: " + jogador.getPosicao()
                + " - " + casa.getNome());

        exibirMensagem("");
    }

    private void exibirTabuleiro() {
        exibirMensagem("\n========== TABULEIRO ==========");

        for (int i = 0; i < tabuleiro.getQuantidadeCasas(); i++) {
            Casa casa = tabuleiro.getCasa(i);

            if (casa instanceof Propriedade propriedade) {
                exibirMensagem(i + " - " + descreverPropriedade(propriedade));
            } else {
                exibirMensagem(i + " - " + casa.getNome());
            }
        }

        exibirMensagem("\nPosição dos jogadores:");

        for (Jogador jogador : getJogadoresAtivos()) {
            exibirMensagem(
                    jogador.getNome() + ": "
                            + jogador.getPosicao() + " - "
                            + tabuleiro.getCasa(jogador.getPosicao()).getNome()
            );
        }
    }

    // Retorna uma descrição com os valores, proprietário e melhoria da propriedade.
    private String descreverPropriedade(Propriedade propriedade) {
        String proprietario = "Disponível";

        if (!propriedade.estaDisponivel()) {
            proprietario = propriedade.getProprietario().getNome();
        }

        String melhoria = "Não";

        if (propriedade.possuiMelhoria()) {
            melhoria = "Sim";
        }

        return propriedade.getNome()
                + " | Aquisição: R$ " + propriedade.getValorAquisicao()
                + " | Aluguel: R$ " + propriedade.calcularAluguel()
                + " | Proprietário: " + proprietario
                + " | Melhoria: " + melhoria;
    }

    private void exibirPropriedades(Jogador jogador) {
        List<Propriedade> propriedades =
                tabuleiro.getPropriedadesDoJogador(jogador);

        exibirMensagem("\n========== MINHAS PROPRIEDADES ==========");

        if (propriedades.isEmpty()) {
            exibirMensagem("Você não possui propriedades.");
            return;
        }

        for (Propriedade propriedade : propriedades) {
            exibirMensagem(descreverPropriedade(propriedade));
        }

        exibirMensagem("\nPatrimônio total: R$ " + calcularPatrimonio(jogador));
    }

    private void melhorarPropriedade(Jogador jogador) {
        List<Propriedade> propriedades = new ArrayList<>();

        for (Propriedade propriedade : tabuleiro.getPropriedadesDoJogador(jogador)) {
            if (propriedade.permiteMelhoria() && !propriedade.possuiMelhoria()) {
                propriedades.add(propriedade);
            }
        }

        if (propriedades.isEmpty()) {
            exibirMensagem("Você não possui propriedades disponíveis para melhoria.");
            return;
        }

        List<String> opcoes = new ArrayList<>();

        for (Propriedade propriedade : propriedades) {
            opcoes.add(
                    propriedade.getNome() + " - Custo: R$ "
                            + Propriedade.CUSTO_MELHORIA
            );
        }

        int escolha = interfaceJogo.escolherOpcao(
                "Escolha a propriedade que deseja melhorar:",
                opcoes
        );

        if (escolha == 0) {
            return;
        }

        Propriedade propriedade = propriedades.get(escolha - 1);

        if (propriedade.melhorar(jogador)) {
            exibirMensagem("Melhoria realizada com sucesso!");
            exibirMensagem("Novo aluguel: R$ " + propriedade.calcularAluguel());
        } else {
            exibirMensagem("Não foi possível realizar a melhoria.");
        }
    }
}
