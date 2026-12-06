# Especificação do sistema — Autocomplete local com Trie

## 1. Objetivo e estado desta especificação

Este documento descreve os requisitos funcionais, os limites, a arquitetura e os critérios de verificação da versão atual do protótipo acadêmico do TP3 de Algoritmos e Classificação de Dados (ACD). A seção 15 registra a migração visual para JavaFX, aprovada e implementada na T9.

O documento foi escrito a partir do código em `tp3/src/`, dos testes em `tp3/test/`, da lista local em `tp3/data/terms.txt`, das decisões registradas em [decisions.md](./decisions.md), dos princípios em [constitution.md](./constitution.md) e do [enunciado do TP3](./enunciado.md). As decisões de interface e de comportamento descritas aqui são os defaults atuais do projeto; continuam sujeitas à validação do grupo e do docente.

Esta aplicação demonstra autocomplete por prefixo usando uma Trie. Ela **não** é um mecanismo de busca real: não consulta o Google, não acessa a internet, não recebe dados de serviços externos e não usa IA ou modelos de linguagem.

## 2. Escopo do produto

### 2.1 Incluído

- Aplicação desktop Java com interface JavaFX e identidade visual própria.
- Carregamento, na inicialização, de termos locais armazenados em arquivo de texto UTF-8.
- Inserção dos termos em uma Trie em memória.
- Consulta de sugestões enquanto a pessoa digita um prefixo.
- Exibição de até 10 termos correspondentes e de mensagens para os estados inicial e sem resultados.
- Testes automatizados executáveis sem framework de terceiros.
- Build e execução por Makefile, com Maven resolvendo OpenJFX.

### 2.2 Fora do escopo

- Pesquisa na web ou integração com Google, APIs, serviços externos ou internet.
- Ranking por popularidade, frequência, relevância ou perfil de usuário.
- Sugestões geradas por IA, correção ortográfica ou correspondência aproximada.
- Cadastro ou edição de termos pela interface, persistência de alterações ou sincronização.
- Pesquisa por palavras contidas no meio do termo; a consulta é por prefixo.
- Garantia de que a lista representa tendências, frequência ou consultas reais de usuários.

## 3. Atores e ambiente

| Ator | Responsabilidade |
|---|---|
| Pessoa usuária | Digitar um prefixo e consultar as sugestões exibidas na janela. |
| Mantenedor do projeto | Atualizar `tp3/data/terms.txt`, compilar, executar testes e preservar as regras deste documento. |

### 3.1 Ambiente de execução

- JDK 25 (LTS) ou superior. A compilação é direcionada a Java 25 pelo Maven Compiler Plugin.
- GNU Make para os comandos documentados no repositório.
- Maven 3.9 ou superior para resolver OpenJFX 17.0.21 e executar os alvos do Makefile.
- Ambiente desktop com suporte gráfico para abrir a janela JavaFX.
- A aplicação usa OpenJFX; os testes continuam sem framework de testes de terceiros.

## 4. Requisitos funcionais

