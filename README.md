# Atividade Caixa Branca – Cenário 3 (Processamento de Pedidos)

**Aluno:** _Gabriel da Silva Puente_ — **Disciplina:** _UI/UX_

## 1. Introdução e cenário

Cenário 3: processamento de pedidos. A classe `ProcessadorPedidos` tem dois métodos principais:

- `calcularAcrescimo(pagamento, subtotal, parcelas)`: calcula o acréscimo da forma de pagamento (PIX sem acréscimo, crédito com 3% à vista ou 8% parcelado).
- `processar(precos, pagamento, vip, parcelas)`: soma os preços, aplica 10% de desconto para VIP com subtotal acima de 100 e chama `calcularAcrescimo`.

O grafo, o V(G) e os caminhos básicos foram calculados sobre o **código original**, antes das correções (item 3.1 do enunciado). O código original foi mantido em `original/`, e a versão corrigida está em `revisado/`.

Estrutura do repositório:

```
atividade-caixa-branca/
├── original/       ProcessadorPedidos.java (código-base)
├── revisado/       ProcessadorPedidos.java (código corrigido e comentado)
├── testes/         TesteOriginal.java e TesteRevisado.java
├── diagramas/      grafos (.mmd = arquivo-fonte, .png = imagem)
├── evidencias/     saída dos testes
├── PLANO_DE_TESTE.xlsx
└── README.md
```

Única alteração feita no código-base: a linha `package` do topo foi removida para o código compilar sem pacotes. A lógica não foi mexida.

## 2. Instruções de execução

Requer JDK instalado. Na raiz do repositório:

```
mkdir -p out/original out/revisado evidencias

# Código original + testes
javac -d out/original original/ProcessadorPedidos.java testes/TesteOriginal.java
java -cp out/original TesteOriginal > evidencias/saida_original.txt

# Código revisado + testes
javac -encoding UTF-8 -d out/revisado revisado/ProcessadorPedidos.java testes/TesteRevisado.java
java -cp out/revisado TesteRevisado > evidencias/saida_revisado.txt
```

As duas classes têm o mesmo nome, por isso cada versão é compilada em uma subpasta diferente de `out/` (que está no `.gitignore`).

Os testes são programas Java com `main`, sem JUnit. Cada teste imprime a entrada, o resultado esperado, o resultado obtido e a linha `Situacao: PASSOU` ou `FALHOU`.

## 3. Análise estática

A análise completa está na planilha **`PLANO_DE_TESTE.xlsx`**, aba **CAIXA BRANCA (ESTÁTICO)**. São 17 itens, com artefato (método e linha), correção, categoria, severidade com justificativa e risco. As linhas citadas se referem ao arquivo `original/ProcessadorPedidos.java`.

Principais ocorrências:

| Severidade | Ocorrência | Onde |
|---|---|---|
| Crítica | `catch (RuntimeException)` vazio: qualquer erro some sem registro | `processar` l.40-42 |
| Crítica | `return aprovado` devolve um atributo que nunca volta a `false`: depois de um pedido aprovado, uma chamada com erro ainda retorna `true` | `processar` l.3 e l.43 |
| Alta | Preço negativo é ignorado e o pedido é aprovado com total errado | `processar` l.28-30 |
| Alta | `precos == null` e `pagamento == null` geram `NullPointerException` engolida pelo `catch` | `processar` l.27; `calcularAcrescimo` l.7 |
| Alta | `default` do `switch` trata qualquer forma de pagamento desconhecida (ex.: `"BOLETO"`, `"pix"`) como acréscimo 0 | `calcularAcrescimo` l.18-19 |
| Média | `if (total >= 0)` é sempre verdadeiro; pedido vazio é aprovado; `parcelas <= 0` não é validado; `double` para dinheiro; responsabilidades misturadas | vários |
| Baixa | Números soltos (0.08, 0.03, 0.90, 100); regra VIP sem documentação | `calcularAcrescimo` l.13 e l.15; `processar` l.32-33 |

