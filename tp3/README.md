# Autocomplete local com Trie

Aplicação desktop em JavaFX que sugere termos locais conforme a pessoa digita um prefixo. A Trie é a
estrutura principal de busca e pode ser acompanhada visualmente durante a carga e durante a consulta.
O projeto é uma demonstração acadêmica: não é um buscador real, não acessa a internet e não usa IA.

Esta documentação explica a implementação em etapas e liga cada parte aos requisitos funcionais
registrados em [`../.specs/system-specification.md`](../.specs/system-specification.md). As decisões
vigentes também estão em [`../.specs/decisions.md`](../.specs/decisions.md); princípios e contexto do
trabalho estão em [`../.specs/constitution.md`](../.specs/constitution.md) e
[`../.specs/enunciado.md`](../.specs/enunciado.md).

## Requisitos para executar

- JDK 25 LTS ou superior.
- GNU Make.
- Maven 3.9 ou superior.
- Ambiente desktop com suporte gráfico para abrir o JavaFX.

O Maven resolve OpenJFX 17.0.21 conforme configurado em [`pom.xml`](./pom.xml). JavaFX não vem incluído
no JDK e não há Maven Wrapper no repositório.

### Instalar o Maven

O Maven compila e executa o projeto e baixa as dependências JavaFX. GNU Make não substitui o Maven.

**Ubuntu/Debian**

```sh
sudo apt update
sudo apt install maven
```

**Fedora**

```sh
sudo dnf install maven
```

**Windows** (PowerShell com WinGet)

```powershell
winget install --id Apache.Maven -e
```

**macOS** (com Homebrew)

```sh
brew install maven
```

Confira as ferramentas após a instalação:

```sh
mvn -version
java -version
```

