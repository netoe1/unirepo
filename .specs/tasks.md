# Plano de tasks

As tasks estão ordenadas por dependência. As decisões de produto e de ambiente da Task 1 precisam ser registradas antes de implementar os componentes que dependem delas. Não marcar uma task como concluída apenas porque o código foi escrito: os critérios e testes indicados também precisam ser verificados.

> **Nota de status:** esta lista é o histórico do trabalho, não a fonte isolada dos requisitos vigentes. A proposta inicial de Swing/Java 17 foi substituída pela T9 (JavaFX) e pela decisão posterior de compilar para Java 25. Para o comportamento atual, consulte [system-specification.md](./system-specification.md) e [decisions.md](./decisions.md).

## Fase 1 — Definições e base do projeto

### T1 — Definir requisitos e decisões pendentes

> Decisões iniciais da interface em Swing foram substituídas pela migração JavaFX aprovada e concluída na T9.

**Depende de:** nenhuma.

- [x] Definir Java 17 como alvo inicial, para qualquer sistema operacional com JDK e ambiente gráfico compatíveis; o ambiente atual possui JDK 25 e permite compilar com `--release 17`.
- [x] Usar Swing, incluído no JDK, para evitar dependência adicional na primeira versão.
- [x] Definir janela com campo de entrada, lista de sugestões e estados para campo vazio e ausência de resultados.
- [x] Definir consulta sem diferenciar maiúsculas/minúsculas, preservando distinção de acentos; remover espaços periféricos; não sugerir para prefixo vazio; ignorar linhas vazias e duplicatas; ordenar alfabeticamente e exibir até 10 sugestões.
- [x] Usar arquivo UTF-8 `data/terms.txt`, um termo por linha, com exemplos em português; erros de leitura devem ser apresentados explicitamente.
- [x] Usar `javac`/`java` e testes Java sem framework externo, evitando dependências de build/teste na primeira versão.
- [x] Registrar as escolhas provisórias em `.specs/decisions.md` e os requisitos detalhados em `.specs/system-specification.md`; revisar se o grupo ou o docente definir requisitos diferentes.

**Critérios de conclusão:** decisões iniciais estão registradas e podem ser revistas; nenhuma decisão implica acesso à internet ou uso de IA.

### T2 — Preparar estrutura Java e execução de testes

**Depende de:** T1.

- [x] Adequar a estrutura do projeto à organização Java existente, preservando o ponto de entrada `App`.
- [x] Definir compilação com `javac --release 17` e execução com `java`.
- [x] Definir testes Java executáveis sem dependências externas e um comando reproduzível, documentados no README.
- [x] Executar a compilação da aplicação e a suíte inicial após a implementação dos testes.

**Critérios de conclusão:** uma pessoa consegue compilar e executar a aplicação e os testes usando as instruções registradas; não foram adicionadas dependências sem justificativa.

## Fase 2 — Lógica de autocomplete

### T3 — Implementar a Trie

**Depende de:** T1 e T2.

- [x] Definir uma API pequena para inserir termos e consultar termos por prefixo, independente da interface.
- [x] Representar nós, caminhos de caracteres e marcação de término de termo de forma clara e compatível com as regras aprovadas.
- [x] Implementar a busca do nó correspondente ao prefixo e a coleta de termos completos a partir desse nó.
- [x] Aplicar de forma consistente as regras aprovadas para comparação, duplicatas, prefixo vazio, ordenação e limite de resultados.
- [x] Evitar busca linear como mecanismo principal de consulta.
- [x] Basear a implementação da Trie no protótipo [`TriePrototipo.java`](../tp3/src/TriePrototipo.java), adaptando-o para a API, os nós e os recursos de visualização usados pela aplicação.

**Critérios de conclusão:** a consulta retorna somente termos completos que correspondem ao prefixo pelas regras especificadas; a Trie pode ser usada sem abrir a interface.

### T4 — Testar Trie e regras de prefixo

**Depende de:** T3.

- [x] Criar testes automatizados para inserção e consulta de prefixos com resultados, incluindo termos em que um termo também é prefixo de outro.
- [x] Cobrir ausência de resultados, entradas repetidas e os limites/regras definidos na T1 (incluindo prefixo vazio, caixa, acentos, ordem e limite, quando aplicáveis).
- [x] Executar os testes da Trie e a suíte de regressão configurada.
- [x] Investigar qualquer falha, corrigir a causa e repetir os testes pertinentes antes de prosseguir.

**Critérios de conclusão:** testes relevantes passam; as regras observáveis da consulta estão demonstradas por testes, sem depender de interface gráfica.

## Fase 3 — Dados e interface desktop

### T5 — Fornecer e carregar termos locais

**Depende de:** T1, T2 e T3.

- [x] Criar ou incluir a fonte local de termos definida na T1, sem introduzir acesso à rede.
- [x] Implementar o carregamento e a inserção dos termos na Trie, mantendo essa responsabilidade fora da interface.
- [x] Tratar arquivo ausente, formato inválido ou falha de leitura de modo explícito, de acordo com o comportamento especificado.
- [x] Adicionar testes para carregamento válido e para estados de erro aplicáveis.
- [x] Executar os testes relacionados e a suíte de regressão; investigar falhas e repetir os testes após correções.

**Critérios de conclusão:** a aplicação inicializa a Trie a partir dos dados locais aprovados, e erros de carregamento não são apresentados como uma busca válida sem resultados.

### T6 — Construir interface de autocomplete

**Depende de:** T1, T2, T3 e T5.