Segurança (SQL, credenciais, arquivos): **não se aplica** a este cenário, pois não há banco de dados, credenciais nem arquivos. Isso está registrado no item 17 da planilha.

## 4. Grafos de fluxo de controle

Convenções adotadas:

- Entrada e Saída são marcadores e **não** contam como nós.
- Cada nó é um comando sequencial ou uma decisão. `break` e `return` entram na topologia.
- A condição composta `vip && subtotal > 100` é tratada como **um único nó** de decisão, sem separar o curto-circuito do `&&`.
- Arestas excepcionais aparecem **pontilhadas**.
- Arquivos-fonte (Mermaid) em `diagramas/*.mmd`.

### 4.1 `calcularAcrescimo`

![Grafo do método calcularAcrescimo](diagramas/grafo_calcularAcrescimo.png)

Exceções modeladas neste grafo: **nenhuma**. O `NullPointerException` de `switch(null)` não é desenhado aqui porque ele se propaga para o chamador. Ele aparece como a aresta 8→12 no grafo de `processar`.

### 4.2 `processar`

![Grafo do método processar](diagramas/grafo_processar.png)

Exceções modeladas (arestas pontilhadas):

- **2→12**: `precos == null` (`NullPointerException` em `precos.length`);
- **8→12**: `NullPointerException` vinda de `calcularAcrescimo` com `pagamento == null`;
- **12→11**: o `catch` vazio segue para o `return`.

Não foram modeladas outras exceções de runtime (por exemplo, uma `RuntimeException` qualquer lançada dentro de `calcularAcrescimo`), pois com dados reais só o `pagamento == null` as provoca.

## 5. Cálculo de V(G)

Fórmula: V(G) = E − N + 2P, com P = 1 (cada método tem um único componente conexo).

| Método | N | E | P | V(G) | Verificação |
|---|---|---|---|---|---|
| `calcularAcrescimo` | 7 | 9 | 1 | **4** | `switch` com 3 saídas = 2 decisões, mais 1 `if` = 3 decisões; 3 + 1 = 4. Regiões do desenho = 4 |
| `processar` | 12 | 17 | 1 | **7** | 4 decisões (`for`, `if` do preço, `if` VIP, `if` do total) + 2 desvios excepcionais = 6; 6 + 1 = 7. Regiões do desenho = 7 |

Arestas de `calcularAcrescimo` (9): 1→2, 1→3, 1→6, 2→7, 3→4, 3→5, 4→7, 5→7, 6→7.

Arestas de `processar`:

- normais (14): 1→2, 2→3, 2→6, 3→4, 3→5, 4→5, 5→2, 6→7, 6→8, 7→8, 8→9, 9→10, 9→11, 10→11;
- excepcionais (3): 2→12, 8→12, 12→11.

Convenções:

- **Switch:** um `switch` com *k* saídas conta como *k − 1* decisões.
- **Exceções:** sem as arestas excepcionais, `processar` teria N = 11, E = 14 e V(G) = 5. A diferença de 2 vem dos dois desvios para o `catch`.

## 6. Caminhos básicos

**`calcularAcrescimo`** (4 caminhos = V(G)):

| Caminho | Nós percorridos | Condição de execução |
|---|---|---|
| C1 | 1-2-7 | `pagamento = "PIX"` |
| C2 | 1-3-4-7 | `"CREDITO"` e `parcelas > 1` |
| C3 | 1-3-5-7 | `"CREDITO"` e `parcelas <= 1` |
| C4 | 1-6-7 | qualquer outra forma de pagamento |

**`processar`** (7 caminhos = V(G)):

| Caminho | Nós percorridos | Condição de execução |
|---|---|---|
| P1 | 1-2-6-8-9-10-11 | array vazio, sem desconto VIP |
| P2 | 1-2-3-4-5-2-6-8-9-10-11 | preço válido |
| P3 | 1-2-3-5-2-6-8-9-10-11 | preço negativo (ignorado) |
| P4 | 1-2-3-4-5-2-6-7-8-9-10-11 | VIP com subtotal > 100 |
| P5 | 1-2-3-4-5-2-6-8-9-11 | `total < 0`: **infactível**, pois subtotal e acréscimo nunca são negativos |
| P6 | 1-2-12-11 | `precos == null` |
| P7 | 1-2-3-4-5-2-6-8-12-11 | `pagamento == null` |