| ID | Requisito | Verificação principal |
|---|---|---|
| RF-01 | Ao iniciar sem argumentos, o programa deve procurar `data/terms.txt` a partir do diretório de trabalho; se não existir, deve procurar `tp3/data/terms.txt`. | Teste `termsLoaderResolvesDefaultPathFromProjectOrRepositoryRoot`. |
| RF-02 | Se houver um primeiro argumento de linha de comando, ele deve ser usado como caminho do arquivo de termos, em preferência à resolução padrão. Caminhos relativos são relativos ao diretório de trabalho; argumentos adicionais não são utilizados. | Execução com arquivo alternativo; comportamento implementado em `App.main`. |
| RF-03 | O carregador deve ler o arquivo como UTF-8, ignorar linhas em branco e inserir cada linha não vazia na Trie. | Teste `termsLoaderReadsUtf8AndSkipsBlankLines`. |
| RF-04 | Um arquivo inexistente, ilegível ou sem linhas não vazias deve impedir a inicialização normal e produzir uma mensagem explícita de erro. | Teste `termsLoaderReportsMissingOrEmptyFiles`; conferir o diálogo de inicialização. |
| RF-05 | A Trie deve armazenar termos completos e permitir consulta por prefixo sem percorrer linearmente uma lista de termos como mecanismo principal. | Testes de consulta da Trie e `termsLoaderBuildsTrieForGenericQueries`. |
| RF-06 | A consulta deve ignorar diferenças entre maiúsculas e minúsculas usando `Locale.ROOT`, preservando a forma original do primeiro termo inserido. | Testes `trieSuggestsSortedCaseInsensitiveMatches` e `trieHandlesDuplicatesAndLimits`. |
| RF-07 | A consulta deve preservar diferenças de acentos. Não deve remover acentos nem fazer equivalência canônica Unicode. | Teste `triePreservesAccentDistinctions`. |
| RF-08 | Espaços no início e no fim do prefixo e do termo devem ser removidos; espaços internos devem ser mantidos. | Testes da Trie e do carregador. |
| RF-09 | Termos equivalentes após conversão para minúsculas devem aparecer uma única vez; a primeira forma inserida deve ser a forma apresentada. | Testes `trieHandlesDuplicatesAndLimits` e `termsLoaderReadsUtf8AndSkipsBlankLines`. |
| RF-10 | Um prefixo vazio, contendo apenas espaços ou sem correspondências deve resultar em lista vazia. | Testes `trieHandlesEmptyAndInvalidInputs` e `trieSuggestsSortedCaseInsensitiveMatches`. |
| RF-11 | A interface JavaFX deve consultar a Trie após mudanças no campo de texto e apresentar no máximo 10 sugestões em ordem alfabética. | Teste `trieCapsSuggestionsAtRequestedLimit`; verificação manual registrada na T9. |
| RF-12 | A interface deve mostrar orientação inicial com o campo vazio, sugestões quando encontradas e mensagem clara quando não houver correspondências. | Verificação manual dos estados da janela. |
| RF-13 | O conjunto incluído deve conter mais de 1.000 termos únicos sem diferenciar caixa e exemplos de buscas cotidianas. | Teste `termsDatasetContainsMoreThanOneThousandUniqueTerms`. |
| RF-14 | A API da Trie deve rejeitar termo/prefixo nulo, termo vazio ou composto apenas por espaços e limite negativo; limite zero deve retornar lista vazia. | Testes `trieHandlesEmptyAndInvalidInputs` e `trieHandlesDuplicatesAndLimits`. |
| RF-15 | Após carregar o arquivo local, termos de busca representativos devem poder ser encontrados por prefixo na Trie. | Teste de integração `termsLoaderBuildsTrieForGenericQueries`. |

## 5. Regras de negócio e normalização

1. Um termo é uma linha não vazia no arquivo local. Espaços internos fazem parte do termo; espaços periféricos são removidos pela Trie.
2. `String.toLowerCase(Locale.ROOT)` é aplicado tanto na inserção quanto na consulta. Assim, por exemplo, `Casa` e `casa` são equivalentes para busca.
3. A aplicação não remove acentos. `cafe` e `café` são termos distintos.
4. Não é feita normalização Unicode NFC/NFD. Caracteres visualmente iguais em representações Unicode diferentes podem não corresponder.
5. Se o mesmo termo for inserido novamente após a normalização, a Trie conserva a primeira forma exibível inserida.
6. O prefixo vazio não retorna todos os termos. Na interface, o estado vazio permanece como orientação para digitar.
7. Os resultados são ordenados pela forma em minúsculas e, em caso de empate, pela forma original; a interface limita a exibição a 10.
8. A lista atual contém consultas sintéticas de temas cotidianos. Ela não é uma amostra estatística nem uma exportação de consultas reais do Google.

## 6. Interface e estados observáveis

| Estado | Condição | Apresentação |
|---|---|---|
| Inicial | Campo vazio ou contendo somente espaços. | Lista vazia e mensagem “Digite um prefixo para ver sugestões.” |
| Com sugestões | O prefixo encontra um ou mais termos. | Até 10 sugestões e contagem singular/plural no status. |
| Sem resultados | O prefixo não encontra termos. | Lista vazia e mensagem “Nenhuma sugestão encontrada.” |
| Falha ao carregar | O arquivo não pode ser lido ou não contém termos não vazios. | Diálogo de erro; a janela de autocomplete não é aberta. |

