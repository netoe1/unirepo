# Autocompletar com Trie

Aplicação desktop simples em JavaFX para demonstrar sugestões locais por prefixo usando uma Trie. A aplicação não é um mecanismo de busca real e não acessa a internet nem utiliza IA.

A especificação funcional e técnica está em [system-specification.md](../.specs/system-specification.md).
As decisões vigentes estão em [decisions.md](../.specs/decisions.md); princípios e contexto acadêmico estão em [constitution.md](../.specs/constitution.md) e [enunciado.md](../.specs/enunciado.md).

## Requisitos

- JDK 25 (LTS) ou superior.
- GNU Make.
- Maven 3.9 ou superior; OpenJFX 17.0.21 é resolvido automaticamente pelo Maven.

## Instalar o Maven

O Maven compila e executa o projeto e baixa o JavaFX configurado nele. GNU Make não substitui o Maven. Instale o Maven 3.9 ou superior conforme seu sistema:

**Ubuntu/Debian**

```sh
sudo apt update
sudo apt install maven
```

**Fedora**

```sh
sudo dnf install maven
```

**Windows** (PowerShell com WinGet)

```powershell
winget install --id Apache.Maven -e
```

**macOS** (com Homebrew)

```sh
brew install maven
```

Depois da instalação, feche e reabra o terminal e confira as versões:

```sh
mvn -version
java -version
```

O Maven precisa mostrar a versão 3.9 ou superior e usar o JDK 25 ou superior. Maven não instala o JDK. Se o gerenciador do seu sistema instalar uma versão antiga do Maven, siga o [guia oficial de instalação do Apache Maven](https://maven.apache.org/install.html).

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
cd tp3 && mvn javafx:run -Djavafx.args="caminho/para/termos.txt"
```

Na primeira execução, Maven baixa os módulos OpenJFX declarados em `tp3/pom.xml`. GNU Make continua sendo a interface recomendada para compilar e executar.

Um arquivo ausente, ilegível ou sem termos válidos impede a inicialização e gera uma mensagem de erro.

## Visualizar o carregamento da Trie

Durante o carregamento, uma cena de inicialização mostra:

- o termo atual sendo inserido;
- o progresso entre os termos válidos do catálogo;
- o caminho de caracteres normalizado;
- nós novos em azul e nós reutilizados em cinza;
- o marcador `FIM` quando o nó atual representa o término de um termo.

A visualização acompanha o carregamento real da Trie; ela não usa dados separados nem substitui a
implementação da estrutura. Ao terminar o carregamento, a mesma janela passa para o autocomplete.

## Visualizar o grafo durante a pesquisa

Ao digitar um prefixo, o painel à direita destaca na Trie:

- a raiz e os nós existentes percorridos pelo prefixo;
- o nó que não existe, quando o prefixo não possui caminho na Trie;
- os próximos ramos disponíveis a partir do nó atual;
- nós terminal em verde e nós intermediários em cinza ou azul claro.

O grafo mostra até 12 ramos diretos do nó consultado e não altera a consulta, que continua limitada a
10 sugestões pela lógica existente.

## Testes automatizados

Na raiz do repositório, compile e execute os testes automatizados:

```sh
make test
```

Os testes não requerem framework de testes externo; Maven compila a aplicação e executa a classe `Tests`.

## Como a Trie gera sugestões

A Trie guarda os termos como caminhos de caracteres: cada nó representa um ponto de código e os nós finais indicam que um termo completo termina ali. Para sugerir opções, o programa percorre a Trie pelo prefixo digitado e, se esse caminho existir, coleta os termos completos descendentes. A lista é ordenada alfabeticamente e limitada a 10 opções.

Por exemplo, ao digitar `receita de bolo`, a Trie percorre esse prefixo e pode sugerir `receita de bolo de cenoura`. A aplicação não compara o prefixo percorrendo linearmente todo o arquivo nem realiza uma pesquisa na web.

Para remover as saídas de compilação:

```sh
make clean
```

## Regras implementadas

- A busca ignora diferenças entre maiúsculas e minúsculas e preserva diferenças de acentos.
- Espaços no início e no fim do prefixo/termo são removidos; espaços internos são mantidos.
- A Trie não remove acentos nem normaliza equivalências Unicode NFC/NFD.
- Prefixo vazio não mostra sugestões.
- Termos duplicados após normalização são exibidos uma vez, preservando a primeira forma cadastrada.
- As sugestões são apresentadas em ordem alfabética, com limite de 10.
- Não há busca aproximada, ranking por relevância ou persistência entre execuções.

Essas regras são as decisões vigentes registradas em [decisions.md](../.specs/decisions.md). Mudanças aprovadas pelo grupo/docente devem atualizar a especificação, os testes e esta documentação.
