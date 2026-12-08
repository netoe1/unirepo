# Especificação do sistema — Autocomplete local com Trie

## 1. Propósito e status

Este documento define o comportamento vigente do protótipo acadêmico do TP3 de Algoritmos e Classificação de Dados (ACD). Ele serve como referência para implementação, testes, demonstração e revisão de mudanças. As decisões atuais estão resumidas em [decisions.md](./decisions.md); os princípios obrigatórios estão em [constitution.md](./constitution.md); o contexto acadêmico original está em [enunciado.md](./enunciado.md).

O produto é um aplicativo desktop local que demonstra a consulta de prefixos com uma Trie. Não é um buscador: não acessa serviços de busca, não consulta a internet, não usa IA ou modelos de linguagem e não coleta dados de uso.

Esta especificação descreve o código existente em `tp3/`. Os requisitos de comportamento são o contrato a preservar. O histórico de implementação permanece em [tasks.md](./tasks.md), inclusive decisões iniciais já substituídas.

## 2. Resumo do produto

| Aspecto | Definição vigente |
|---|---|
| Usuário principal | Pessoa que digita uma palavra ou o começo de uma pesquisa demonstrativa. |
| Necessidade | Ver termos locais iniciados pelo texto digitado. |
| Entrada | Prefixo digitado na janela ou caminho de arquivo opcional na inicialização. |
| Processamento | Arquivo UTF-8 carregado no início; termos inseridos numa Trie em memória; prefixo consultado a cada alteração do campo. |
| Saída | Até 10 sugestões locais ordenadas, ou orientação/mensagem de ausência de resultados. |
| Persistência | Nenhuma. A Trie é reconstruída em cada execução. |
| Dependência remota em runtime | Nenhuma. A primeira compilação pode precisar baixar dependências Maven/OpenJFX. |

## 3. Escopo

### 3.1 Incluído

- Aplicação desktop JavaFX com identidade visual própria.
- Catálogo local de termos em `tp3/data/terms.txt`, codificado em UTF-8.
- Carregamento e validação mínima do catálogo na inicialização.
- Trie explícita para inserção e consulta por prefixo.
- Atualização das sugestões durante a digitação.
- Estados de interface inicial, com resultados, sem resultados e falha ao carregar.
- Estado de carregamento que acompanha a criação dos nós da Trie por termo.
- Testes automatizados Java sem framework de testes externo.
- Compilação, execução, testes e limpeza por GNU Make e Maven.

### 3.2 Fora do escopo

- Pesquisa web, serviços externos, API, rede, telemetria ou envio do prefixo digitado.
- Ranking por popularidade, frequência, relevância ou perfil.
- Correção ortográfica, busca aproximada, pesquisa por trecho interno ou busca sem prefixo.
- Inclusão, edição ou remoção de termos pela interface.
- Gravação de alterações, sincronização ou armazenamento da Trie entre execuções.
- Afirmações de que o catálogo representa buscas reais, tendências ou dados do Google.
- Instalação/empacotamento de instaladores nativos para sistemas operacionais.

## 4. Atores e ambiente

| Ator | Objetivo |
|---|---|
| Pessoa usuária | Digitar um prefixo e observar correspondências do catálogo local. |
| Mantenedor(a) | Atualizar o arquivo de termos, preservar os contratos, compilar e validar a aplicação. |

### 4.1 Requisitos de execução e build

- JDK 25 LTS ou superior; a compilação usa `maven.compiler.release=25`.
- Maven 3.9 ou superior.
- GNU Make para os comandos `make` documentados.
- Ambiente desktop com suporte gráfico para abrir a janela JavaFX.
- OpenJFX 17.0.21 é resolvido pelo Maven; JavaFX não faz parte do JDK.
- A primeira execução do build pode exigir internet para baixar dependências e plugins Maven. Depois de resolvidos, o uso normal da aplicação e dos testes não acessa serviços externos.
- Não há Maven Wrapper no repositório.

## 5. Requisitos funcionais