**Interação entre os métodos:** o nó 8 de `processar` chama `calcularAcrescimo`. Por isso C1, C2 e C3 são exercitados via P2 e P4, e o caso `pagamento == null` é exercitado via P7.

## 7. Matriz de casos de teste

### 7.1 Código original

Evidência de todos os testes: `evidencias/saida_original.txt`. O programa executa 14 casos. O **CT06** (`calcularAcrescimo(null, ...)`) ficou de fora porque lançaria `NullPointerException` e encerraria o programa; o comportamento equivale ao do CT14.

| ID | Método | Caminho | Entrada | Pré-condição | Esperado | Observado | Situação |
|---|---|---|---|---|---|---|---|
| CT01 | calcularAcrescimo | C1 | "PIX", 100, 1 | objeto novo | 0.0 | 0.0 | Passou |
| CT02 | calcularAcrescimo | C2 | "CREDITO", 100, 3 | objeto novo | 8.0 | 8.0 | Passou |
| CT03 | calcularAcrescimo | C3 | "CREDITO", 100, 1 | objeto novo | 3.0 | 3.0 | Passou |
| CT04 | calcularAcrescimo | C2 (limite) | "CREDITO", 100, 2 | objeto novo | 8.0 | 8.0 | Passou |
| CT05 | calcularAcrescimo | C4 | "BOLETO", 100, 1 | objeto novo | exceção (forma inválida) | 0.0, sem exceção | **Falhou** |
| CT07 | processar | P1 | [], "PIX", false, 1 | objeto novo | false (pedido vazio) | true, total 0.0 | **Falhou** |
| CT08 | processar | P2 | [50, 30], "PIX", false, 1 | objeto novo | true, 80.0 | true, 80.0 | Passou |
| CT09 | processar | P3 | [50, -10], "PIX", false, 1 | objeto novo | false (preço negativo) | true, total 50.0 | **Falhou** |
| CT10 | processar | P4 | [200], "CREDITO", true, 3 | objeto novo | true, 194.4 | true, 194.4 | Passou |
| CT11 | processar | limite VIP | [100], "PIX", true, 1 | objeto novo | 100.0 (sem desconto) | 100.0 | Passou |
| CT12 | processar | limite VIP | [100.01], "PIX", true, 1 | objeto novo | 90.009 | 90.009 | Passou |
| CT13 | processar | P6 | null, "PIX", false, 1 | objeto novo | exceção | false, sem erro | **Falhou** |
| CT14 | processar | P7 | [50], null, false, 1 | objeto novo | exceção | false, sem erro | **Falhou** |
| CT15 | processar | estado | 1ª chamada [50] válida; 2ª com `precos = null` | 1ª chamada já feita | false na 2ª | true na 2ª | **Falhou** |

Observações:

- **Resultado:** 8 testes passaram e 6 falharam. Os que falham **demonstram os defeitos do legado**, como o item 3.7 do enunciado permite.
- **P5** não tem teste, pois é infactível.
- **CT05, CT13 e CT14:** o legado nunca lança exceção nesses casos, então o programa imprime `FALHOU` fixo. O texto diz isso explicitamente na saída.
- **Valores decimais:** são comparados com tolerância de 0,0001 para evitar falso `FALHOU` por arredondamento de `double`.

### 7.2 Estratégias para caminhos difíceis de induzir

Uma `RuntimeException` vinda de dentro de `calcularAcrescimo` só ocorre, com dados reais, quando `pagamento == null`. Para forçar outras exceções no nó 8 e provar que o `catch` as engole, seria usada uma subclasse de teste (ou `Mockito.spy`) que sobrescreve `calcularAcrescimo` para lançar `RuntimeException`. Essa técnica foi apenas descrita e **não foi implementada** nesta entrega.

### 7.3 Código revisado

