
package monopoly;

import monopoly.modelo.Dados;
import monopoly.modelo.Jogador;
import monopoly.modelo.Partida;
import monopoly.modelo.Tabuleiro;
import monopoly.ui.InterfaceJogo;
import monopoly.ui.Terminal;

import java.util.ArrayList;
import java.util.List;

public class Main {

    private static final int SALDO_INICIAL = 1500;
    private static final int MINIMO_JOGADORES = 2;

    // Inicializa o jogo, cadastra os participantes e executa a partida.
    public static void main(String[] args) {
        InterfaceJogo interfaceJogo = new Terminal();

        interfaceJogo.exibirMensagem("================================");
        interfaceJogo.exibirMensagem("      BEM-VINDO AO MONOPOLY");
        interfaceJogo.exibirMensagem("================================");

        List<Jogador> jogadores = cadastrarJogadores(interfaceJogo);

        Tabuleiro tabuleiro = Tabuleiro.criarPadrao();

        Dados dados = new Dados();

        Partida partida = new Partida(
                jogadores,
                tabuleiro,
                dados,
                interfaceJogo
        );

        interfaceJogo.exibirMensagem("\nJogadores cadastrados com sucesso!");
        interfaceJogo.exibirMensagem("A partida vai começar.");

        partida.iniciar();
    }

    // Cadastra os jogadores e retorna a lista na ordem de cadastro.
    static List<Jogador> cadastrarJogadores(InterfaceJogo interfaceJogo) {
        List<String> personagensDisponiveis = new ArrayList<>(List.of(
                "Carro",
                "Navio",
                "Chapéu",
                "Cachorro",
                "Trem",
                "Avião"
        ));

        int quantidade = lerQuantidadeJogadores(
                interfaceJogo,
                personagensDisponiveis.size()
        );

        List<Jogador> jogadores = new ArrayList<>();

        for (int i = 0; i < quantidade; i++) {
            interfaceJogo.exibirMensagem("\nCADASTRO DO JOGADOR " + (i + 1));

            String nome = lerNomeJogador(interfaceJogo);

            int escolha;

            do {
                escolha = interfaceJogo.escolherOpcao(
                        "Escolha seu personagem:",
                        personagensDisponiveis
                );

                if (escolha == 0) {
                    interfaceJogo.exibirMensagem(
                            "Você precisa escolher um personagem."
                    );
                }

            } while (escolha == 0);

            String personagem = personagensDisponiveis.remove(escolha - 1);

            Jogador jogador = new Jogador(
                    nome,
                    personagem,
                    SALDO_INICIAL
            );

            jogadores.add(jogador);
        }

        return jogadores;
    }

    // Solicita e retorna uma quantidade válida de jogadores.
    private static int lerQuantidadeJogadores(InterfaceJogo interfaceJogo,
                                              int maximoJogadores) {
        while (true) {
            int quantidade = interfaceJogo.lerInteiro(
                    "Informe a quantidade de jogadores ("
                            + MINIMO_JOGADORES + " a " + maximoJogadores + "): "
            );

            if (quantidade >= MINIMO_JOGADORES
                    && quantidade <= maximoJogadores) {
                return quantidade;
            }

            interfaceJogo.exibirMensagem("Quantidade de jogadores inválida.");
        }
    }

    // Solicita e retorna um nome de jogador que não esteja vazio.
    private static String lerNomeJogador(InterfaceJogo interfaceJogo) {
        while (true) {
            String nome = interfaceJogo.lerTexto("Nome: ").trim();

            if (!nome.isEmpty()) {
                return nome;
            }

            interfaceJogo.exibirMensagem("O nome não pode estar vazio.");
        }
    }
}