| ID | Requisito verificável | Evidência principal |
|---|---|---|
| RF-01 | Ao iniciar sem argumentos, localizar primeiro `data/terms.txt` relativo ao diretório de trabalho; se não existir, procurar `tp3/data/terms.txt`. | `TermsLoader.defaultTermsFile`; `termsLoaderResolvesDefaultPathFromProjectOrRepositoryRoot`. |
| RF-02 | Quando houver argumento, usar o primeiro argumento como caminho do arquivo; argumentos adicionais não selecionam outro catálogo. | `App.main`; executar com um arquivo alternativo. |
| RF-03 | Interpretar o arquivo como UTF-8, ignorar linhas em branco e inserir as demais linhas na Trie. | `TermsLoader.load`; `termsLoaderReadsUtf8AndSkipsBlankLines`. |
| RF-04 | Se o arquivo não puder ser lido ou não contiver linhas não vazias, impedir o fluxo normal e informar explicitamente a falha. | `termsLoaderReportsMissingOrEmptyFiles`; diálogo de erro em `App`. |
| RF-05 | Inserir e consultar termos por meio de uma Trie, sem usar varredura linear do catálogo como mecanismo principal de busca. | `Trie.insert`, `Trie.suggest` e testes da Trie. |
| RF-06 | Atualizar os resultados após cada alteração do texto do campo, sem botão de envio. | Listener de `textProperty` em `App`; teste manual da interface. |
| RF-07 | Mostrar no máximo 10 sugestões em ordem alfabética sem diferenciar caixa; exibir o número retornado com singular/plural. | `trieCapsSuggestionsAtRequestedLimit`; atualização de status em `App`. |
| RF-08 | Ignorar diferenças entre maiúsculas e minúsculas com `Locale.ROOT`, preservando a forma sem espaços periféricos da primeira inserção equivalente. | `trieSuggestsSortedCaseInsensitiveMatches`; `trieHandlesDuplicatesAndLimits`. |
| RF-09 | Preservar diferenças de acentos e não aplicar normalização Unicode NFC/NFD. | `triePreservesAccentDistinctions`. |
| RF-10 | Remover espaços em branco no início e no fim do termo/prefixo; manter espaços internos. | `Trie.clean`; testes com prefixos e termos. |
| RF-11 | Retornar lista vazia quando o prefixo for vazio, tiver apenas espaços ou não existir na Trie. | `trieHandlesEmptyAndInvalidInputs`; `trieSuggestsSortedCaseInsensitiveMatches`. |
| RF-12 | Rejeitar termo nulo, vazio ou só com espaços; rejeitar limite negativo; retornar lista vazia para limite zero. Para limite positivo, rejeitar prefixo nulo. | `trieHandlesEmptyAndInvalidInputs`; `trieHandlesDuplicatesAndLimits`. |
| RF-13 | Exibir orientação quando o campo estiver vazio e mensagem clara quando uma consulta não encontrar correspondências. | Verificação manual dos estados de `App`. |
| RF-14 | Não abrir a janela de autocomplete após falha de carregamento; mostrar diálogo de erro e encerrar a inicialização. | `App.start` e `showLoadError`; validação manual do diálogo. |
| RF-15 | Incluir mais de 1.000 termos de demonstração únicos sem diferenciar caixa, com exemplos de consultas cotidianas. | `termsDatasetContainsMoreThanOneThousandUniqueTerms`. |
| RF-16 | Carregar o catálogo local e permitir consultar prefixos de termos representativos do catálogo. | `termsLoaderBuildsTrieForGenericQueries`. |
| RF-17 | Durante o carregamento, mostrar em JavaFX uma árvore acumulada e navegável, atualizada com os nós criados/reutilizados por cada inserção, destacando o ramo atual e marcando términos de palavras. | `Trie.InsertionStep`; `TermsLoader.load(file, observer)`; `TreeView` de carregamento em `App`. |
| RF-18 | Durante a digitação, mostrar em JavaFX o grafo atualizado do prefixo consultado: raiz, caminho existente, ramos diretos e eventual primeiro nó inexistente. | `Trie.graph(prefix, maxChildren)`; método `drawTrieGraph` em `App`; teste `trieReportsSearchGraph`. |

## 6. Regras de dados e consulta

### 6.1 Catálogo