- [x] Implementar a janela desktop com campo de entrada e área/lista de sugestões segundo a experiência aprovada.
- [x] Atualizar sugestões durante a digitação, consultando a Trie e respeitando as regras e o limite definidos.
- [x] Apresentar claramente os estados inicial, com sugestões e sem correspondências.
- [x] Manter a lógica da Trie e do carregamento de dados fora dos componentes de interface.
- [x] Executar os testes automatizados pertinentes após a implementação; compilar a aplicação e confirmar que a janela permanece aberta no smoke check.
- [x] Verificar manualmente a digitação e a atualização das sugestões na janela.
- [x] Investigar falhas, corrigir a causa e repetir os testes pertinentes; não restaram falhas nos testes executados.

**Critérios de conclusão:** ao digitar, a interface apresenta apenas sugestões válidas para o prefixo; a ausência de resultados e erros definidos têm apresentação apropriada.

## Fase 4 — Integração, documentação e entrega

### T7 — Validar o fluxo integrado

**Depende de:** T4, T5 e T6.

- [x] Verificar o fluxo completo de inicialização, carregamento local, digitação, consulta à Trie e atualização das sugestões (digitação verificada manualmente na T6; carregamento e consulta integrados cobertos por teste).
- [x] Acrescentar testes de integração automatizados para os limites entre carregamento, consulta e apresentação que sejam testáveis no projeto (carregador–Trie automatizado; interação visual verificada manualmente na T6).
- [x] Executar primeiro os testes mais próximos das alterações e, em seguida, a suíte de regressão adequada ao escopo (`make test` executa a suíte completa, incluindo o novo caso integrado).
- [x] Investigar cada falha, corrigir defeitos relacionados à implementação e executar novamente os testes afetados e a regressão; não houve falhas.
- [x] Confirmar que a aplicação funciona sem conexão de rede e que não contém integração com busca externa, IA ou modelos de linguagem (fontes sem clientes ou imports de rede; dados locais).

**Critérios de conclusão:** fluxo principal e erros do carregador foram verificados; resultados dos testes e limitações da interação gráfica estão registrados.

### T8 — Documentar execução e demonstração acadêmica

**Depende de:** T7.

- [x] Atualizar o README com pré-requisitos confirmados, comandos reais para compilar, testar e executar, e localização dos dados locais.
- [x] Explicar, em nível adequado à apresentação, como a Trie organiza os termos e como uma consulta percorre o prefixo e encontra sugestões.
- [x] Descrever as regras de consulta efetivamente implementadas e quaisquer limitações conhecidas.
- [x] Conferir que a documentação não descreve a aplicação como buscador real nem atribui a ela recursos de internet ou IA que não possui.
- [x] Fazer uma verificação final seguindo os passos documentados e registrar os comandos executados e seus resultados; T9 revalidou `make clean`, `make compile`, `make test` e a execução de `make`.

**Critérios de conclusão:** outra pessoa consegue reproduzir a execução e compreender a aplicação e o papel da Trie sem depender de instruções não documentadas.

## Fase 5 — Migração visual JavaFX

### T9 — Migrar a interface para JavaFX com visual de busca minimalista

**Estado:** aprovada pelo pedido “faça o T9”.

**Depende de:** T1, T2, T3, T4, T5 e T6.

- [x] Aprovar os requisitos visuais genéricos e os limites de identidade, sem marca ou reprodução pixel-perfect do Google.
- [x] Adotar OpenJFX 17.0.21 via Maven, mantendo comandos de build, teste e execução no Makefile.
- [x] Atualizar `.specs/decisions.md` de Swing para JavaFX e registrar as dependências/build escolhidos.
- [x] Substituir a janela Swing por uma janela JavaFX centralizada, com título próprio, campo destacado e sugestões abaixo dele.
- [x] Preservar carregamento local, regras de prefixo, normalização, estados da interface e limite atual de 10 resultados.
- [x] Atualizar README, decisões e especificação com a implementação.
- [x] Executar `make test` e a suíte de regressão pertinente.
- [x] Executar o app em ambiente gráfico e verificar manualmente os estados inicial, com sugestões, sem resultados e erro de carregamento.
- [x] Revalidar a integração e a documentação das tasks T7 e T8 após a migração.

**Critérios de conclusão:** migração JavaFX executável pelo Makefile, regras preservadas, testes passando e estados visuais conferidos manualmente.

## Fase 6 — Visualização do carregamento da Trie

### T10 — Mostrar a construção da Trie passo a passo

**Estado:** aprovada pelo pedido “execute”.

**Depende de:** T3, T5 e T9.

- [x] Emitir eventos de inserção independentes de JavaFX a partir da Trie.
- [x] Propagar os eventos pelo carregador sem alterar o comportamento da API existente.
- [x] Mostrar o progresso, o termo atual e a estrutura acumulada da Trie em uma árvore navegável durante o carregamento.
- [x] Reutilizar os nós compartilhados, expandir o ramo atual e marcar os términos de termos.
- [x] Preservar a troca para o autocomplete após a carga e o diálogo de erro em caso de falha.
- [x] Executar testes automatizados da visualização.
- [x] Atualizar especificação, decisões e README com o fluxo aprovado.
- [ ] Confirmar manualmente o painel gráfico em ambiente de usuário.

## Fase 7 — Grafo da Trie durante a pesquisa

### T11 — Mostrar o grafo conforme o usuário pesquisa

**Depende de:** T3, T6 e T10.

- [x] Expor por meio da Trie um snapshot do caminho do prefixo e dos ramos diretos.
- [x] Atualizar o painel lateral em cada alteração do campo.
- [x] Destacar caminho encontrado, caminho inexistente e nós terminal.
- [x] Limitar os ramos exibidos para manter o painel legível.
- [ ] Executar smoke check gráfico da pesquisa.
- [ ] Registrar a verificação visual no ambiente do usuário.