Evidência: `evidencias/saida_revisado.txt`. A API mudou (`processar` retorna `BigDecimal`), por isso os testes são diferentes dos do original. A coluna "Corrige" indica qual falha do original o teste comprova como resolvida.

| ID | Corrige | Entrada | Pré-condição | Esperado | Observado | Situação |
|---|---|---|---|---|---|---|
| R01 | – | calcularAcrescimo "PIX", 100, 1 | objeto novo | 0 | 0 | Passou |
| R02 | – | "CREDITO", 100, 3 | objeto novo | 8.00 | 8.00 | Passou |
| R03 | – | "CREDITO", 100, 1 | objeto novo | 3.00 | 3.00 | Passou |
| R04 | – | "CREDITO", 100, 2 | objeto novo | 8.00 | 8.00 | Passou |
| R05 | CT05 | "BOLETO", 100, 1 | objeto novo | `IllegalArgumentException` | `IllegalArgumentException` (forma de pagamento nao suportada: BOLETO) | Passou |
| R06 | CT14 | calcularAcrescimo com pagamento `null` | objeto novo | `IllegalArgumentException` | `IllegalArgumentException` (pagamento obrigatorio) | Passou |
| R07 | parcelas inválidas | "CREDITO", 100, 0 | objeto novo | `IllegalArgumentException` | `IllegalArgumentException` (parcelas deve ser >= 1) | Passou |
| R08 | `"pix"` minúsculo | "pix", 100, 1 | objeto novo | 0 | 0 | Passou |
| R09 | CT07 | processar [] | objeto novo | `IllegalArgumentException` | `IllegalArgumentException` (pedido sem itens) | Passou |
| R10 | – | processar [50, 30], "PIX" | objeto novo | 80.00 | 80.00 | Passou |
| R11 | CT09 | processar [50, -10] | objeto novo | `IllegalArgumentException` | `IllegalArgumentException` (preco invalido: -10.0) | Passou |
| R12 | – | [200], "CREDITO", VIP, 3 | objeto novo | 194.40 | 194.40 | Passou |
| R13 | – | [100], "PIX", VIP | objeto novo | 100.00 | 100.00 | Passou |
| R14 | – | [100.01], "PIX", VIP | objeto novo | 90.01 | 90.01 | Passou |
| R15 | CT13 | processar `null` | objeto novo | `IllegalArgumentException` | `IllegalArgumentException` (pedido sem itens) | Passou |
| R16 | CT14 | processar com pagamento `null` | objeto novo | `IllegalArgumentException` | `IllegalArgumentException` (pagamento obrigatorio) | Passou |
| R17 | CT15 | 1ª chamada [50] válida; 2ª com `precos = null` | 1ª chamada já feita | `getUltimoTotal()` continua 50.00 | 50.00 | Passou |
| R18 | NaN | processar [NaN] | objeto novo | `IllegalArgumentException` | `IllegalArgumentException` (preco invalido: NaN) | Passou |

Os 18 testes passaram. Os valores são comparados com `compareTo`, não com `equals`, porque `BigDecimal("8.0")` e `BigDecimal("8.00")` têm escalas diferentes. O R14 mostra que 90.009 é arredondado para 90.01 (duas casas, `HALF_UP`).

## 8. Correções implementadas e comparação antes/depois

O arquivo `revisado/ProcessadorPedidos.java` traz comentários `MUDANÇA` em cada trecho alterado.

| Aspecto | Original | Revisado | Teste que comprova |
|---|---|---|---|
| Tratamento de erros | `catch (RuntimeException)` vazio engole tudo | Sem `catch` genérico; entrada inválida lança `IllegalArgumentException` com mensagem | R05, R06, R09, R11, R15, R16 |
| Confiabilidade / estado | `aprovado` nunca volta a `false`; chamada com erro retorna `true` | O método devolve o total; `ultimoTotal` só muda quando tudo dá certo | R17 |
| Validação de entrada | Aceita preço negativo, lista vazia, `null`, `parcelas <= 0` e forma desconhecida | Todos rejeitados; `NaN` e infinito também | R05, R07, R09, R11, R15, R18 |
| Forma de pagamento | `"BOLETO"` e `"pix"` caem no `default` e viram acréscimo 0 | `trim().toUpperCase()` aceita `"pix"`; forma desconhecida lança exceção | R05, R08 |
| Precisão | `double` para dinheiro | `BigDecimal` com `RoundingMode.HALF_UP`, 2 casas | R12, R14 |
| Legibilidade | Números soltos, sem documentação | Constantes com nome e comentários | – (revisão de código) |
| Código morto | `if (total >= 0)` sempre verdadeiro | Removido | – (revisão de código) |
| Segurança | Não se aplica | Não se aplica | – |