- Caminho incluído: `tp3/data/terms.txt`.
- Formato: texto simples, um termo ou consulta por linha, sem cabeçalho.
- Codificação: UTF-8.
- Linhas em branco conforme `String.isBlank()` são ignoradas.
- O catálogo atual contém 2.154 linhas não vazias (contagem observada no arquivo atual).
- O conteúdo é sintético e cobre temas cotidianos em português. O teste verifica mais de 1.000 entradas únicas sem diferenciar caixa e exemplos específicos; não fixa a contagem atual exata.
- Não há limite de tamanho por linha nem validação de domínio. Qualquer linha não vazia é candidata a termo.

### 6.2 Normalização, duplicatas e ordenação

1. A Trie remove os espaços em branco periféricos com `String.strip()`.
2. Termos e prefixos são convertidos para minúsculas com `String.toLowerCase(Locale.ROOT)`.
3. Espaços internos permanecem significativos; por exemplo, um prefixo com espaço interno exige espaço na mesma posição do termo.
4. Acentos não são removidos: `cafe` e `café` são diferentes.
5. Não se aplica NFC/NFD; formas Unicode visualmente equivalentes podem não corresponder.
6. Termos que resultem na mesma chave em minúsculas compartilham o mesmo nó terminal. A forma exibida é a do primeiro termo inserido depois de remover seus espaços periféricos.
7. Os candidatos são ordenados lexicograficamente pela forma normalizada usando a ordem natural de `String` do Java (não por colação linguística/localizada) e, em empate, pela forma original. O limite é aplicado após coleta e ordenação.
8. A interface chama `suggest(prefix, 10)`. O método público da Trie também aceita outros limites não negativos.
9. Prefixo vazio não significa “mostrar tudo”; retorna lista vazia.
10. A validação do limite precede a normalização do prefixo: limite negativo lança `IllegalArgumentException`; limite zero retorna lista vazia sem validar o prefixo; para limite positivo, prefixo nulo lança `IllegalArgumentException`.

### 6.3 Estrutura da Trie

- A raiz representa o início de qualquer termo e não guarda, por si só, um resultado.
- Cada aresta representa um ponto de código Unicode (`int`), não um byte UTF-8.
- Cada nó mantém um mapa de filhos e, quando é terminal, a primeira forma do termo depois de remover espaços periféricos.
- Uma palavra pode ser terminal e também ter descendentes; por exemplo, `sol` e `sol nascente` podem coexistir.
- A consulta percorre somente os pontos de código do prefixo para localizar o nó inicial; então visita seus descendentes, coleta os terminais, ordena e limita o resultado.
- A implementação atual coleta e ordena todos os termos descendentes antes de aplicar o limite. O limite restringe o resultado apresentado, não o trabalho de coleta.

## 7. Interface e estados

| Estado | Condição de entrada | Comportamento observável |
|---|---|---|
| Inicial | Campo vazio ou contendo somente caracteres considerados brancos por `String.isBlank()`. | Lista e separador ocultos; status “Digite um prefixo para ver sugestões.” |
| Com resultados | Prefixo não vazio e uma ou mais correspondências. | Lista visível com até 10 termos; status com contagem singular/plural. |
| Sem resultados | Prefixo não vazio sem correspondência. | Lista e separador ocultos; status “Nenhuma sugestão encontrada.” |
| Erro de carga | Arquivo ausente, ilegível ou sem termos não vazios. | Diálogo de erro; janela principal de autocomplete não é exibida. |

Detalhes observáveis:

- A janela começa com dimensões de cena de 900 × 640 e tamanho mínimo de 680 × 520.
- Campo e lista ficam em um cartão centralizado; a lista é alinhada ao campo e possui altura máxima de 440 px.
- O campo recebe foco após a janela ser exibida.
- O foco altera a pseudo-classe visual do cartão.
- A lista e os textos possuem rótulos acessíveis.
- Selecionar uma sugestão não dispara pesquisa, não preenche automaticamente o campo e não altera o catálogo.
- O CSS é empacotado como recurso `/autocomplete.css`. Sua ausência é tratada como falha de configuração (`IllegalStateException`), não como erro de leitura dos termos.

### 7.1 Contratos de erro

