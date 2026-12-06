# Instruções para agentes

## Contexto antes de implementar

O propósito está definido em `.specs/constitution.md` e `.specs/enunciado.md`: uma aplicação desktop simples em Java para autocompletar termos locais usando uma Trie. Não presuma funcionalidades, arquitetura, framework ou comandos de teste além do que estiver documentado no repositório.

Antes de propor ou implementar uma feature:

1. Leia este arquivo e procure orientações e especificações existentes, incluindo `README`, documentação, diretórios de especificação e instruções locais relevantes.
2. Examine a estrutura do repositório e identifique a tecnologia, os pontos de entrada, os módulos relacionados e os padrões já usados.
3. Localize o comportamento atual que a feature afetará: código, chamadas, telas ou endpoints relacionados e testes existentes. Entenda como esses elementos se conectam antes de escolher onde alterar.
4. Verifique o estado do repositório. Preserve alterações preexistentes e limite as mudanças ao escopo solicitado.
5. Se o objetivo ou um comportamento necessário não estiver especificado e houver mais de uma interpretação razoável, peça esclarecimento antes de tomar uma decisão que altere o produto.

Essa etapa de entendimento e localização é obrigatória para cada feature nova, mesmo quando a mudança parecer pequena. Siga os padrões e as ferramentas encontrados no projeto; não introduza dependências ou estrutura paralela sem necessidade.

## Implementação e retroalimentação de features

Trate cada feature como um ciclo de retroalimentação: entender o contexto existente, implementar uma alteração pequena e coerente, validar o resultado e usar o que a validação revelou para corrigir a implementação.

- Preserve o comportamento existente fora do escopo da feature e considere os componentes e fluxos que dependem do trecho alterado.
- Ao terminar a implementação de cada feature, acrescente ou atualize testes automatizados que cubram o comportamento novo e os comportamentos existentes que poderiam regredir.
- Inclua casos de sucesso e, quando aplicável, limites, entradas inválidas e estados de erro relevantes à mudança.
- Prefira os testes e ferramentas já adotados pelo repositório. Não substitua testes existentes por verificações mais fracas para obter uma aprovação.

## Testes de regressão: execução obrigatória

Depois de implementar cada feature, execute os testes automatizados; não basta escrever os testes ou afirmar que deveriam passar.

1. Descubra os comandos de teste documentados ou configurados no projeto e execute primeiro o conjunto mais diretamente relacionado à mudança.
2. Execute também a suíte de regressão mais abrangente disponível que seja adequada ao escopo, especialmente quando a mudança atravessar módulos ou alterar comportamento compartilhado.
3. Confira o resultado real dos comandos, incluindo falhas, erros de compilação ou testes ignorados. Não declare validação concluída com base apenas em inspeção do código.
4. Se um teste falhar, examine a mensagem e o contexto, determine a causa e corrija a implementação quando a falha tiver sido introduzida pela feature. Se a falha apontar um defeito no teste, confirme a expectativa correta antes de ajustar o teste.
5. Após corrigir, execute novamente o teste que falhou e os testes de regressão pertinentes. Repita investigação, correção e execução até que os testes aplicáveis passem ou exista um bloqueio real.
6. Não esconda falhas, não remova ou enfraqueça testes para fazer a suíte passar e não atribua automaticamente uma falha ao estado anterior sem evidência.

Se não houver testes automatizados ou não for possível executá-los, informe isso claramente, explique o motivo e registre quais verificações foram ou não realizadas. Não apresente uma feature como plenamente validada quando os testes necessários não foram executados.

## Ao concluir

Resuma a feature e os arquivos ou áreas afetados. Informe os comandos de teste executados e seus resultados; identifique explicitamente qualquer falha preexistente comprovada, teste não executado ou bloqueio que permaneça.
