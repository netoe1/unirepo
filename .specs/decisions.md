# Decisões iniciais do produto

Estas escolhas permitem desenvolver a primeira versão enquanto requisitos finais do grupo ou do docente não são confirmados. São defaults provisórios e podem ser alterados quando houver uma decisão explícita; qualquer alteração deve atualizar os testes e a documentação correspondentes.

1. **Plataforma:** aplicação desktop em Java com Swing, sem dependências externas.
2. **Compatibilidade:** compilar para Java 17 (`javac --release 17`). O ambiente de desenvolvimento disponível tem JDK 25.
3. **Dados locais:** arquivo UTF-8 `tp3/data/terms.txt`, um termo por linha; linhas vazias são ignoradas. A aplicação não acessa a rede.
4. **Entrada:** remover espaços no início e no fim do termo/prefixo; manter espaços internos, permitindo pesquisas com mais de uma palavra.
5. **Comparação:** ignorar diferenças entre maiúsculas e minúsculas usando `Locale.ROOT`, mas preservar a distinção de acentos.
6. **Duplicatas:** termos equivalentes após a normalização são armazenados uma única vez; a primeira forma cadastrada é a exibida.
7. **Sugestões:** prefixo vazio não retorna sugestões; os resultados são ordenados alfabeticamente, sem diferenciar caixa, e a interface exibe no máximo 10.
8. **Testes:** testes automatizados executáveis com `javac` e `java`, sem framework externo na primeira versão.
9. **Falha de dados:** arquivo ausente, ilegível ou sem termos válidos impede a inicialização e deve gerar mensagem explícita; não deve ser confundida com uma consulta sem resultados.