| Falha | Comportamento atual | Tratamento |
|---|---|---|
| Arquivo padrão ausente | O loader tenta ler o primeiro caminho padrão retornado. | `IOException` capturada; diálogo de inicialização e encerramento. |
| Caminho informado inexistente ou sem permissão de leitura | A leitura com `Files.readAllLines` falha. | `IOException` capturada; diálogo inclui a mensagem da exceção. |
| Arquivo sem termos não vazios | `TermsLoader.load` lança `IOException` com a mensagem `Nenhum termo encontrado em <caminho>`. | Mesmo diálogo de falha de carga; não abre a janela de autocomplete. |
| Caminho com sintaxe inválida para o sistema | `Path.of` lança `InvalidPathException` antes do bloco que captura `IOException`. | Não é convertido em diálogo JavaFX; o processo termina com exceção não tratada. |
| Recurso CSS ausente | A aplicação lança `IllegalStateException` ao montar a cena. | Falha de configuração não convertida no diálogo do loader. |
| Argumentos inválidos passados diretamente à Trie | `insert`/`suggest` lançam `IllegalArgumentException`, respeitando a ordem de validação da seção 6. | Erro do chamador; não é convertido em estado da interface. |

## 8. Arquitetura e contratos

| Componente | Responsabilidade | Contrato e limites |
|---|---|---|
| `App` | Ponto de entrada JavaFX; escolhe o arquivo; inicia o carregamento; monta janela, estados e listener do campo. | Encaminha o prefixo à Trie e recebe passos da carga apenas para apresentação. Não implementa o algoritmo da Trie nem lê o arquivo diretamente. |
| `TermsLoader` | Resolve o caminho padrão e lê todas as linhas UTF-8; cria e preenche uma Trie. | Propaga falhas de I/O; falha com `IOException` se não houver linhas não vazias. Pode emitir passos independentes de JavaFX por observador opcional. |
| `Trie` | Insere termos, percorre prefixos, coleta terminais, ordena e aplica limite. | Independente de arquivos e JavaFX; pode emitir `InsertionStep` por observador opcional e rejeita argumentos inválidos com `IllegalArgumentException`. |
| `Trie.Node` | Estrutura interna de nós, filhos indexados por ponto de código e forma original terminal. | Privada; não faz parte da API pública. |
| `Tests` | Executa verificações determinísticas de Trie, loader, resolução de caminhos e catálogo. | Classe Java executável; não usa framework de teste e não inicia JavaFX. |
| `autocomplete.css` | Regras visuais dos controles e dos estados de foco. | Recurso local, incluído pelo Maven; sem fontes ou estilos carregados pela rede. |
| `terms.txt` | Fonte persistente do catálogo de demonstração. | Somente leitura pela aplicação; alteração feita fora da interface. |

### 8.1 Diagrama de componentes e dependências

```mermaid
flowchart LR
    User["Pessoa usuária"] -->|"digita prefixo"| App["App / JavaFX"]
    App -->|"suggest(prefix, 10)"| Trie["Trie"]
    Trie -->|"lista ordenada, até 10"| App
    App -->|"atualiza lista e status"| User
    Terms[("tp3/data/terms.txt")] --> Loader["TermsLoader"]
    Loader -->|"insere termos"| Trie
    CSS["autocomplete.css"] -->|"estilo local"| App
    Tests["Tests"] -->|"verifica"| Trie
    Tests -->|"verifica"| Loader
```

### 8.2 Modelo de dados da Trie

```mermaid
classDiagram
    class App {
        +main(args)
        +start(stage)
        -updateSuggestions(prefix, trie, list, separator, status)
        -showLoadError()
    }
    class TermsLoader {
        +defaultTermsFile(workingDirectory)
        +load(file)
    }
    class Trie {
        -root: Node
        +insert(term)
        +suggest(prefix, limit)
        -collect(node, terms)
        -normalize(value)
    }
    class Node {
        -children: Map~Integer, Node~
        -term: String
    }
    App ..> TermsLoader : inicialização
    App ..> Trie : consulta
    TermsLoader ..> Trie : construção
    Trie *-- Node : raiz e descendentes
```

## 9. Fluxos