A lista é atualizada por um listener da propriedade `textProperty` do `TextField` JavaFX. A seleção visual de uma sugestão não executa uma busca nem altera os dados; a aplicação apenas apresenta sugestões locais.

## 7. Dados e contrato do arquivo

| Propriedade | Especificação |
|---|---|
| Caminho padrão no módulo | `tp3/data/terms.txt` (resolvido como `data/terms.txt` quando o diretório de trabalho já é `tp3`). |
| Codificação | UTF-8. |
| Formato | Um termo ou consulta por linha; não há cabeçalho, delimitador ou formato tabular. |
| Linhas vazias | Ignoradas. |
| Duplicatas | Deduplicadas pela Trie sem diferenciar caixa; a primeira forma inserida é mantida. |
| Fonte | Dados estáticos incluídos no repositório e editáveis pelo mantenedor. |
| Conteúdo atual | Mais de 2.100 consultas genéricas sintéticas em português, cobrindo assuntos cotidianos. |
| Rede/telemetria | Nenhuma leitura ou transmissão remota. |

Não há validação de domínio ou limite de tamanho das linhas. Qualquer linha não vazia é tratada como termo de busca.

## 8. Arquitetura e responsabilidades

| Componente | Responsabilidade | Não deve fazer |
|---|---|---|
| `App` | Resolver o caminho de entrada, iniciar a aplicação JavaFX, construir a janela e encaminhar cada prefixo à Trie. | Implementar armazenamento ou percurso da Trie, ler diretamente todas as linhas do arquivo ou consultar serviços externos. |
| `TermsLoader` | Resolver o caminho padrão e ler o arquivo UTF-8; criar a Trie e inserir as linhas válidas. | Apresentar interface ou mascarar falhas de leitura como lista vazia. |
| `Trie` | Inserir termos, localizar o nó do prefixo, coletar termos descendentes e ordenar/limitar resultados. | Acessar arquivos, JavaFX, rede ou persistência. |
| `Node` interno | Guardar filhos indexados por ponto de código e o termo completo quando o nó marcar o fim de um termo. | Ser exposto como API pública. |
| `Tests` | Verificar comportamento da Trie, carregamento, caminhos de dados e requisitos mínimos da lista. | Depender de abrir uma janela gráfica ou de serviços externos. |

### 8.1 Visão de componentes

```mermaid
flowchart LR
    U["Pessoa usuária"] -->|"digita prefixo"| A["App / JavaFX"]
    A -->|"consulta"| T["Trie"]
    T -->|"até 10 resultados"| A
    A -->|"mostra sugestões ou status"| U
    F[("terms.txt local")] --> L["TermsLoader"]
    L -->|"insere linhas"| T
```

### 8.2 Estrutura interna simplificada

```mermaid
classDiagram
    class App {
        +main(args)
        +start(stage)
        -updateSuggestions(prefix, trie, list, status)
        -showLoadError()
    }
    class TermsLoader {
        +defaultTermsFile(workingDirectory)
        +load(file)
    }
    class Trie {
        +insert(term)
        +suggest(prefix, limit)
        -collect(node, terms)
        -normalize(value)
    }
    class Node {
        -children: Map~Integer, Node~
        -term: String
    }
    App ..> TermsLoader : carrega dados
    App ..> Trie : consulta prefixos
    TermsLoader ..> Trie : insere termos
    Trie *-- Node : raiz e descendentes
```

## 9. Fluxos principais

### 9.1 Inicialização e carregamento

```mermaid
flowchart TD
    S([Início]) --> A{"Foi informado um caminho?"}
    A -->|"Sim"| C["Usar o primeiro argumento"]
    A -->|"Não"| D["Procurar data/terms.txt no diretório atual"]
    D --> E{"Arquivo padrão existe?"}
    E -->|"Sim"| G["Ler arquivo UTF-8"]
    E -->|"Não"| F["Procurar tp3/data/terms.txt"]
    F --> H{"Arquivo alternativo existe?"}
    H -->|"Sim"| G
    H -->|"Não"| I["Manter o primeiro caminho para falhar explicitamente"]
    C --> G
    I --> G
    G --> J{"Leitura produziu erro?"}
    J -->|"Sim"| K["Mostrar diálogo de erro"]
    K --> X([Encerrar sem abrir a janela])
    J -->|"Não"| L["Ignorar linhas em branco e inserir as demais na Trie"]
    L --> M{"Existe ao menos uma linha não vazia?"}
    M -->|"Não"| K
    M -->|"Sim"| N["Abrir janela JavaFX"]
    N --> O([Aguardar entrada da pessoa usuária])
```

