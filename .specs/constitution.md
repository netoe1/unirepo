# Constituição do projeto

## Propósito

Construir, no TP3 de Algoritmos e Classificação de Dados (ACD), uma aplicação desktop simples em Java que demonstre o uso de uma Trie para autocompletar termos cadastrados localmente. Enquanto a pessoa digita um prefixo, a aplicação apresenta palavras ou pesquisas que começam com esse prefixo.

A aplicação é um protótipo acadêmico local. Não é um mecanismo de busca real e não usa serviços de busca, internet, inteligência artificial ou modelos de linguagem.

## Princípios obrigatórios

### 1. A Trie deve ser central e demonstrável

- A Trie é a estrutura de dados responsável por localizar candidatos por prefixo; não deve ser substituída por uma busca linear na coleção de termos como implementação principal do autocomplete.
- A implementação deve tornar compreensíveis a inserção de termos e a consulta de prefixos, para que o grupo possa explicar a estrutura e seu papel na aplicação.
- A lógica da Trie deve ser separada da interface desktop, permitindo testá-la sem iniciar a interface.
- Regras de normalização, comparação, limite e ordenação de sugestões só devem ser definidas após serem especificadas. A decisão adotada deve ser consistente e documentada.

### 2. Funcionamento local e escopo controlado

- Os termos sugeridos devem estar disponíveis localmente, em uma fonte de dados incluída ou fornecida com o projeto.
- Nenhum fluxo da aplicação deve depender de rede, API externa, mecanismo de busca remoto, IA ou modelo de linguagem.
- Não adicionar persistência de termos, pesquisa sem prefixo, correção ortográfica ou outras funcionalidades que não sejam necessárias ao autocomplete e à demonstração acadêmica, salvo aprovação explícita de escopo.
- Manter a experiência e a implementação simples, apropriadas a um trabalho prático de disciplina.

### 3. Java e interface desktop

- Implementar a aplicação em Java, respeitando a versão de JDK e as ferramentas que forem confirmadas para o ambiente do projeto.
- A aplicação deve permitir digitar um prefixo e visualizar sugestões correspondentes, atualizadas durante a digitação.
- A tecnologia específica da interface, os requisitos de execução e a forma de empacotamento devem ser definidos e registrados antes de orientar a implementação. Quando ainda não houver resposta do responsável pelo projeto, escolher defaults simples e reversíveis, registrar que são decisões provisórias e evitar dependências adicionais sem necessidade.
- A interface não deve conter a implementação da Trie nem duplicar suas regras de consulta.

### 4. Comportamento correto e previsível

- Uma sugestão só pode ser exibida se corresponder ao prefixo conforme as regras de comparação aprovadas.
- O estado sem correspondências deve ser tratado claramente, sem apresentar termos que não correspondam.
- Casos como prefixo vazio, diferenças entre maiúsculas e minúsculas, acentos, entradas repetidas e quantidade máxima de sugestões devem ter comportamento definido, coberto por testes e documentado antes de serem considerados concluídos.
- Erros ao carregar os dados locais devem ser visíveis e tratados de modo explícito; não apresentar uma lista vazia como se o carregamento tivesse sido bem-sucedido.

### 5. Testes automatizados e retroalimentação

- Cada feature deve incluir ou atualizar testes automatizados para o comportamento novo e para os comportamentos existentes que poderiam regredir.
- Após implementar cada feature, executar os testes pertinentes; quando apropriado ao escopo, executar também a suíte de regressão mais abrangente disponível.
- Se houver falha, investigar a saída e a causa, corrigir o problema quando relacionado à mudança e executar novamente os testes afetados. Não declarar a feature concluída com base somente na escrita de testes ou na inspeção do código.
- Não remover, enfraquecer ou ignorar testes para mascarar falhas. Se não houver testes automatizados ou não for possível executá-los, registrar essa limitação e as verificações realizadas.

### 6. Documentação e apresentação acadêmica

- Documentar como compilar e executar a aplicação usando as ferramentas realmente configuradas no projeto.
- Descrever a origem dos termos locais, o comportamento de autocomplete e as regras de consulta efetivamente implementadas.
- Manter explicação suficiente para demonstrar como a Trie organiza e encontra termos por prefixo, sem alegar que a aplicação é um buscador real ou usa IA.

### 7. Simplicidade e manutenção

- Priorizar uma solução básica, correta e fácil de entender e manter em vez de uma implementação excessivamente complexa.
- Escrever código legível, com responsabilidades claras e abstrações apenas quando necessárias ao problema.
- Evitar dependências desnecessárias; justificar novas dependências pelo benefício concreto que trazem ao projeto.
- Manter testes automatizados adequados ao comportamento implementado, sem trocar qualidade de testes por complexidade ou volume.

## Fluxo de trabalho

Antes de cada feature, ler estas regras e as especificações existentes, inspecionar o estado e a estrutura do repositório e localizar os módulos, fluxos e testes afetados. Preservar alterações preexistentes e seguir as convenções já adotadas.

Se um requisito ainda não estiver decidido e houver mais de uma interpretação que altere o comportamento do produto ou a arquitetura, solicitar esclarecimento. Se não houver resposta e o trabalho puder avançar com segurança, registrar uma escolha simples, reversível e provisória antes de implementá-la. Implementar em mudanças pequenas, validar com testes automatizados e incorporar o resultado dessa validação antes de avançar.

## Critérios de conformidade

Uma mudança está em conformidade quando respeita o propósito e os princípios acima, prioriza uma solução simples e legível, evita dependências sem justificativa, não amplia o escopo sem aprovação, tem testes adequados executados e informa claramente os resultados, limitações e decisões pendentes.