### 9.1 Execução ponta a ponta

O caminho principal começa pelo Makefile. Maven compila/resolução dependências e chama o plugin JavaFX, que inicia `App`. O aplicativo carrega a Trie antes de construir a janela. Mesmo quando o carregamento falha com `IOException`, `App.main` ainda chama `Application.launch`; `App.start` então exibe o diálogo e encerra sem montar a interface principal.

```mermaid
flowchart TD
    Command["make ou make run"] --> Maven["Maven: javafx:run"]
    Maven --> Main["App.main(args)"]
    Main --> Path["Escolher caminho do catálogo"]
    Path --> ValidPath{"Path válido?"}
    ValidPath -->|"Não"| InvalidPath["InvalidPathException não tratada"]
    InvalidPath --> End
    ValidPath -->|"Sim"| Load["TermsLoader.load(path)"]
    Load -->|"sucesso"| TrieReady["Manter Trie em memória"]
    Load -->|"IOException"| ErrorStored["Guardar loadError"]
    TrieReady --> Launch["Application.launch(args)"]
    ErrorStored --> Launch
    Launch --> Start["App.start(stage)"]
    Start --> HasError{"loadError definido?"}
    HasError -->|"Sim"| Dialog["Exibir diálogo de erro"]
    Dialog --> ExitError["Platform.exit()"]
    ExitError --> End([Processo encerrado])
    HasError -->|"Não"| BuildUI["Montar controles e localizar CSS"]
    BuildUI --> CSSFound{"CSS encontrado?"}
    CSSFound -->|"Não"| CSSFailure["IllegalStateException na inicialização"]
    CSSFailure --> End
    CSSFound -->|"Sim"| Show["Exibir janela e focar o campo"]
    Show --> Input["Aguardar digitação"]
    Input --> Blank{"Prefixo vazio ou só espaços?"}
    Blank -->|"Sim"| Initial["Ocultar lista e mostrar orientação"]
    Blank -->|"Não"| Query["Trie.suggest(prefix, 10)"]
    Query --> Found{"Há correspondências?"}
    Found -->|"Sim"| Results["Mostrar sugestões e contagem"]
    Found -->|"Não"| Empty["Ocultar lista e mostrar sem resultados"]
    Initial --> Input
    Results --> Input
    Empty --> Input
    Input --> Close["Pessoa fecha a janela"]
    Close --> End
```

O encerramento não grava termos nem estado: a Trie existe somente na memória do processo. `make compile` compila sem iniciar a janela e `make test` executa a classe de testes sem iniciar JavaFX. Falhas do Maven antes de iniciar `App.main` (por exemplo, dependência indisponível) pertencem ao build e não ao fluxo da interface.

### 9.2 Resolução e validação dos dados

```mermaid
flowchart TD
    Start([Início]) --> Args{"Há argumento?"}
    Args -->|"Sim"| Explicit["Usar o primeiro argumento como caminho"]
    Args -->|"Não"| Local["Procurar data/terms.txt no diretório de trabalho"]
    Local --> Exists{"Arquivo local existe?"}
    Exists -->|"Sim"| Read["Ler arquivo em UTF-8"]
    Exists -->|"Não"| Repo["Procurar tp3/data/terms.txt"]
    Repo --> RepoExists{"Arquivo do módulo existe?"}
    RepoExists -->|"Sim"| Read
    RepoExists -->|"Não"| Fallback["Manter o primeiro caminho candidato"]
    Fallback --> Read
    Explicit --> Read
    Read --> ReadOK{"Leitura terminou sem erro?"}
    ReadOK -->|"Não"| Error["Guardar loadError"]
    ReadOK -->|"Sim"| Lines["Ignorar linhas em branco e inserir as demais"]
    Lines --> HasTerms{"Há ao menos uma linha não vazia?"}
    HasTerms -->|"Não"| Error
    HasTerms -->|"Sim"| Launch["Chamar Application.launch(args)"]
    Error --> Launch
    Launch --> Start["App.start(stage)"]
    Start --> HasError{"loadError está definido?"}
    HasError -->|"Sim"| JavaFXError["Exibir diálogo e chamar Platform.exit()"]
    JavaFXError --> Exit([Encerrar sem janela de autocomplete])
    HasError -->|"Não"| Window["Montar e exibir janela"]
    Window --> Focus["Solicitar foco para o campo"]
    Focus --> Ready([Aguardar entrada])
```

