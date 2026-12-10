# Monopoly

Jogo inspirado no Monopoly, desenvolvido em Java para a disciplina de Padrões de Projetos, utilizando os padrões Strategy e Command.

## 1. Regras gerais

- A partida pode ter de 2 a 6 jogadores, com personagens diferentes. Todos começam na casa inicial com R$ 1500 e jogam na ordem de cadastro.
- A movimentação é definida por dois dados. A cada volta completa, o jogador recebe R$ 200.
- O jogador pode comprar propriedades disponíveis e deve pagar aluguel ao parar em uma propriedade de outro jogador.
- Terrenos e bairros permitem uma melhoria de R$ 100, que dobra o aluguel. Comércio e empresa possuem aluguel fixo.
- Os jogadores podem negociar propriedades se ambos concordarem e o comprador tiver saldo suficiente.
- Para pagar dívidas, o jogador pode negociar propriedades ou vendê-las ao banco por metade do preço original. Se não conseguir pagar, será declarado falido.
- A partida termina após 20 rodadas ou quando resta apenas um jogador ativo.
- Vence quem tiver o maior patrimônio entre os jogadores ativos (saldo, propriedades e melhorias). Em caso de empate, considera-se o maior saldo e, depois, a ordem de cadastro.

### Casas especiais

| Casa | Ação |
| --- | --- |
| Início | Recompensa de R$ 200 por volta completa. |
| Sorte ou Revés | Sorteia uma carta de recompensa ou penalidade. |
| Impostos | Cobra R$ 100. |
| Prisão | Faz o jogador perder o próximo turno. |
| Descanso | Não produz nenhum efeito. |

## 2. Funcionalidades implementadas

Foram implementadas as seguintes funcionalidades:

- Cadastro de jogadores e escolha de personagens.
- Movimentação em um tabuleiro de 12 casas e controle de turnos.
- Compra, melhoria, venda e consulta de propriedades.
- Cálculo de aluguéis e negociação entre jogadores.
- Ações das casas especiais e das cartas de Sorte ou Revés.
- Pagamento de dívidas, falência e definição do vencedor.
- Testes automatizados das principais funcionalidades.

## 3. Organização do projeto

O código foi organizado em pacotes de acordo com suas responsabilidades:

- **modelo:** jogadores, tabuleiro, dados, partida e negociações.
- **casa:** propriedades e casas especiais do tabuleiro.
- **aluguel:** regras de cálculo do aluguel (Strategy).
- **carta:** ações das cartas de Sorte ou Revés (Command).
- **servico:** pagamentos, venda de propriedades e falência.
- **ui:** comunicação com o jogador pelo terminal.

A classe `Main` é responsável pelo cadastro dos jogadores e pelo início da partida.

Na classe `MonopolyTest`, foram implementados 14 testes automatizados com valores predefinidos para verificar as principais funcionalidades do jogo.

## 4. Padrões de projeto

### Strategy

O Strategy permite ter diferentes formas de realizar uma mesma operação.

No jogo, todas as propriedades precisam calcular o aluguel, mas nem todas usam a mesma regra. Um comércio possui aluguel fixo de 70 reais, enquanto um terreno com aluguel de 40 reais pode passar a cobrar 80 reais depois de uma melhoria.

O Strategy foi escolhido porque a operação é a mesma (calcular o aluguel), mas existem diferentes formas de realizar esse cálculo.

Para implementar esse padrão, foram utilizadas as seguintes classes e interface:

- `EstrategiaAluguel`: define o método de cálculo.
- `AluguelFixo`: retorna o aluguel base.
- `AluguelComMelhoria`: calcula o aluguel considerando a melhoria.
- `Propriedade`: recebe a estratégia e utiliza seu método de cálculo.

Na classe `Propriedade`, o cálculo é realizado da seguinte forma:

```java
public int calcularAluguel() {
    return estrategiaAluguel.calcular(this);
}
```

Dessa forma, a classe `Propriedade` não precisa conhecer todas as regras de cálculo do aluguel. Caso seja necessário adicionar uma nova regra, basta criar outra estratégia e utilizá-la na configuração do tabuleiro, sem alterar esse método.

### Command

O Command permite representar uma ação como um objeto que pode ser executado.

No jogo, as cartas de Sorte ou Revés possuem ações diferentes. Uma carta de prêmio pode adicionar 100 reais ao saldo do jogador, enquanto uma carta de multa pode cobrar 50 reais.

O Command foi escolhido porque cada carta representa uma ação que deve ser executada quando for sorteada, sem que a casa de Sorte ou Revés precise conhecer o funcionamento de cada carta.

Para implementar esse padrão, foram utilizadas as seguintes classes e interface:

- `Carta`: define os métodos das cartas.
- `CartaRecompensa`: adiciona dinheiro ao jogador.
- `CartaPenalidade`: solicita uma cobrança.
- `CasaSorteReves`: sorteia a carta e solicita sua execução.

Na classe `CasaSorteReves`, a ação da carta é executada da seguinte forma:

```java
carta.executar(jogador, partida);
```

Assim, cada tipo de carta possui sua própria implementação, permitindo adicionar cartas com novos efeitos sem alterar a lógica de sorteio da casa.

### Diferença entre Strategy e Command

| Strategy | Command |
| --- | --- |
| Define como realizar uma operação. | Representa qual ação deve ser executada. |
| Separa as formas de calcular o aluguel. | Separa os efeitos das cartas. |
| No jogo, retorna o valor do aluguel. | No jogo, adiciona ou cobra dinheiro. |

Os dois padrões utilizam interfaces e polimorfismo, mas resolvem problemas diferentes.

O Strategy foi utilizado nas propriedades porque existe uma mesma operação que pode ser realizada de formas diferentes. Já o Command foi utilizado nas cartas de Sorte ou Revés porque cada carta representa uma ação que precisa ser executada.

Com a utilização desses padrões, foi possível separar as responsabilidades das classes e facilitar a inclusão de novos comportamentos no jogo.

## 5. Como executar

Para executar o projeto, é necessário ter o Java 21 e o Maven.

Abra o projeto no IntelliJ IDEA, aguarde o carregamento das dependências do Maven e execute a classe `Main`.

Para executar os testes, basta abrir a classe `MonopolyTest` e selecionar a opção de execução dos testes no IntelliJ.