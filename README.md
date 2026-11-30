# Relatório Técnico — Atividade Caixa Branca (Cenário 3: Processamento de Pedidos)

**Aluna:** Andresa Cristina Najarro de Campos

**Professor:** Daniel Ohata

## 1. Introdução e Identificação do Cenário
Este repositório contém a análise estática, modelagem de fluxo de controle, cálculo de complexidade ciclomática, refatoração e testes do código legado do **Cenário 3 (Processamento de Pedidos)**. Os dois métodos principais analisados são `calcularAcrescimo` e `processar`. O código original foi mantido intacto na pasta `original/`, e a versão corrigida encontra-se em `revisado/`.

## 2. Instruções de Execução
Para compilar e executar os testes do código revisado, certifique-se de ter o Java JDK instalado. No terminal, navegue até a pasta raiz do projeto e execute:

javac revisado/ProcessadorPedidosRevisado.java testes/TesteProcessador.java

java TesteProcessador

Nota: A saída esperada dos testes (evidências) encontra-se na pasta evidencias/.

## 3. Análise Estática
A inspeção detalhada do código original foi registrada na planilha PLANO_DE_TESTE.xlsx, na aba CAIXA BRANCO (ESTÁTICO). Os principais problemas encontrados foram:

Validação de entrada: Ausência de validação de null para as variáveis de entrada (gerando risco de NullPointerException).

Tratamento de exceções: Bloco catch (RuntimeException e) vazio, que engole falhas silenciosamente.

Falhas lógicas: O default do switch aceita formas de pagamento inválidas (ex: "PIX ") e calcula como se fosse zero.

Condições de borda: Falta de tratamento para números de parcelas inválidos (parcelas <= 0).

Estado global mutável: As variáveis ultimoTotal e aprovado podem reter resultados de chamadas anteriores.

## 4. Grafos de Fluxo de Controle
Abaixo estão os diagramas de fluxo de controle para os dois métodos principais.

Convenções adotadas: Os nós representam comandos ou decisões. As arestas representam o fluxo de execução. O bloco try/catch do método processar foi modelado de forma a representar o desvio de exceção para o nó do catch.

### 4.1 Método calcularAcrescimo

![Grafo calcularAcrescimo](diagramas/grafo_calcularAcrescimo.png)

### 4.2 Método processar

![Grafo processar](diagramas/grafo_processar.png)

Arestas Excepcionais Modeladas: No método processar, as arestas de exceção partem dos nós onde podem ocorrer NullPointerException (no acesso a precos.length e na chamada de calcularAcrescimo) em direção ao nó do catch. O bloco try/catch foi representado como um desvio do fluxo normal para o tratamento de erro.

## 5. Cálculo da Complexidade Ciclomática V(G)

Utilizando a fórmula V(G) = E - N + 2P (onde P=1 para um componente conectado).

### 5.1 Método calcularAcrescimo
N (Nós) = 11

E (Arestas) = 12

P (Componentes) = 1

V(G) = 12 - 11 + 2 = 3

### 5.2 Método processar
N (Nós) = 18

E (Arestas) = 25

P (Componentes) = 1

V(G) = 25 - 18 + 2 = 9

## 6. Caminhos Básicos Independentes
   
### 6.1 Para calcularAcrescimo (3 caminhos):
C1: Fluxo entra em "PIX" e retorna acréscimo = 0.

C2: Fluxo entra em "CREDITO", parcelas > 1 (Sim) e calcula subtotal * 0.08.

C3: Fluxo entra em "CREDITO", parcelas > 1 (Não) e calcula subtotal * 0.03.

### 6.2 Para processar (9 caminhos):

C1: Array de preços vazio. O for não executa. total = 0 (aprovado).

C2: Array com valores positivos, cliente normal (vip=false). Aprovado.

C3: Array com valores positivos, cliente VIP e subtotal > 100. Aplica desconto de 10%. Aprovado.

C4: Array com valores negativos (são ignorados no cálculo original).

C5: precos é null (Gera NPE e cai no catch).

C6: pagamento é null (Gera NPE dentro de calcularAcrescimo e cai no catch).

C7: Laço for executa zero vezes e vip=true, porém subtotal não é > 100.

C8: Exceção simulada dentro do bloco try antes do cálculo final.

C9: total < 0 (Caminho teórico estrutural, inalcançável com as regras atuais).

## 7. Matriz de Casos de Teste e Resultados

Os testes cobrem casos normais (T1, T6), limites (T2 e T3, onde a quantidade de parcelas muda o cálculo) e entradas inválidas/erros (T4, T5, T8, T9 e T10).

