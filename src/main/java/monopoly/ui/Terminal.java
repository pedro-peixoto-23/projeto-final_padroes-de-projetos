package monopoly.ui;

import java.util.List;
import java.util.Scanner;

public class Terminal implements InterfaceJogo {

    private final Scanner scanner;

    public Terminal() {
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void exibirMensagem(String mensagem) {
        System.out.println(mensagem);
    }
    
    @Override
    public boolean confirmar(String mensagem) {
        while (true) {
            System.out.print(mensagem + " (S/N): ");

            String resposta = scanner.nextLine().trim();

            if (resposta.equalsIgnoreCase("S")) {
                return true;
            }

            if (resposta.equalsIgnoreCase("N")) {
                return false;
            }

            exibirMensagem("Opção inválida. Digite S ou N.");
        }
    }

    @Override
    public int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);

            String entrada = scanner.nextLine().trim();

            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                exibirMensagem("Valor inválido. Digite um número inteiro.");
            }
        }
    }

    @Override
    public int escolherOpcao(String mensagem, List<String> opcoes) {
        exibirMensagem(mensagem);

        for (int i = 0; i < opcoes.size(); i++) {
            exibirMensagem((i + 1) + " - " + opcoes.get(i));
        }

        exibirMensagem("0 - Cancelar");

        while (true) {
            int escolha = lerInteiro("Escolha uma opção: ");

            if (escolha >= 0 && escolha <= opcoes.size()) {
                return escolha;
            }

            exibirMensagem("Opção inválida. Tente novamente.");
        }
    }

    @Override
    public String lerTexto(String mensagem) {
        System.out.print(mensagem);

        return scanner.nextLine();
    }
}