Maven deve ser 3.9 ou superior e usar JDK 25 ou superior. Maven não instala o JDK. Se o gerenciador do
sistema instalar uma versão antiga, consulte o [guia oficial de instalação do Apache Maven](https://maven.apache.org/install.html).

## Compilar, executar e testar

Execute os comandos a partir da raiz do repositório:

```sh
make          # compila e inicia a janela
make compile  # compila sem iniciar a janela
make test     # compila e executa a suíte automatizada
make clean    # remove as saídas de compilação
```

O comando `make` usa Maven e pode baixar dependências na primeira execução. Para carregar um arquivo
local alternativo, execute a partir da pasta `tp3`:

```sh
cd tp3 && mvn javafx:run -Djavafx.args="caminho/para/termos.txt"
```

Um arquivo ausente, ilegível ou sem termos válidos impede a inicialização normal e apresenta um erro.

## Visão geral dos componentes

| Componente | Responsabilidade |
|---|---|
| [`src/TermsLoader.java`](./src/TermsLoader.java) | Resolve o arquivo local, lê UTF-8 e insere os termos na Trie. |
| [`src/Trie.java`](./src/Trie.java) | Implementa nós, inserção, consulta por prefixo e dados para visualizar o caminho. Não depende de JavaFX. |
| [`src/App.java`](./src/App.java) | Apresenta a carga e a pesquisa; chama o carregador e consulta a Trie. |
| [`resources/autocomplete.css`](./resources/autocomplete.css) | Estiliza as telas e estados visuais. |
| [`data/terms.txt`](./data/terms.txt) | Catálogo local de demonstração, uma entrada por linha UTF-8. |
| [`test/Tests.java`](./test/Tests.java) | Testes executáveis sem framework externo. |

## Como a Trie é implementada — passo a passo

Os blocos Java a seguir são trechos do código do projeto. Comentários dentro deles explicam a intenção
das operações; algumas declarações externas ao recorte foram omitidas para manter o foco em cada etapa.

### 1. Carregar o catálogo local

O arquivo padrão é [`data/terms.txt`](./data/terms.txt). `TermsLoader.defaultTermsFile` procura primeiro
`data/terms.txt` no diretório de trabalho e depois `tp3/data/terms.txt`; um argumento da aplicação pode
selecionar outro caminho. `TermsLoader.load` lê todas as linhas em UTF-8, ignora linhas em branco e
falha explicitamente se não restar nenhum termo válido.

Primeiro, `App.main` escolhe o arquivo. Sem argumento, o carregador resolve o caminho padrão:

```java
// Um argumento permite carregar um catálogo alternativo.
termsFile = args.length > 0
        ? Path.of(args[0])
        : TermsLoader.defaultTermsFile(Path.of("."));
```

O trecho do carregador abaixo mostra a ordem de busca e a leitura em UTF-8:

```java
// Ao iniciar dentro de tp3, tenta primeiro data/terms.txt.
Path projectTerms = workingDirectory.resolve("data").resolve("terms.txt");
if (Files.isRegularFile(projectTerms)) {
    return projectTerms;
}

// Na raiz do repositório, procura o arquivo dentro do módulo tp3.
Path repositoryTerms = workingDirectory.resolve("tp3").resolve("data").resolve("terms.txt");
if (Files.isRegularFile(repositoryTerms)) {
    return repositoryTerms;
}
```

```java
// Lê o catálogo todo como UTF-8 e conta apenas linhas com conteúdo.
List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
long validTermCount = lines.stream().filter(line -> !line.isBlank()).count();

// Um catálogo vazio é erro de carga, não uma Trie válida sem resultados.
if (validTermCount == 0) {
    throw new IOException("Nenhum termo encontrado em " + file);
}
```

**Requisitos relacionados:** RF-01 a RF-04.

O diagrama resume a sequência de inicialização: localizar e validar os dados antes de inserir termos e
mostrar o progresso na interface.

```mermaid
flowchart TD
    Inicio([Início]) --> Selecao[App.main seleciona arquivo]
    Selecao --> NovaTrie[TermsLoader cria Trie]
    NovaTrie --> Leitura[TermsLoader lê arquivo UTF-8]
    Leitura --> Valida{Há linhas não vazias?}
    Valida -- Não --> Erro[IOException e diálogo de erro]
    Valida -- Sim --> Proximo[Seleciona próxima linha válida]
    Proximo --> Insercao[Trie.insert insere o termo]
    Insercao --> Evento[Emite InsertionStep]
    Evento --> Atualiza[App atualiza progresso e TreeView]
    Atualiza --> Mais{Há mais termos?}
    Mais -- Sim --> Proximo
    Mais -- Não --> Pronta[Trie pronta; abrir autocomplete]
```

### 2. Criar a raiz e representar os nós

Ao criar uma `Trie`, o campo `root` recebe um nó inicial. Cada nó mantém:

- um mapa `Map<Integer, Node>` de filhos, indexado por ponto de código Unicode;
- o termo original, somente quando aquele nó marca o final de um termo.

A raiz representa o início dos caminhos e normalmente não corresponde a um termo. Uma palavra pode
terminar em um nó que também possui filhos, permitindo armazenar, por exemplo, `sol` e `sol nascente`.

Esta é a estrutura interna usada pela implementação:

```java
// A Trie começa com um único nó raiz.
private final Node root = new Node();

private static final class Node {
    // Cada chave é um ponto de código; o valor é o próximo nó do caminho.
    private final Map<Integer, Node> children = new HashMap<>();

    // Não nulo somente quando um termo completo termina neste nó.
    private String term;
}
```

**Requisito relacionado:** RF-05.

### 3. Preparar e normalizar cada termo

`Trie.insert` remove espaços em branco das extremidades (`strip`) e converte o termo para minúsculas
com `Locale.ROOT`. Espaços internos e acentos são preservados. Termos nulos, vazios ou compostos apenas
por espaços são rejeitados com `IllegalArgumentException`.

Antes de percorrer a Trie, a inserção limpa e normaliza a forma usada como chave:

```java
private static String clean(String value, String name) {
    // Entradas nulas são erro explícito, não um termo vazio.
    if (value == null) {
        throw new IllegalArgumentException(name + " must not be null.");
    }

    // Remove somente os espaços periféricos; espaços internos permanecem.
    return value.strip();
}

private static String normalize(String value) {
    // Locale.ROOT torna a conversão previsível em qualquer máquina.
    return value.toLowerCase(Locale.ROOT);
}
```

**Requisitos relacionados:** RF-08, RF-09, RF-10 e RF-12.

### 4. Percorrer ou criar um nó por caractere

Partindo da raiz, a inserção percorre os pontos de código do termo normalizado, da esquerda para a
direita. Para cada caractere:

1. Se o nó atual já tem um filho para esse ponto de código, reutiliza esse nó.
2. Se não tem, cria um novo nó e o adiciona ao mapa de filhos.
3. Avança para o filho e continua até o fim do termo.

Assim, termos com prefixos iguais compartilham o mesmo caminho. Por exemplo, inserir `casa` e depois
`casaco` reutiliza os nós `c`, `a`, `s`, `a`; só os caracteres restantes exigem novos nós.

```text
raiz
 └─ c
    └─ a
       └─ s
          └─ a [fim de "casa"]
             └─ c
                └─ o [fim de "casaco"]
```

No último nó, a Trie armazena a primeira forma original do termo já sem espaços periféricos. Uma
inserção equivalente após normalização não cria uma segunda palavra nem substitui essa forma.

Este trecho comentado mostra o percurso e a decisão entre criar ou reutilizar cada nó:

```java
// Limpa a apresentação e gera a chave de busca conforme as regras do projeto.
String displayTerm = clean(term, "term");
if (displayTerm.isEmpty()) {
    throw new IllegalArgumentException("term must not be blank.");
}
String normalizedTerm = normalize(displayTerm);

// current começa na raiz; characterSteps registra o que a interface vai mostrar.
Node current = root;
List<InsertionStep.CharacterStep> characterSteps = new ArrayList<>();

// O percurso usa a forma normalizada e avança um ponto de código por vez.
for (int codePoint : normalizedTerm.codePoints().toArray()) {
    // Se ainda não existe uma aresta para este caractere, cria o próximo nó.
    boolean newNode = !current.children.containsKey(codePoint);
    if (newNode) {
        current.children.put(codePoint, new Node());
    }

    // Tanto termos com prefixo comum quanto o termo atual chegam ao mesmo nó.
    current = current.children.get(codePoint);
    characterSteps.add(new InsertionStep.CharacterStep(
            new String(Character.toChars(codePoint)),
            newNode));
}

// Marca o fim do termo sem substituir a primeira forma equivalente inserida.
if (current.term == null) {
    current.term = displayTerm;
}

// Emite o caminho depois que a inserção real terminou.
observer.accept(new InsertionStep(
        displayTerm,
        normalizedTerm,
        1,
        1,
        List.copyOf(characterSteps),
        true));
```

**Requisitos relacionados:** RF-05, RF-08 e RF-12.

Os dois estados abaixo mostram, visualmente, o compartilhamento de caminho. Depois de inserir `casa`,
inserir `casaco` mantém os nós `c-a-s-a` e acrescenta somente `c-o`:

```mermaid
flowchart LR
    subgraph Primeiro["1. Após inserir casa"]
        direction TB
        raiz1((raiz)) -->|c| c1((c))
        c1 -->|a| a1((a))
        a1 -->|s| s1((s))
        s1 -->|a| fimCasa1(("a • terminal: casa"))
    end

    subgraph Depois["2. Após inserir também casaco"]
        direction TB
        raiz2((raiz)) -->|c| c2((c))
        c2 -->|a| a2((a))
        a2 -->|s| s2((s))
        s2 -->|a| fimCasa2(("a • terminal: casa"))
        fimCasa2 -->|c novo| cNovo((c))
        cNovo -->|o novo| fimCasaco(("o • terminal: casaco"))
    end

    classDef compartilhado fill:#e0e7ff,stroke:#6978df,color:#273449
    classDef acrescentado fill:#dcfce7,stroke:#22c55e,color:#166534
    class raiz1,c1,a1,s1,fimCasa1,raiz2,c2,a2,s2,fimCasa2 compartilhado
    class cNovo acrescentado
    class fimCasaco acrescentado
```

### 5. Emitir passos para a visualização de carga

Além da inserção tradicional, `Trie.insert` aceita um observador opcional e emite um `InsertionStep`
com o termo, a forma normalizada e, para cada caractere, se o nó foi novo ou reutilizado. O método
tradicional sem observador continua disponível.

`TermsLoader` acrescenta ao passo o índice e o total de termos válidos e o repassa ao observador da
interface. `App` executa a carga em uma tarefa JavaFX separada para que a janela continue responsiva.
A cada passo, a árvore visual mantém os nós anteriores, anexa somente os nós que acabaram de ser
criados, expande o ramo do termo atual e marca o nó terminal com `✓`. Prefixos compartilhados aparecem
uma vez só, como na estrutura real.

Quando a leitura termina, a tela de carregamento é substituída pela tela de autocomplete. Se o
carregamento falha, a aplicação informa o erro em vez de apresentar uma lista vazia como sucesso.

**Requisitos relacionados:** RF-03, RF-04, RF-14 e RF-17.

O carregador repassa cada evento da Trie e acrescenta posição e total para a barra de progresso:

```java
// Linhas vazias não contam como inserção nem como avanço de progresso.
for (String line : lines) {
    if (!line.isBlank()) {
        loadedTerms++;
        final int position = loadedTerms;

        // A inserção real produz os caracteres e indica quais nós são novos.
        trie.insert(line, step -> observer.accept(new Trie.InsertionStep(
                step.displayTerm(),
                step.normalizedTerm(),
                position,
                (int) validTermCount,
                step.characters(),
                step.isTerminal())));
    }
}
```

Na interface, a raiz visual começa como o único item. O mapa relaciona cada prefixo normalizado ao
respectivo `TreeItem`, para que inserções posteriores reutilizem os mesmos itens:

```java
// A árvore visual espelha a Trie sem colocar JavaFX dentro da classe Trie.
TreeItem<String> rootNode = new TreeItem<>("raiz");
rootNode.setExpanded(true);
TreeView<String> trieTree = new TreeView<>(rootNode);

// A chave vazia representa a raiz; as outras chaves são caminhos de caracteres.
Map<String, TreeItem<String>> nodesByPath = new HashMap<>();
nodesByPath.put("", rootNode);
```

Para cada passo, `App` percorre o caminho reportado. Cria somente os itens marcados como novos,
reutiliza os existentes, expande o ramo do termo atual e marca o último nó quando um termo termina:

```java
// Cada inserção começa na raiz e monta de novo a chave do caminho atual.
StringBuilder currentPath = new StringBuilder();
TreeItem<String> parent = rootNode;

// Cada caractere estende a chave do caminho que identifica seu nó.
for (Trie.InsertionStep.CharacterStep character : step.characters()) {
    currentPath.append(character.character());
    String pathKey = currentPath.toString();
    TreeItem<String> node = nodesByPath.get(pathKey);

    if (character.newNode()) {
        // A Trie informou que esta aresta acabou de ser criada.
        node = new TreeItem<>(character.character());
        parent.getChildren().add(node);
        nodesByPath.put(pathKey, node);
    } else if (node == null) {
        // Um nó marcado como reutilizado precisa existir na árvore visual.
        throw new IllegalStateException("Trie node is missing: " + pathKey);
    }

    // O ramo fica aberto para que a pessoa acompanhe o termo atual.
    parent = node;
    node.setExpanded(true);
}

// O símbolo diferencia um nó terminal de um nó que apenas continua o caminho.
if (step.isTerminal() && !parent.getValue().endsWith(" ✓")) {
    Trie.InsertionStep.CharacterStep lastCharacter = step.characters().getLast();
    parent.setValue(lastCharacter.character() + " ✓");
}
```

Os comentários descrevem a lógica resumida; o código completo também verifica inconsistências entre
os eventos e a árvore visual e registra o caminho ativo para recolher o ramo anterior.

Este diagrama de sequência liga a inserção de cada termo ao evento que atualiza a árvore visual:

```mermaid
sequenceDiagram
    participant UI as App / JavaFX
    participant Loader as TermsLoader
    participant Trie
    participant Tree as TreeView

    UI->>Loader: inicia Task de carregamento
    Loader->>Loader: lê UTF-8 e conta termos válidos
    loop cada linha não vazia
        Loader->>Trie: insert(termo, observador)
        Trie->>Trie: remove espaços periféricos e normaliza
        loop cada ponto de código
            Trie->>Trie: percorre aresta ou cria nó filho
        end
        Trie->>Trie: marca nó terminal sem substituir duplicata
        Trie-->>Loader: InsertionStep com novos/reutilizados
        Loader-->>UI: evento com posição e total
        UI->>UI: agenda atualização com Platform.runLater
        UI->>Tree: acrescenta nós novos e reutiliza os existentes
        UI->>Tree: expande o ramo e seleciona o terminal atual
    end
    Loader-->>UI: retorna Trie pronta
    UI->>UI: troca para a tela de autocomplete
```

### 6. Normalizar e percorrer o prefixo digitado

Cada alteração do campo de texto chama `Trie.suggest(prefix, limit)`. O prefixo usa as mesmas regras de
limpeza e comparação dos termos. Prefixo vazio retorna uma lista vazia. Para prefixo não vazio, a Trie
começa na raiz e percorre um filho por ponto de código.

- Se algum filho não existe, não há correspondências.
- Se todos os caracteres existem, o nó alcançado é o início da subárvore que pode conter sugestões.

O começo de `suggest` valida o limite e evita procurar o catálogo inteiro quando o campo está vazio:

```java
// Um limite negativo é entrada inválida; zero não precisa percorrer a Trie.
if (limit < 0) {
    throw new IllegalArgumentException("Suggestion limit must not be negative.");
}
if (limit == 0) {
    return List.of();
}

// Aplica ao prefixo as mesmas regras de limpeza e comparação dos termos.
String normalizedPrefix = normalize(clean(prefix, "prefix"));
if (normalizedPrefix.isEmpty()) {
    return List.of();
}
```

Em seguida, percorre somente os nós correspondentes aos caracteres do prefixo:

```java
Node current = root;
for (int codePoint : normalizedPrefix.codePoints().toArray()) {
    // Uma aresta ausente prova que não há termos com este prefixo.
    current = current.children.get(codePoint);
    if (current == null) {
        return List.of();
    }
}
```

**Requisitos relacionados:** RF-06, RF-09, RF-10, RF-11 e RF-12.

### 7. Coletar, ordenar e limitar as sugestões

A partir do nó do prefixo, `collect` visita os nós descendentes e reúne os termos marcados como
terminais. A lista é ordenada pela forma normalizada e, em caso de empate, pela forma original. Só
depois da ordenação é aplicado o limite da consulta. A interface solicita até 10 opções.

Por exemplo, com os termos `receita de bolo` e `receita de bolo de cenoura`, o prefixo
`receita de bolo` pode retornar os dois termos. O prefixo não é comparado com uma varredura linear do
arquivo: a Trie conduz a consulta até o ramo correspondente.

Depois de encontrar o nó do prefixo, estes trechos coletam, ordenam e só então aplicam o limite:

```java
// A coleta considera todos os termos que terminam abaixo do prefixo.
List<String> matches = new ArrayList<>();
collect(current, matches);

// A ordem é determinística: chave normalizada e depois forma original.
matches.sort(Comparator.comparing(Trie::normalize).thenComparing(term -> term));

// O limite restringe o resultado devolvido, não a coleta da subárvore.
return List.copyOf(matches.subList(0, Math.min(limit, matches.size())));
```

O percurso recursivo adiciona somente nós que representam termos completos:

```java
private static void collect(Node node, List<String> terms) {
    // O nó pode ser terminal mesmo que também tenha filhos.
    if (node.term != null) {
        terms.add(node.term);
    }

    // Continua a busca por todos os ramos abaixo do prefixo.
    for (Node child : node.children.values()) {
        collect(child, terms);
    }
}
```

**Requisitos relacionados:** RF-05, RF-07, RF-11, RF-12 e RF-16.

O fluxo de consulta abaixo diferencia prefixo vazio, caminho inexistente e caminho encontrado. O limite
é aplicado depois de coletar e ordenar os termos descendentes:

```mermaid
flowchart TD
    Entrada[Texto do campo] --> Normaliza[strip e lowercase Locale.ROOT]
    Normaliza --> Vazio{Prefixo vazio?}
    Vazio -- Sim --> Orientacao[Mostrar orientação; sem sugestões]
    Vazio -- Não --> Percorre[Percorrer arestas do prefixo na Trie]
    Percorre --> Existe{Todas as arestas existem?}
    Existe -- Não --> SemResultado[Lista vazia; mostrar sem correspondências]
    Existe -- Sim --> Coleta[Coletar nós terminais descendentes]
    Coleta --> Ordena[Ordenar pela forma normalizada e original]
    Ordena --> Limite[Aplicar limite de 10]
    Limite --> Exibe[Atualizar sugestões e contagem]
```

### 8. Apresentar o resultado ou o estado vazio

`App` atualiza a lista e a contagem de sugestões durante a digitação. Campo vazio mostra uma orientação;
um prefixo válido sem correspondências mostra uma mensagem explícita; erros no carregamento usam o
diálogo de erro da inicialização.

O listener conecta cada alteração do campo ao método que atualiza a lista e o grafo:

```java
// A consulta e a apresentação são atualizadas enquanto a pessoa digita.
input.textProperty().addListener((observable, previous, prefix) ->
        updateSuggestions(prefix, trie, suggestions, separator, status,
                graphCanvas, graphStatus));
```

**Requisitos relacionados:** RF-06, RF-07, RF-13 e RF-14.

### 9. Visualizar o percurso da consulta

`Trie.graph(prefix, maxChildren)` produz uma representação limitada do prefixo consultado: raiz, nós
percorridos, ramos diretos do nó final e, se o caminho não existir, o primeiro caractere ausente.
`App` desenha esses dados no painel lateral a cada alteração do campo. O desenho limita a 12 os ramos
diretos visíveis; isso não altera as sugestões nem o limite de 10 resultados.

O método percorre o prefixo e registra o caminho até encontrar um caractere ausente ou chegar ao nó
final. O trecho abaixo mostra o ponto em que uma aresta inexistente é reconhecida:

```java
for (int codePoint : normalizedPrefix.codePoints().toArray()) {
    // Segue a aresta correspondente ao próximo caractere digitado.
    current = current.children.get(codePoint);
    if (current == null) {
        // Guarda o primeiro caractere sem nó para destacá-lo no desenho.
        missingCharacter = new String(Character.toChars(codePoint));
        break;
    }

    // O prefixo acumulado identifica o nó alcançado.
    visited.appendCodePoint(codePoint);
    path.add(new GraphNode(visited.toString(), current.term != null));
}
```

Na interface, o grafo recebe até 12 ramos diretos; o método `suggest` segue com o seu limite próprio de
10 sugestões:

```java
// O snapshot é derivado da Trie para o texto atual.
Trie.GraphView graph = trie.graph(prefix, 12);
drawTrieGraph(graphCanvas, graph, prefix);

// A lista de sugestões usa separadamente o limite de produto da interface.
List<String> matches = trie.suggest(prefix, MAX_SUGGESTIONS);
```

**Requisito relacionado:** RF-18.

## Relação dos requisitos com testes e implementação

Os IDs abaixo correspondem à tabela de requisitos funcionais da
[especificação do sistema](../.specs/system-specification.md).

| Requisitos | Implementação principal | Evidência automatizada ou visual |
|---|---|---|
| RF-01 a RF-04 | `App.main`, `TermsLoader.defaultTermsFile`, `TermsLoader.load`, diálogo da `App` | `termsLoaderResolvesDefaultPathFromProjectOrRepositoryRoot`, `termsLoaderReadsUtf8AndSkipsBlankLines`, `termsLoaderReportsMissingOrEmptyFiles` |
| RF-05 | `Trie.insert`, `Trie.suggest` | Testes de prefixo, ordenação e resultados |
| RF-06, RF-07, RF-13 | Listener do campo e `updateSuggestions` em `App` | Atualização visual durante digitação; testes de regras de Trie |
| RF-08 a RF-12 | `Trie.clean`, `Trie.normalize`, `Trie.suggest` | `trieSuggestsSortedCaseInsensitiveMatches`, `triePreservesAccentDistinctions`, `trieHandlesDuplicatesAndLimits`, `trieHandlesEmptyAndInvalidInputs` |
| RF-14 | Tratamento de falha em `Task.setOnFailed` / `showLoadError` na `App` | `termsLoaderReportsMissingOrEmptyFiles`; diálogo depende de verificação visual |
| RF-15, RF-16 | `data/terms.txt` e carregamento do catálogo | `termsDatasetContainsMoreThanOneThousandUniqueTerms`, `termsLoaderBuildsTrieForGenericQueries` |
| RF-17 | `Trie.InsertionStep`, observador de `TermsLoader`, `TreeView` em `App` | Eventos de inserção testados; interação visual requer ambiente gráfico |
| RF-18 | `Trie.graph`, desenho do grafo em `App` | `trieReportsSearchGraph`; aparência requer verificação visual |

Os testes são executados sem iniciar a janela JavaFX. Por isso, a aparência, expansão da árvore,
digitação e diálogos são validações manuais em ambiente gráfico.

## Regras e limites atuais

- Comparação sem diferenciar maiúsculas/minúsculas com `Locale.ROOT`.
- Espaços periféricos removidos; espaços internos preservados.
- Acentos preservados; não há normalização NFC/NFD.
- Duplicatas normalizadas compartilham os nós e mantêm a primeira forma original.
- Prefixo vazio não retorna o catálogo inteiro.
- Sugestões em ordem alfabética natural do Java, com limite de 10 na interface.
- O grafo da consulta exibe até 12 ramos diretos.
- A Trie é reconstruída em cada inicialização; não há CRUD, persistência, correção ortográfica, ranking
  ou busca por substring.
- A coleta percorre todos os termos descendentes do prefixo antes de ordenar e aplicar o limite.
- O catálogo contém termos sintéticos de demonstração; não representa pesquisas reais nem frequência
  de buscas.

## Comandos disponíveis

Os mesmos comandos podem ser consultados no [`Makefile`](../Makefile):

```sh
make
make compile
make test
make clean
```
