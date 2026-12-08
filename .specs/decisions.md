# Decisões de produto e técnicas

Este arquivo registra decisões vigentes do protótipo. Requisitos e fluxos completos estão em [system-specification.md](./system-specification.md); princípios obrigatórios estão em [constitution.md](./constitution.md). A lista de tarefas conserva as decisões históricas que foram substituídas.

## Decisões vigentes

| Tema | Decisão | Motivo / consequência |
|---|---|---|
| Produto | Aplicação desktop acadêmica para autocomplete local por prefixo usando Trie. | Demonstra diretamente uma estrutura estudada em ACD; não se apresenta como buscador real. |
| Interface | JavaFX com layout e identidade visual próprios. | Atende à solicitação aprovada para a interface; Trie e carregador continuam sem dependência de JavaFX. |
| Plataforma Java | JDK 25 LTS ou superior; compilação direcionada a Java 25 (`maven.compiler.release=25`). | Alinha o alvo de compilação à LTS mais recente escolhida para o projeto. Quem usa JDK anterior não compila o projeto. |
| Interface gráfica | OpenJFX 17.0.21, obtido pelo Maven. | JavaFX não vem incluído no JDK; Maven resolve os módulos necessários ao build e execução. |
| Build | GNU Make expõe `make`, `make compile`, `make test` e `make clean`; Maven executa as tarefas configuradas no POM. | Mantém comandos curtos e reproduzíveis. Não há Maven Wrapper; o ambiente deve fornecer Maven 3.9 ou superior. |
| Catálogo | Arquivo local UTF-8 `tp3/data/terms.txt`, uma entrada por linha. | É incluído no repositório, editável pelo grupo e não requer serviço externo. |
| Resolução do caminho | Argumento inicial, quando informado, seleciona o arquivo. Sem argumento, procurar `data/terms.txt` no diretório de trabalho e depois `tp3/data/terms.txt`. | Permite executar tanto pela pasta do módulo quanto pela raiz do repositório e permite catálogo alternativo. |
| Linhas em branco | Ignoradas; se não restar nenhuma linha não vazia, a inicialização falha explicitamente. | Distingue erro de dados de uma consulta legítima sem correspondências. |
| Normalização | Remover espaços brancos periféricos com `strip()`; manter espaços internos; converter para minúsculas com `Locale.ROOT`. | Torna a busca insensível a caixa sem depender do locale da máquina. |
| Acentos e Unicode | Preservar acentos; não aplicar normalização NFC/NFD. | Evita introduzir equivalências não aprovadas; representações Unicode distintas podem permanecer distintas. |
| Duplicatas | Uma chave equivalente após lowercase é armazenada uma vez; a primeira forma inserida, já sem espaços periféricos, é a exibida. | Evita opções duplicadas sem perder a apresentação da primeira ocorrência. |
| Resultados | Ordenação pela forma normalizada e depois pela forma original; prefixo vazio não retorna catálogo; limite da interface é 10. | Mantém resultado previsível e evita despejar todo o dataset com o campo vazio. |
| Estados visuais | Orientação para campo vazio, lista e contagem para resultados, mensagem explícita sem resultados, diálogo para falha de carga. | Mantém distintos o estado inicial, uma consulta válida sem correspondência e uma falha de inicialização. |
| Visualização de carga | Mostrar uma árvore navegável acumulada, com o termo atual, o progresso, o ramo atual expandido e nós terminais marcados enquanto a Trie é construída. | Demonstra a inserção real e o compartilhamento de nós sem acoplar a Trie ao JavaFX. |
| Visualização da busca | Atualizar um grafo lateral a cada alteração do prefixo, mostrando a raiz, o caminho existente, ramos diretos e nó inexistente. | Torna demonstrável o percurso da consulta sem montar uma árvore completa nem substituir a ordem ou o limite das sugestões. |
| Interação de sugestão | Selecionar uma linha não executa pesquisa nem modifica o campo ou catálogo. | O escopo atual é demonstrar sugestão, não implementar um fluxo de pesquisa. |
| Testes | Testes Java executáveis na classe `Tests`, sem JUnit ou framework de teste externo. | Mantém os contratos de Trie/carregamento validáveis sem abrir a UI. A UI continua exigindo verificação manual. |
| Dados de demonstração | Consultas sintéticas de temas cotidianos em português; não representam buscas coletadas ou frequência real. | Evita sugerir origem ou significado estatístico que o projeto não possui. |

## Limites que não são decisões de produto

- Não há acesso à internet, integração com buscadores, telemetria, IA ou modelo de linguagem.
- Não há persistência da Trie, CRUD de termos, ranking, busca aproximada ou pesquisa por substring.
- A Trie coleta e ordena todos os terminais sob o prefixo antes de aplicar o limite. O limite de 10 controla a saída, não o número de nós visitados.
- O build pode acessar a internet na primeira resolução de dependências Maven/OpenJFX; a aplicação em execução usa somente o catálogo local.
- A aplicação requer ambiente gráfico; execução headless não é suportada.

## Revisão de decisões

Se uma alteração afetar escopo, comportamento visível, normalização, fonte de dados ou dependências:

1. Registrar a decisão aprovada nesta tabela.
2. Atualizar os requisitos e fluxos em [system-specification.md](./system-specification.md).
3. Atualizar os testes relacionados e executá-los.
4. Atualizar [tp3/README.md](../tp3/README.md) se os passos de uso ou pré-requisitos mudarem.
5. Preservar em [tasks.md](./tasks.md) o histórico de implementação; não reescrever decisões históricas como se fossem sempre vigentes.