**Observação sobre resolução:** se nenhum dos dois caminhos padrão existir, `defaultTermsFile` retorna o primeiro candidato (`data/terms.txt`). A tentativa de leitura desse caminho gera o erro explícito; não há fallback silencioso para lista vazia.

### 9.3 Consulta a cada alteração do campo

```mermaid
sequenceDiagram
    actor Pessoa
    participant UI as App / JavaFX
    participant Trie
    Pessoa->>UI: Digita, apaga ou altera o texto
    UI->>UI: Limpa a lista anterior
    alt Texto vazio ou só com espaços
        UI->>UI: Oculta lista e separador
        UI-->>Pessoa: Mostra orientação inicial
    else Texto não vazio
        UI->>Trie: suggest(prefixo, 10)
        Trie->>Trie: strip e lowercase(Locale.ROOT)
        Trie->>Trie: Percorre pontos de código do prefixo
        alt Algum nó do prefixo não existe
            Trie-->>UI: Lista vazia
            UI->>UI: Oculta lista e separador
            UI-->>Pessoa: Mostra "Nenhuma sugestão encontrada."
        else Nó do prefixo encontrado
            Trie->>Trie: Coleta os termos terminais descendentes
            Trie->>Trie: Ordena e aplica limite 10
            Trie-->>UI: Lista de correspondências
            UI->>UI: Atualiza lista, altura e contagem
            UI-->>Pessoa: Mostra sugestões
        end
    end
```

### 9.4 Máquina de estados da interface

```mermaid
stateDiagram-v2
    [*] --> Carregando
    Carregando --> ErroDeCarga: arquivo ausente, ilegível ou sem termos
    Carregando --> Inicial: catálogo carregado
    ErroDeCarga --> [*]: diálogo fechado / Platform.exit
    Inicial --> Inicial: prefixo vazio ou só espaços
    Inicial --> ComResultados: prefixo encontra termos
    Inicial --> SemResultados: prefixo não encontra termos
    ComResultados --> ComResultados: novo prefixo encontra termos
    ComResultados --> SemResultados: novo prefixo sem correspondência
    ComResultados --> Inicial: campo limpo
    SemResultados --> ComResultados: novo prefixo encontra termos
    SemResultados --> SemResultados: novo prefixo ainda sem correspondência
    SemResultados --> Inicial: campo limpo
```

## 10. Algoritmo, custo e limitações

Para um termo com `m` pontos de código:

1. A inserção normaliza o texto e segue/cria um filho por ponto de código.
2. O último nó recebe a forma original se ainda não for terminal. Inserções duplicadas não substituem a forma original.

Para um prefixo com `p` pontos de código e subárvore correspondente:

1. A consulta normaliza o prefixo e percorre até `p` arestas.
2. Se uma aresta não existir, a consulta termina com lista vazia.
3. Se o nó existir, percorre a subárvore, coleta os termos terminais, ordena os `k` resultados e seleciona os primeiros `min(limit, k)`.

O custo inclui o percurso de `p` pontos de código, a visita dos nós da subárvore e a ordenação dos `k` resultados. A ordenação faz comparações de texto, cujo custo depende também do comprimento dos termos. A implementação não interrompe a coleta quando já tem 10 resultados, portanto um prefixo amplo pode exigir percorrer todos os descendentes. A memória é proporcional ao número total de nós e ligações armazenados. Não há benchmark nem meta de latência medida; não se deve declarar uma garantia de desempenho numérica.

## 11. Requisitos não funcionais