### 9.2 Consulta durante a digitação

```mermaid
sequenceDiagram
    actor Pessoa
    participant UI as App / JavaFX
    participant Trie
    Pessoa->>UI: Digita ou altera o prefixo
    UI->>Trie: suggest(prefixo, 10)
    Trie->>Trie: remove espaços periféricos e converte para minúsculas
    alt Prefixo vazio
        Trie-->>UI: Lista vazia
        UI-->>Pessoa: Orientação para digitar
    else Prefixo não vazio
        Trie->>Trie: Percorre os pontos de código do prefixo
        alt Caminho não encontrado
            Trie-->>UI: Lista vazia
            UI-->>Pessoa: Nenhuma sugestão encontrada
        else Nó do prefixo encontrado
            Trie->>Trie: Coleta termos descendentes
            Trie->>Trie: Ordena e limita o resultado
            Trie-->>UI: Até 10 termos correspondentes
            UI-->>Pessoa: Lista e contagem de sugestões
        end
    end
```

## 10. Comportamento e custo da Trie

1. A inserção converte o termo para minúsculas e percorre seus pontos de código, criando nós filhos quando necessário. O nó final guarda a primeira forma original do termo.
2. A consulta normaliza o prefixo da mesma maneira e percorre a Trie até o nó que representa o prefixo. Se algum filho não existir, retorna lista vazia.
3. A partir do nó encontrado, a implementação percorre os descendentes para coletar termos completos, ordena os resultados e retorna no máximo o limite informado.
4. Para um prefixo de comprimento `p` e `k` termos descendentes, o custo da consulta é proporcional ao percurso do prefixo, à visita dos nós/termos descendentes e à ordenação (`O(p + nós_visitados + k log k)`). O limite de 10 restringe o tamanho retornado à interface, mas atualmente a coleta e a ordenação dos candidatos precedem o corte.
5. A implementação usa memória proporcional ao número de nós e caracteres distintos em todos os termos. Não existe persistência da Trie entre execuções; ela é reconstruída do arquivo local a cada início.

## 11. Requisitos não funcionais

- **RNF-01 — Localidade:** consulta, carregamento e sugestões funcionam sem conexão com a internet.
- **RNF-02 — Privacidade:** nenhuma consulta digitada é enviada, armazenada ou compartilhada pela aplicação.
- **RNF-03 — Compatibilidade:** compilar para Java 25 com OpenJFX 17.0.21 resolvido pelo Maven; manter os testes sem framework externo.
- **RNF-04 — Legibilidade:** manter a lógica de dados separada da interface e a implementação da Trie explícita para fins acadêmicos.
- **RNF-05 — Robustez:** falhas de leitura devem ser mostradas explicitamente; não devem ser apresentadas como busca válida sem resultados.
- **RNF-06 — Manutenibilidade:** regras que alterem comparação, acentuação, limite ou fonte dos termos devem atualizar especificação, testes e README juntos.
- **RNF-07 — Desempenho:** não há meta de latência medida. A consulta limita a quantidade exibida, mas pode visitar e ordenar todos os termos sob um prefixo frequente.
- **RNF-08 — Interface:** requer ambiente gráfico; execução em modo headless não é um cenário suportado.

## 12. Build, execução e verificação

Os comandos são executados na raiz do repositório:

| Comando | Resultado esperado |
|---|---|
| `make` | Compila e inicia a janela JavaFX por meio do plugin Maven, resolvendo `data/terms.txt` a partir de `tp3`. |
| `make compile` | Compila as fontes Java para Java 25 e copia recursos para `tp3/target/classes`. |
| `make test` | Compila fontes e testes com Maven e executa a classe `Tests`, sem abrir a interface gráfica. |
| `make clean` | Remove os diretórios de saída `tp3/target` e `tp3/bin`. |

