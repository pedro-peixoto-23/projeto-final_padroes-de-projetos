package monopoly;

import monopoly.aluguel.AluguelComMelhoria;
import monopoly.aluguel.AluguelFixo;
import monopoly.carta.Carta;
import monopoly.carta.CartaPenalidade;
import monopoly.carta.CartaRecompensa;
import monopoly.casa.CasaImposto;
import monopoly.casa.CasaPrisao;
import monopoly.casa.Propriedade;
import monopoly.modelo.Dados;
import monopoly.modelo.Jogador;
import monopoly.modelo.Negociacao;
import monopoly.modelo.Partida;
import monopoly.modelo.Tabuleiro;
import monopoly.modelo.TipoPropriedade;
import monopoly.ui.Terminal;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MonopolyTest {

    @Test
    void testarSaldo() {
        Jogador jogador = new Jogador("João", "Carro", 1500);

        jogador.receber(200);
        jogador.pagar(100);

        assertEquals(1600, jogador.getSaldo());
    }

    @Test
    void testarMovimentacao() {
        Jogador jogador = new Jogador("João", "Carro", 1500);
        Tabuleiro tabuleiro = Tabuleiro.criarPadrao();

        jogador.alterarPosicao(10);
        int voltas = tabuleiro.movimentar(jogador, 5);

        assertEquals(3, jogador.getPosicao());
        assertEquals(1, voltas);
    }

    @Test
    void testarCompraDePropriedade() {
        Jogador jogador = new Jogador("João", "Carro", 1500);
        Propriedade terreno = new Propriedade("Terreno A",
                TipoPropriedade.TERRENO, 200, 40, true, new AluguelComMelhoria());

        boolean comprou = terreno.comprar(jogador);

        assertTrue(comprou);
        assertEquals(1300, jogador.getSaldo());
        assertEquals(jogador, terreno.getProprietario());
    }

    @Test
    void testarCompraSemSaldo() {
        Jogador jogador = new Jogador("João", "Carro", 50);
        Propriedade terreno = new Propriedade("Terreno A",
                TipoPropriedade.TERRENO, 200, 40, true, new AluguelComMelhoria());

        boolean comprou = terreno.comprar(jogador);

        assertFalse(comprou);
        assertEquals(50, jogador.getSaldo());
        assertTrue(terreno.estaDisponivel());
    }

    // Strategy: comércio possui aluguel fixo.
    @Test
    void testarAluguelFixo() {
        Propriedade comercio = new Propriedade("Comércio",
                TipoPropriedade.COMERCIO, 350, 70, false, new AluguelFixo());

        assertEquals(70, comercio.calcularAluguel());
    }

    // Strategy: o aluguel do terreno dobra após a melhoria.
    @Test
    void testarAluguelComMelhoria() {
        Jogador jogador = new Jogador("João", "Carro", 1500);
        Propriedade terreno = new Propriedade("Terreno A",
                TipoPropriedade.TERRENO, 200, 40, true, new AluguelComMelhoria());
        terreno.comprar(jogador);

        assertEquals(40, terreno.calcularAluguel());

        terreno.melhorar(jogador);

        assertEquals(80, terreno.calcularAluguel());
        assertEquals(1200, jogador.getSaldo());
    }

    @Test
    void testarPagamentoDeAluguel() {
        Jogador dono = new Jogador("João", "Carro", 1500);
        Jogador visitante = new Jogador("Pedro", "Navio", 1500);
        Propriedade terreno = new Propriedade("Terreno A",
                TipoPropriedade.TERRENO, 200, 40, true, new AluguelComMelhoria());
        terreno.comprar(dono);

        Tabuleiro tabuleiro = new Tabuleiro(List.of(terreno));
        Partida partida = new Partida(List.of(dono, visitante),
                tabuleiro, new Dados(), new Terminal());

        terreno.executarAcao(visitante, partida);

        assertEquals(1460, visitante.getSaldo());
        assertEquals(1340, dono.getSaldo());
    }

    // Command: executamos cartas conhecidas, sem depender do sorteio.
    @Test
    void testarCartas() {
        Jogador jogador = new Jogador("João", "Carro", 1500);
        Jogador adversario = new Jogador("Pedro", "Navio", 1500);
        Partida partida = new Partida(List.of(jogador, adversario),
                Tabuleiro.criarPadrao(), new Dados(), new Terminal());

        Carta recompensa = new CartaRecompensa("Prêmio", 100);
        Carta penalidade = new CartaPenalidade("Multa", 50);

        recompensa.executar(jogador, partida);
        assertEquals(1600, jogador.getSaldo());

        penalidade.executar(jogador, partida);
        assertEquals(1550, jogador.getSaldo());
    }

    @Test
    void testarNegociacaoAceita() {
        Jogador vendedor = new Jogador("João", "Carro", 1500);
        Jogador comprador = new Jogador("Pedro", "Navio", 1500);
        Propriedade terreno = new Propriedade("Terreno A",
                TipoPropriedade.TERRENO, 200, 40, true, new AluguelComMelhoria());
        terreno.comprar(vendedor);

        Negociacao negociacao = new Negociacao(comprador, vendedor, terreno, 300);
        boolean vendeu = negociacao.executar(true, true);

        assertTrue(vendeu);
        assertEquals(comprador, terreno.getProprietario());
        assertEquals(1600, vendedor.getSaldo());
        assertEquals(1200, comprador.getSaldo());
    }

    @Test
    void testarNegociacaoRecusada() {
        Jogador vendedor = new Jogador("João", "Carro", 1500);
        Jogador comprador = new Jogador("Pedro", "Navio", 1500);
        Propriedade terreno = new Propriedade("Terreno A",
                TipoPropriedade.TERRENO, 200, 40, true, new AluguelComMelhoria());
        terreno.comprar(vendedor);

        Negociacao negociacao = new Negociacao(comprador, vendedor, terreno, 300);
        boolean vendeu = negociacao.executar(false, true);

        assertFalse(vendeu);
        assertEquals(vendedor, terreno.getProprietario());
        assertEquals(1300, vendedor.getSaldo());
        assertEquals(1500, comprador.getSaldo());
    }

    @Test
    void testarVendaAoBanco() {
        Jogador jogador = new Jogador("João", "Carro", 1500);
        Propriedade terreno = new Propriedade("Terreno A",
                TipoPropriedade.TERRENO, 200, 40, true, new AluguelComMelhoria());
        terreno.comprar(jogador);

        terreno.venderAoBanco(jogador);

        assertEquals(1400, jogador.getSaldo());
        assertTrue(terreno.estaDisponivel());
    }

    @Test
    void testarPrisao() {
        Jogador jogador = new Jogador("João", "Carro", 1500);
        Jogador adversario = new Jogador("Pedro", "Navio", 1500);
        Partida partida = new Partida(List.of(jogador, adversario),
                Tabuleiro.criarPadrao(), new Dados(), new Terminal());
        CasaPrisao prisao = new CasaPrisao();

        prisao.executarAcao(jogador, partida);

        assertTrue(jogador.devePerderTurno());

        partida.executarTurno();

        assertFalse(jogador.devePerderTurno());
        assertEquals(0, jogador.getPosicao());
    }

    @Test
    void testarFalenciaEEncerramento() {
        Jogador jogador = new Jogador("João", "Carro", 50);
        Jogador adversario = new Jogador("Pedro", "Navio", 1500);
        Partida partida = new Partida(List.of(jogador, adversario),
                Tabuleiro.criarPadrao(), new Dados(), new Terminal());
        CasaImposto imposto = new CasaImposto(100);

        // João não tem dinheiro suficiente nem propriedades para vender.
        imposto.executarAcao(jogador, partida);

        assertEquals(0, jogador.getSaldo());
        assertTrue(jogador.isFalido());
        assertTrue(partida.estaEncerrada());
        assertEquals(adversario, partida.determinarVencedor());
    }

    @Test
    void testarVencedorPorPatrimonio() {
        Jogador jogador = new Jogador("João", "Carro", 1500);
        Jogador adversario = new Jogador("Pedro", "Navio", 1400);
        Propriedade terreno = new Propriedade("Terreno A",
                TipoPropriedade.TERRENO, 200, 40, true, new AluguelComMelhoria());
        terreno.comprar(jogador);

        Tabuleiro tabuleiro = new Tabuleiro(List.of(terreno));
        Partida partida = new Partida(List.of(jogador, adversario),
                tabuleiro, new Dados(), new Terminal());

        assertEquals(1300, jogador.getSaldo());
        assertEquals(1500, partida.calcularPatrimonio(jogador));
        assertEquals(jogador, partida.determinarVencedor());
    }
}
