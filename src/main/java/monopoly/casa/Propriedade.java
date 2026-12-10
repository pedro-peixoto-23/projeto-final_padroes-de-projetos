package monopoly.casa;

import monopoly.aluguel.EstrategiaAluguel;
import monopoly.modelo.Jogador;
import monopoly.modelo.Partida;
import monopoly.modelo.TipoPropriedade;

public class Propriedade extends Casa {

    public static final int CUSTO_MELHORIA = 100;

    private final TipoPropriedade tipo;
    private final int valorAquisicao;
    private final int aluguelBase;
    private final boolean permiteMelhoria;
    private final EstrategiaAluguel estrategiaAluguel;

    private Jogador proprietario;
    private boolean possuiMelhoria;

    // Inicializa a propriedade sem proprietário e sem melhoria.
    public Propriedade(String nome, TipoPropriedade tipo, int valorAquisicao,
                       int aluguelBase, boolean permiteMelhoria,
                       EstrategiaAluguel estrategiaAluguel) {
        super(nome);
        this.tipo = tipo;
        this.valorAquisicao = valorAquisicao;
        this.aluguelBase = aluguelBase;
        this.permiteMelhoria = permiteMelhoria;
        this.estrategiaAluguel = estrategiaAluguel;
        this.proprietario = null;
        this.possuiMelhoria = false;
    }

    public TipoPropriedade getTipo() {
        return tipo;
    }

    public int getValorAquisicao() {
        return valorAquisicao;
    }

    public int getAluguelBase() {
        return aluguelBase;
    }

    public Jogador getProprietario() {
        return proprietario;
    }

    public boolean permiteMelhoria() {
        return permiteMelhoria;
    }

    public boolean possuiMelhoria() {
        return possuiMelhoria;
    }

    public boolean estaDisponivel() {
        return proprietario == null;
    }

    public boolean pertenceAo(Jogador jogador) {
        return proprietario != null && proprietario == jogador;
    }

    // Realiza a aquisição e retorna true se a compra for concluída.
    public boolean comprar(Jogador jogador) {
        if (!estaDisponivel() || jogador.isFalido()) {
            return false;
        }

        if (!jogador.pagar(valorAquisicao)) {
            return false;
        }

        proprietario = jogador;
        return true;
    }

    // Realiza a melhoria e retorna true se a operação for concluída.
    public boolean melhorar(Jogador jogador) {
        if (!pertenceAo(jogador) || jogador.isFalido()
                || !permiteMelhoria || possuiMelhoria) {
            return false;
        }

        if (!jogador.pagar(CUSTO_MELHORIA)) {
            return false;
        }

        possuiMelhoria = true;
        return true;
    }

    // Retorna o valor do aluguel calculado pela estratégia definida.
    public int calcularAluguel() {
        return estrategiaAluguel.calcular(this);
    }

    // Transfere a propriedade e retorna true se a operação for realizada.
    public boolean transferirPara(Jogador novoProprietario) {
        if (estaDisponivel() || novoProprietario == null
                || pertenceAo(novoProprietario)
                || proprietario.isFalido()
                || novoProprietario.isFalido()) {
            return false;
        }

        proprietario = novoProprietario;
        return true;
    }

    // Retorna 50% do valor original de aquisição da propriedade.
    public int getValorVendaAoBanco() {
        return valorAquisicao / 2;
    }

    // Vende a propriedade ao banco e retorna true se a operação for realizada.
    public boolean venderAoBanco(Jogador jogador) {
        if (!pertenceAo(jogador) || jogador.isFalido()) {
            return false;
        }

        jogador.receber(getValorVendaAoBanco());

        proprietario = null;
        possuiMelhoria = false;

        return true;
    }

    // Retorna o valor de aquisição somado ao investimento em melhoria, caso exista.
    public int getValorPatrimonial() {
        if (possuiMelhoria) {
            return valorAquisicao + CUSTO_MELHORIA;
        }

        return valorAquisicao;
    }

    // Oferece a compra ou cobra o aluguel conforme a situação da propriedade.
    @Override
    public void executarAcao(Jogador jogador, Partida partida) {
        if (estaDisponivel()) {
            partida.oferecerCompra(jogador, this);
        } else if (!pertenceAo(jogador)) {
            partida.cobrar(jogador, proprietario, calcularAluguel());
        }
    }
}
