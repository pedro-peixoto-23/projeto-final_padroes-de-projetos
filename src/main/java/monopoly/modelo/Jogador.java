package monopoly.modelo;

public class Jogador {

    private final String nome;
    private final String personagem;
    private int saldo;
    private int posicao;
    private boolean falido;
    private int turnosDePenalidade;

    public Jogador(String nome, String personagem, int saldoInicial) {
        this.nome = nome;
        this.personagem = personagem;
        this.saldo = saldoInicial;
        this.posicao = 0;
        this.falido = false;
        this.turnosDePenalidade = 0;
    }

    public String getNome() {
        return nome;
    }

    public String getPersonagem() {
        return personagem;
    }

    public int getSaldo() {
        return saldo;
    }

    public int getPosicao() {
        return posicao;
    }

    public boolean isFalido() {
        return falido;
    }

    public boolean receber(int valor) {
        if (valor < 0) {
            return false;
        }

        saldo += valor;
        return true;
    }

    public boolean possuiSaldoSuficiente(int valor) {
        return valor >= 0 && saldo >= valor;
    }

    public boolean pagar(int valor) {
        if (!possuiSaldoSuficiente(valor)) {
            return false;
        }

        saldo -= valor;
        return true;
    }

    public void alterarPosicao(int posicao) {
        this.posicao = posicao;
    }

    public void declararFalencia() {
        falido = true;
    }

    public void aplicarPenalidade() {
        turnosDePenalidade = 1;
    }

    public boolean devePerderTurno() {
        return turnosDePenalidade > 0;
    }

    public void consumirPenalidade() {
        if (devePerderTurno()) {
            turnosDePenalidade--;
        }
    }
}