- **RNF-01 — Localidade:** consulta e carregamento dos dados da aplicação não dependem de rede.
- **RNF-02 — Privacidade:** o prefixo não é transmitido, telemetrizado ou gravado pela aplicação.
- **RNF-03 — Separação:** JavaFX, carregamento de arquivo e lógica da Trie permanecem em responsabilidades distintas.
- **RNF-04 — Demonstrabilidade:** a estrutura de Trie deve continuar explícita e compreensível para apresentação acadêmica.
- **RNF-05 — Robustez:** falhas de leitura não podem ser convertidas silenciosamente em lista vazia.
- **RNF-06 — Compatibilidade:** Java 25 como alvo de compilação; OpenJFX 17.0.21 resolvido pelo Maven.
- **RNF-07 — Acessibilidade básica:** campo e lista possuem nomes acessíveis; textos de status são legíveis e podem quebrar linha.
- **RNF-08 — Interface:** é necessário ambiente gráfico. Execução headless não é um cenário suportado.
- **RNF-09 — Manutenção:** mudanças de normalização, ordenação, limite, dados ou fluxo devem atualizar especificação, testes e README.

## 12. Build, execução e testes

Executar os comandos a partir da raiz do repositório:

| Comando | Efeito |
|---|---|
| `make` | Alvo padrão: compila e inicia a aplicação com `javafx:run`. |
| `make run` | Inicia a aplicação via plugin JavaFX do Maven. |
| `make compile` | Compila as fontes e copia os recursos para `tp3/target/classes`. |
| `make test` | Compila fontes/testes e executa a classe principal `Tests`; não abre a janela. |
| `make clean` | Executa `mvn clean` e remove `tp3/bin`. |

O projeto usa diretórios convencionais definidos no POM (`tp3/src`, `tp3/test`, `tp3/resources`), não o layout Maven padrão `src/main/java`. O POM fixa o release Java, OpenJFX e os plugins de compilação, execução JavaFX e execução da classe `Tests`.

### 12.1 Cobertura automatizada existente

A classe `Tests` cobre:

- correspondência de prefixo, ordenação e busca sem diferenciar caixa;
- distinção de acentos;
- primeira forma de duplicatas e limites de resultado;
- limite zero, prefixo vazio, entradas nulas/brancas e limite negativo;
- leitura UTF-8, linhas em branco e erro para arquivo ausente/vazio;
- escolha do caminho padrão a partir da raiz do repositório e da pasta do módulo;
- carregamento do catálogo e sugestões de termos representativos;
- emissão dos passos de inserção, reutilização de nós e duplicatas;
- presença de mais de 1.000 termos únicos e conteúdo esperado do dataset.

Não há testes automatizados para interação visual JavaFX. A aparência, foco, digitação e diálogo de erro dependem de verificação manual em ambiente gráfico.

## 13. Critérios de conformidade

Uma mudança está conforme com esta especificação quando:

- preserva os contratos RF-01 a RF-16 ou registra explicitamente os requisitos que foram aprovados para mudar;
- atualiza os testes para cobrir qualquer mudança em normalização, duplicatas, ordenação, limite, carregamento ou estados da interface;
- distingue falha de carga de uma consulta válida sem correspondências;
- preserva a atualização durante a digitação e os estados inicial, com resultados e sem resultados;
- mantém o build alinhado ao alvo Java 25, ao OpenJFX do POM e aos comandos documentados;
- não introduz integração remota ou escopo fora do produto sem aprovação;
- mantém esta especificação, [decisions.md](./decisions.md) e o [README](../tp3/README.md) consistentes.

## 14. Limitações e pontos para decisão futura

- O limite visual é 10, mas todos os termos sob o prefixo são coletados e ordenados antes do corte.
- A Trie é reconstruída a cada inicialização; não há atualização de dados enquanto a aplicação está aberta.
- A lista é sintética e não tem ranking, significado semântico ou estatística de frequência.
- Diferenças NFC/NFD não são normalizadas.
- O método usa `toLowerCase(Locale.ROOT)`; não há regra adicional de locale ou de equivalência linguística.
- A seleção de uma linha não executa ação.
- Os testes automatizados não exercitam a janela, estilos, acessibilidade por leitor de tela ou diálogo visual.
- Não há instalador nem distribuição autocontida; o ambiente deve ter JDK, Maven e interface gráfica.
- Mudanças futuras de comportamento devem ser aprovadas pelo grupo/docente quando afetarem escopo acadêmico; em seguida, atualizar [decisions.md](./decisions.md), esta especificação, os testes e o [README](../tp3/README.md).
