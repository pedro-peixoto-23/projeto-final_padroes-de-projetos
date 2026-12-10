package monopoly.ui;

import java.util.List;

public interface InterfaceJogo {

    void exibirMensagem(String mensagem);

    boolean confirmar(String mensagem);

    int lerInteiro(String mensagem);

    // Solicita uma escolha e retorna o número da opção ou 0 para cancelar.
    int escolherOpcao(String mensagem, List<String> opcoes);

    String lerTexto(String mensagem);
}
