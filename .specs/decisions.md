# Decisões iniciais do produto

Estas escolhas permitem desenvolver a primeira versão enquanto requisitos finais do grupo ou do docente não são confirmados. São defaults provisórios e podem ser alterados quando houver uma decisão explícita; qualquer alteração deve atualizar os testes e a documentação correspondentes.

1. **Plataforma:** aplicação desktop em JavaFX, com identidade visual própria e sem integração remota. A camada Trie e o carregamento de dados continuam independentes da interface.
2. **Compatibilidade:** usar Java 25 LTS (`maven.compiler.release=25`), a versão LTS mais recente solicitada para o projeto.
3. **Dados locais:** arquivo UTF-8 `tp3/data/terms.txt`, um termo por linha; linhas vazias são ignoradas. A aplicação não acessa a rede.
4. **Entrada:** remover espaços no início e no fim do termo/prefixo; manter espaços internos, permitindo pesquisas com mais de uma palavra.
5. **Comparação:** ignorar diferenças entre maiúsculas e minúsculas usando `Locale.ROOT`, mas preservar a distinção de acentos.
6. **Duplicatas:** termos equivalentes após a normalização são armazenados uma única vez; a primeira forma cadastrada é a exibida.
7. **Sugestões:** prefixo vazio não retorna sugestões; os resultados são ordenados alfabeticamente, sem diferenciar caixa, e a interface exibe no máximo 10.
8. **Build e dependências:** Maven resolve OpenJFX `17.0.21`; GNU Make continua oferecendo os comandos de compilação, execução, testes e limpeza. Maven é requisito de desenvolvimento, não uma biblioteca embutida no código.
9. **Testes:** manter os testes automatizados Java existentes sem framework de terceiros; Maven compila o teste e executa sua classe principal.
10. **Falha de dados:** arquivo ausente, ilegível ou sem termos válidos impede a inicialização e deve gerar mensagem explícita; não deve ser confundida com uma consulta sem resultados.
