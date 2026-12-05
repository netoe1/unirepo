# Trabalho Prático 3 (TP3) - Algoritmos e Classificação de Dados (ACD)

## Projeto prático de programação envolvendo B-Trees e Tries

O TP3 consiste em um projeto prático de programação que envolve a construção de uma aplicação que faça uso de pelo menos uma das estruturas de árvores estudadas no componente de ACD: **Árvores B (B-Trees) e Tries**.

Este trabalho será realizado em duplas (excepcionalmente, trios) e terá peso de **14% na média**.

Como mencionado, o uso das estruturas em árvores estudadas no componente deverá ser contextualizado em uma aplicação exemplo a ser definida pelos(as) discentes de cada grupo. Assim, a aplicação escolhida empregará pelo menos uma das estruturas citadas - Árvores B e Tries. Os(as) discentes do grupo deverão definir um domínio de problema em que a solução (aplicação) deve empregar a(s) estrutura(s) escolhida(s).

Deverá ocorrer a apresentação da solução, considerando desde seus requisitos, o projeto de solução e a solução construída. O trabalho TP3 será computado como atividade EaD, com carga horária vinculada de **5 horas**. O trabalho deverá ser apresentado pelo(s) discente(s) para o docente e, preferencialmente, também para a turma, conforme cronograma do componente.

## Aspectos importantes do trabalho

- A aplicação exemplo escolhida deve ser simples, mas, ao mesmo tempo, deve ser clara a empregabilidade da estrutura estudada naquele domínio de problema.
- Para a estrutura Árvores B (B-Tree), usa-se como referência principal o livro de Cormen et al. (2024), que descreve B-Trees a partir de uma perspectiva mais abstrata usando pseudocódigo. Porém, exemplos de código de uma implementação simplificada (modelo UML e slides), baseados em materiais do GeeksforGeeks (propriedades, busca, inserção e remoção) e no livro de Cormen et al. (2024), foram disponibilizados no Moodle da disciplina. Também há o livro de Ziviani (2012), além do próprio site dessa referência, que apresenta slides e códigos Java sobre essa estrutura de dados.
- Para o tema Tries, utiliza-se o livro de Sedgewick e Wayne (2011), além de slides e códigos Java (e exemplo de entrada) disponíveis no site do livro.

## Sugestões de domínio de problema

### 1. B-Tree - Cadastro de matrícula e nome

Implementar um cadastro simples de dados de matrícula e nome, mantendo os dados em uma Árvore B e lidando com a gravação e a recuperação de dados em/de arquivos. O valor para matrícula pode ser limitado a um valor máximo, assim como o número máximo de caracteres utilizado para o nome.

### 2. B-Tree - Cadastro de palavras em inglês

Implementar uma B-Tree para realizar o cadastro de palavras na língua inglesa, incluindo a classificação da palavra (como verbo, substantivo, adjetivo etc.) e, para alguns casos, exemplos de uso da palavra. O arquivo `CambridgeWords` poderia ser usado como base de informações para a geração da árvore (o documento original menciona que esse arquivo também está disponível junto aos materiais).

### 3. Trie - Verificador de digitação de palavras em inglês

Implementar um verificador de digitação de palavras em inglês, podendo utilizar o arquivo `CambridgeWords` como uma lista de palavras válidas da língua inglesa.

Outra alternativa de arquivo com uma lista mais longa de palavras válidas em inglês seria `words.txt`, disponível em:

- https://github.com/dwyl/english-words

### 4. Trie - Autocomplete

Implementar um autocomplete que, dado o trecho inicial (prefixo) de uma palavra, sugira alternativas ao usuário. Os arquivos-base poderiam ser os mesmos do item anterior.

## Observações gerais

O docente da disciplina fica à disposição dos grupos para discutir dúvidas sobre o trabalho, inclusive para auxiliar na definição do domínio de problema a ser escolhido. Procurem consultar o professor para discutir seu trabalho.

## Referências

- **CORMEN, Thomas H. et al.** *Algoritmos: teoria e prática*. 4. ed. Rio de Janeiro: GEN LTC, 2024. ISBN 9788595159914. Disponível na biblioteca digital da UNIPAMPA.
- **ZIVIANI, Nivio.** *Projeto de algoritmos com implementações em JAVA e C++*. São Paulo: Cengage Learning, 2012. ISBN 9788522108213. Disponível em: https://integrada.minhabiblioteca.com.br/#/books/9788522108213/.
- **SEDGEWICK, Robert; WAYNE, Kevin.** *Algorithms*. 4th ed. Boston, MA: Pearson Education, 2011. Disponível em: https://archive.org/details/algorithhms-4th-edition-by-robert-sedgewick-kevin-wayne/.