Os testes atuais cobrem: correspondência e ordenação sem diferenciar caixa; preservação de acentos; duplicatas e limites; prefixo vazio e entradas inválidas; quantidade, unicidade e exemplos da lista; integração do carregamento do catálogo com buscas reais de demonstração na Trie; resolução do caminho padrão; leitura UTF-8 e linhas em branco; arquivo ausente ou sem termos.

## 13. Critérios de aceitação da versão atual

- [x] `make` compilou e abriu a janela JavaFX a partir da raiz; o smoke check foi encerrado manualmente após validar a interface.
- [x] `make compile` compila as fontes da aplicação.
- [x] `make test` conclui sem falhas e confirma mais de 1.000 termos únicos.
- [x] A digitação na janela atualiza resultados e apresenta corretamente os estados inicial, com resultados, sem resultados e falha de carregamento (verificação manual da T9).
- [x] A inicialização não depende de acesso remoto e a lista local não é apresentada como estatística real do Google.
- [x] Erros de leitura do arquivo não são tratados como consulta sem resultados.

A verificação manual dos estados da janela JavaFX e da digitação foi realizada na T9. O processo Maven permanece ativo enquanto a janela está aberta; fechá-la manualmente encerrou o smoke check com código 143. A interação visual não é automatizada pela suíte.

## 14. Revisão de consistência e pendências

- A escolha do autocomplete com Trie está alinhada ao propósito acadêmico e a uma das sugestões explícitas do enunciado.
- A lista atual com mais de 2.100 entradas é local e sintética; sua escala não muda o escopo para um mecanismo de busca real.
- O limite visual de 10 sugestões coincide com a constante da interface e com as regras em `decisions.md`.
- O plugin JavaFX executa `App` a partir do diretório do projeto `tp3`, consistente com a busca padrão de `data/terms.txt`.
- A distinção de acentos e o tratamento de duplicatas coincidem com o código e os testes atuais; não se presume equivalência de formas Unicode compostas/decompostas.
- A interface gráfica não tem teste automatizado de interação. Os estados inicial, com resultados, sem resultados e erro de carregamento foram verificados manualmente na T9.
- A suíte automatiza erros do carregador; a apresentação visual do diálogo de erro não tem teste automatizado.
- Requisitos que o grupo ou o docente alterar devem ser refletidos primeiro neste documento e em `decisions.md`, e então na implementação, nos testes e na documentação de execução.

## 15. Interface JavaFX — busca local genérica

**Estado:** aprovada pelo pedido “faça o T9” e implementada. A interface atual usa JavaFX; a identidade permanece própria e genérica.

### 15.1 Objetivo

Foi substituída somente a camada visual Swing por uma janela desktop JavaFX que lembra, de forma genérica, a simplicidade de uma página de busca: conteúdo centralizado, um campo de texto destacado e sugestões locais logo abaixo. A Trie, o arquivo de termos, a consulta por prefixo e as regras da seção 5 foram mantidos.

A referência ao Google significa apenas inspiração em padrões comuns de interface de busca. A implementação tem identidade própria: não usa nome, logotipo, wordmark, ícones exclusivos, composição pixel a pixel nem imita exatamente a paleta do Google. O protótipo continua sendo local e não aparenta executar uma pesquisa na web.

### 15.2 Requisitos da implementação

