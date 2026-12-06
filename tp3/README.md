# Autocompletar com Trie

Aplicação desktop simples em Java para demonstrar sugestões locais por prefixo usando uma Trie. A aplicação não é um mecanismo de busca real e não acessa a internet nem utiliza IA.

A especificação funcional e técnica está em [system-specification.md](../.specs/system-specification.md).

## Requisitos

- JDK 17 ou superior.
- GNU Make.
- Swing, incluído no JDK.

## Compilar e executar

Na raiz do repositório, rode:

```sh
make
```

O alvo padrão compila a aplicação e abre a janela. Para compilar sem iniciar a interface:

```sh
make compile
```

Por padrão, os termos são lidos de `tp3/data/terms.txt`, um termo por linha em UTF-8. O arquivo incluído contém mais de 2.100 consultas genéricas de demonstração sobre temas cotidianos. A lista é sintética e não representa dados ou estatísticas coletados do Google. Para usar outro arquivo local, execute a aplicação informando o caminho a partir da pasta `tp3`:

```sh
cd tp3 && java -cp bin App caminho/para/termos.txt
```

Um arquivo ausente, ilegível ou sem termos válidos impede a inicialização e gera uma mensagem de erro.

## Testes automatizados

Na raiz do repositório, compile e execute os testes automatizados:

```sh
make test
```

Os testes não requerem framework nem dependências externas.

Para remover as classes compiladas:

```sh
make clean
```

## Regras iniciais

- A busca ignora diferenças entre maiúsculas e minúsculas e preserva diferenças de acentos.
- Espaços no início e no fim do prefixo/termo são removidos; espaços internos são mantidos.
- Prefixo vazio não mostra sugestões.
- Termos duplicados após normalização são exibidos uma vez, preservando a primeira forma cadastrada.
- As sugestões são apresentadas em ordem alfabética, com limite de 10.

Essas regras são defaults provisórios registrados em [decisions.md](../.specs/decisions.md) e podem ser ajustados conforme os requisitos finais do grupo/docente.