| ID | Método | Entrada | Resultado Esperado | Resultado Observado | Situação |
| :--- | :--- | :--- | :--- | :--- | :--- |
| T1 | calcularAcrescimo | "PIX", 100, 1 | 0.0 | 0.0 | Passou |
| T2 | calcularAcrescimo | "CREDITO", 100, 2 | 8.0 | 8.0 | Passou |
| T3 | calcularAcrescimo | "CREDITO", 100, 1 | 3.0 | 3.0 | Passou |
| T4 | calcularAcrescimo | null, 100, 1 | IllegalArgumentException | Exceção lançada | Passou |
| T5 | calcularAcrescimo | "BOLETO", 100, 1 | IllegalArgumentException | Exceção lançada | Passou |
| T6 | processar | [50, 30], "PIX", false, 1 | true | true | Passou |
| T7 | processar | [120], "PIX", true, 1 | true (com desconto) | true | Passou |
| T8 | processar | null, "PIX", false, 1 | IllegalArgumentException | Exceção lançada | Passou |
| T9 | processar | [50, -10], "PIX", false, 1 | IllegalArgumentException | Exceção lançada | Passou |
| T10 | processar | [], "PIX", false, 1 | IllegalArgumentException | Exceção lançada | Passou |

## 8. Correções Implementadas e Comparação Antes/Depois

| Aspecto | Código Original (`original/`) | Código Revisado (`revisado/`) | Impacto da Mudança |
| :--- | :--- | :--- | :--- |
| **Tratamento de Erros** | `catch` vazio engolia falhas silenciosamente. | Remoção do `try/catch` inútil. Exceções explícitas são lançadas. | Maior confiabilidade e transparência. |
| **Validação** | Sem validação de `null`, arrays vazios ou negativos. | Validação antecipada de todos os parâmetros de entrada. | Evita `NullPointerException` e cálculos errados. |
| **Regras de Negócio** | Formas de pagamento inválidas caíam no `default` e não cobravam nada. | O `default` lança exceção. Uso de `toUpperCase()` para evitar erros de digitação. | Segurança nas transações. |
| **Estado Global** | Se uma exceção ocorresse, o método `processar` retornava o `aprovado` da chamada anterior. | O estado é controlado de forma explícita em todos os fluxos de retorno. | Resultados corretos em chamadas sequenciais. |
| **Complexidade V(G)** | `calcularAcrescimo` V(G)=3 e `processar` V(G)=9. | `calcularAcrescimo` V(G)=4 e `processar` V(G)=5. | A complexidade foi distribuída, tornando o código mais fácil de manter e testar. |

### Justificativa das Alterações:
As alterações foram motivadas pela necessidade de tornar o código mais robusto, seguro e previsível. A remoção do bloco `catch` vazio foi essencial para evitar que falhas críticas passassem despercebidas, o que poderia resultar em cobranças incorretas sem qualquer rastreabilidade. A validação antecipada dos parâmetros de entrada (como `null` e valores negativos) impede que dados inválidos causem exceções não tratadas (`NullPointerException`), garantindo que o sistema falhe de forma controlada e clara. Por fim, a alteração no `default` do `switch` assegura que formas de pagamento inválidas não sejam silenciosamente tratadas como zero, prevenindo prejuízos financeiros e erros de digitação que afetariam a regra de negócio.

## 9. Limitações
Os testes foram implementados em um método main simples (sem uso de frameworks como JUnit), mas atendem ao requisito de reprodutibilidade.

O caminho C9 do método processar (total < 0) não pôde ser testado dinamicamente, pois as regras de negócio não permitem que o total seja negativo.

A versão revisada não utiliza conexão com banco de dados real, o que não se aplica a este cenário.

Caminhos difíceis de induzir e Test Doubles: O caminho C9 (onde total < 0) é inalcançável com as regras atuais, sendo apenas estrutural. Para testar caminhos de exceção que dependem de fatores externos (como falhas de conexão ou dados corrompidos), a estratégia adequada seria o uso de Test Doubles (Mocks e Stubs), simulando o comportamento de dependências externas para forçar a execução do bloco catch e validar o tratamento de erros.

## 10. Conclusão e Referências
A atividade permitiu aplicar técnicas de caixa branca para identificar falhas críticas em um código legado. A refatoração removeu vícios de programação (como o catch vazio) e adicionou validações robustas. O código final está mais seguro contra falhas, mais legível e com testes que comprovam sua eficácia.

Referências Bibliográficas:

PRESSMAN, R. S. Engenharia de Software: Uma Abordagem Profissional. 8ª ed. McGraw-Hill, 2016.

SOMMERVILLE, I. Engenharia de Software. 10ª ed. Pearson, 2019.
