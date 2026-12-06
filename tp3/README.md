# Autocompletar com Trie

Aplicação desktop simples em Java para demonstrar sugestões locais por prefixo usando uma Trie. A aplicação não é um mecanismo de busca real e não acessa a internet nem utiliza IA.

## Requisitos

- JDK 17 ou superior.
- Swing, incluído no JDK.

## Compilar e executar

Na pasta `tp3`, compile as classes:

```sh
javac --release 17 -encoding UTF-8 -d bin src/*.java
```

Inicie a aplicação a partir da pasta `tp3`:

```sh
java -cp bin App
```

Por padrão, os termos são lidos de `data/terms.txt`, um termo por linha em UTF-8. O arquivo incluído contém mais de 2.100 consultas genéricas de demonstração sobre temas cotidianos. A lista é sintética e não representa dados ou estatísticas coletados do Google. Se iniciar a aplicação a partir da raiz do repositório, ela também procura `tp3/data/terms.txt`. Para usar outro arquivo local:

```sh
java -cp bin App caminho/para/termos.txt
```

Um arquivo ausente, ilegível ou sem termos válidos impede a inicialização e gera uma mensagem de erro.

## Testes automatizados

Na pasta `tp3`, compile a aplicação e os testes e execute a suíte:

```sh
javac --release 17 -encoding UTF-8 -d bin src/*.java test/*.java
java -cp bin Tests
```

Os testes não requerem framework nem dependências externas.

## Regras iniciais

- A busca ignora diferenças entre maiúsculas e minúsculas e preserva diferenças de acentos.
- Espaços no início e no fim do prefixo/termo são removidos; espaços internos são mantidos.
- Prefixo vazio não mostra sugestões.
- Termos duplicados após normalização são exibidos uma vez, preservando a primeira forma cadastrada.
- As sugestões são apresentadas em ordem alfabética, com limite de 10.

Essas regras são defaults provisórios registrados em [decisions.md](../.specs/decisions.md) e podem ser ajustados conforme os requisitos finais do grupo/docente.