**Complexidade ciclomática** (mesma convenção do original: condição composta conta como 1 decisão; V(G) = decisões + 1):

| Método | Original | Revisado | Por quê |
|---|---|---|---|
| `calcularAcrescimo` | 4 | 7 | 3 validações novas (`pagamento`, `subtotal`, `parcelas`), `switch` com 2 decisões e 1 ternário |
| `processar` | 5 (sem as arestas excepcionais) / 7 (com elas) | 5 | validação de `precos`, `for`, validação do preço, `if` VIP |

O V(G) de `calcularAcrescimo` **subiu** de propósito. Os ramos novos são validações, todos testáveis e nenhum esconde erro (item 3.6 do enunciado permite mudar o V(G)). Em `processar`, o valor com exceções caiu de 7 para 5, porque o `catch` e o `if` morto foram removidos. Os valores do revisado foram **contados a partir do código**, e o grafo do revisado não foi desenhado.

**Mudança de interface:** `processar` retornava `boolean` e agora retorna `BigDecimal`; `calcularAcrescimo` e `getUltimoTotal` também passaram a usar `BigDecimal`. Quem usava a classe precisa ser adaptado.

## 9. Limitações

- A condição composta `vip && subtotal > 100` foi tratada como um único nó, sem separar o curto-circuito do `&&`.
- O caminho P5 é infactível e não tem teste.
- O `NullPointerException` de `calcularAcrescimo` foi modelado apenas no grafo de `processar` (aresta 8→12).
- O CT06 não faz parte do programa de testes do original (explicado na seção 7.1).
- Os test doubles da seção 7.2 foram descritos, mas não implementados.
- Os testes são um programa `main` simples, sem framework. Em CT05, CT13 e CT14 o `FALHOU` é impresso fixo, porque o legado nunca lança exceção nesses casos.
- O grafo do código revisado não foi desenhado; o V(G) dele foi contado por decisões.
- A classe revisada não é protegida contra uso simultâneo por várias threads (não era requisito do cenário).

## 10. Conclusão

O código original aprova pedidos inválidos, esconde erros em um `catch` vazio e deixa o estado `aprovado` vazar entre chamadas. Seis dos catorze testes do original falharam (CT05, CT07, CT09, CT13, CT14 e CT15), e todos os casos equivalentes passaram na versão revisada (R05, R09, R11, R15, R16 e R17), junto com os demais testes novos.

A modelagem por grafo (V(G) = 4 e 7) mostrou onde estavam os caminhos que precisavam de teste e revelou um caminho infactível (P5), que corresponde ao `if (total >= 0)` sempre verdadeiro. A versão revisada ficou com mais ramos em `calcularAcrescimo`, mas todos são validações explícitas e testadas.

## Referências

- Enunciado da atividade e material da disciplina.
- Mermaid (https://mermaid.live), usado para escrever e exportar os diagramas dos grafos.
- Documentação do Java sobre `BigDecimal` e `RoundingMode`, consultada por meio de pesquisa rápida com a ferramenta de IA (ver abaixo).

## Uso de ferramenta de IA

Foi usada a ferramenta de IA **Claude** (Anthropic) como apoio para escrever e organizar os textos deste relatório, para pesquisas rápidas (por exemplo, a utilidade do `BigDecimal` para valores monetários e a comparação de `BigDecimal` com `compareTo`). Os testes foram executados na minha máquina, e os resultados registrados em `evidencias/` são os da minha execução.