| ID | Requisito | Critério de aceite |
|---|---|---|
| P-UI-01 | A janela de autocomplete é implementada com JavaFX, substituindo os componentes Swing da tela anterior. | A janela principal e seus controles são JavaFX; `Trie` e `TermsLoader` continuam independentes de JavaFX. |
| P-UI-02 | O conteúdo principal deve formar uma coluna central, com nome neutro do protótipo, campo de entrada amplo e lista de sugestões alinhada logo abaixo. | O layout permanece legível ao redimensionar a janela e não reproduz uma captura ou composição exata de um serviço existente. |
| P-UI-03 | O campo deve ter borda discreta e cantos arredondados, placeholder em português e foco visual claro. O fundo deve ser claro e neutro, com realce sutil para a sugestão sob o cursor/foco. | O estilo é consistente, legível e próprio; não depende de recursos carregados da internet. |
| P-UI-04 | A lista deve parecer visualmente conectada ao campo (como um painel suspenso de autocomplete) e mostrar até 10 sugestões locais em ordem alfabética. | As sugestões continuam obedecendo às regras atuais da Trie e ao limite de 10. |
| P-UI-05 | A interface deve preservar os estados vazio, com sugestões, sem resultados e falha ao carregar, com mensagens em português. | Campo vazio não lista o catálogo; consulta sem resultado não apresenta sugestões irrelevantes; erro de arquivo continua explícito. |
| P-UI-06 | Digitar, apagar ou alterar o prefixo deve atualizar as sugestões sem um botão de busca ou envio para um servidor. | Cada alteração consulta a Trie local; nenhuma ação inicia busca externa. |
| P-UI-07 | A seleção visual de uma sugestão não deve introduzir navegação, pesquisa web ou persistência. | Clicar ou navegar pela lista não inicia comportamento fora do autocomplete já especificado. |
| P-UI-08 | O nome e a identidade visual devem ser próprios do projeto. | Não há marca, logotipo, wordmark ou reprodução pixel-perfect do Google. |

### 15.3 Esboço funcional da janela

O diagrama representa hierarquia e posicionamento aproximados, não dimensões em pixels nem um mockup final:

```mermaid
flowchart TB
    subgraph Stage["Janela desktop JavaFX"]
        direction TB
        Space["Espaço livre para manter o conteúdo centralizado"]
        Title["Título neutro do protótipo"]
        Search["Campo amplo: digite um prefixo"]
        Suggestions["Painel alinhado ao campo: até 10 sugestões"]
        Status["Orientação inicial, contagem ou mensagem sem resultados"]
        Space --> Title --> Search --> Suggestions --> Status
    end
```

### 15.4 Fluxo de interação

```mermaid
sequenceDiagram
    actor Pessoa
    participant FX as Interface JavaFX
    participant Trie
    Pessoa->>FX: Digita, apaga ou altera o prefixo
    FX->>Trie: suggest(prefixo, 10)
    alt Prefixo vazio
        Trie-->>FX: Lista vazia
        FX-->>Pessoa: Mantém orientação inicial
    else Prefixo não vazio
        Trie->>Trie: Localiza prefixo, coleta, ordena e limita
        alt Foram encontradas correspondências
            Trie-->>FX: Até 10 sugestões locais
            FX-->>Pessoa: Atualiza painel abaixo do campo
        else Nenhuma correspondência
            Trie-->>FX: Lista vazia
            FX-->>Pessoa: Exibe mensagem de ausência de resultados
        end
    end
```

### 15.5 Build e verificação

- JavaFX/OpenJFX não está incluído no JDK. Maven resolve os módulos OpenJFX 17.0.21 declarados em `tp3/pom.xml`.
- GNU Make continua oferecendo `make`, `make compile`, `make test` e `make clean`; Maven é requisito de build.
- `Trie`, `TermsLoader`, `tp3/data/terms.txt` e os testes de lógica mantêm seus contratos.
- O README, este documento e `decisions.md` foram atualizados junto com a implementação; os testes de lógica foram mantidos e a nova janela foi conferida manualmente.
- O ambiente de execução continua precisando de interface gráfica. Testes automatizados não exigem servidor de busca nem conexão de rede; a interação visual foi conferida manualmente.

### 15.6 Registro de aprovação e conclusão

- [x] O solicitante aprovou a interpretação visual genérica, sem marca nem reprodução pixel-perfect, ao solicitar a T9.
- [x] O solicitante aprovou a migração de Swing para JavaFX e a dependência/runtime JavaFX ao solicitar a T9.
- [x] Estratégia adotada para a T9: OpenJFX 17.0.21 via Maven, mantendo GNU Make como interface de comandos.
- [x] A implementação preserva as regras de consulta, passa na regressão e foi verificada manualmente na janela.

O desenho e a estratégia de dependências podem ser revistos pelo grupo ou pelo docente, desde que especificação, implementação, testes e documentação sejam atualizados em conjunto.
