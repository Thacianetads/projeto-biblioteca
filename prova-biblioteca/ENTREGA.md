# ENTREGA — Prova Prática Transações | Biblioteca (Java)
# 1. Decisões técnicas:
As regras de negócio ficaram concentradas na classe LibraryService, enquanto a interação com o usuário e a exibição das informações continuam sob responsabilidade da camada cli, seguindo a organização já existente.

As principais decisões foram:

- Disponibilidade de exemplares: implementei o cálculo de livros disponíveis considerando a quantidade total cadastrada.
- Busca de livros: implementei uma busca por título, autor e gênero, sem diferenciar letras maiúsculas de minúsculas e ignorando acentos. Para isso, utilizei Normalizer e Locale.ROOT, evitando dependências externas.
- Empréstimos e devoluções: centralizei as validações no LibraryService, incluindo prazo de 14 dias, limite de três empréstimos ativos por membro, bloqueio de novos empréstimos para membros com devoluções atrasadas e verificação de disponibilidade.
- Consulta de empréstimos por membro: implementei a consulta dos empréstimos ativos, apresentando o livro, a data prevista para devolução e a situação do empréstimo.
- Também optei por utilizar Optional nas validações de IDs e nas consultas de livros e membros, evitando trabalhar diretamente com valores nulos.

# 2. Alterações realizadas no projeto:
Na classe LibraryService, implementei os métodos:

- availableCopies(): calcula a quantidade de exemplares disponíveis.
- search(): realiza buscas sem distinção de acentos ou letras maiúsculas e minúsculas.
- borrow(): valida as regras de negócio e registra novos empréstimos.
- returnBook(): identifica devoluções realizadas com atraso.
- memberLoansSummary(): apresenta os empréstimos ativos e suas respectivas situações.

Na classe Main, implementei o tratamento dos comandos buscar, emprestar, devolver e membro, além de atualizar o comando listar para apresentar a quantidade de exemplares disponíveis.

# 3. O que ficou de fora:
As quatro tarefas obrigatórias foram contempladas na implementação apresentada.

Os itens bônus não foram priorizados nesta entrega:

- Testes automatizados: não foram ampliados nesta etapa. Seria importante adicionar testes unitários para as principais regras de negócio, especialmente limites de empréstimos, atrasos, disponibilidade e devoluções.

# 4. O que faria diferente com mais tempo
Com mais tempo, priorizaria a evolução da implementação nos seguintes pontos:

- Testes unitários: criaria testes para os cenários de sucesso e recusa de empréstimos e devoluções, garantindo que as regras de negócio continuem funcionando após futuras alterações.

- Persistência dos dados: implementaria o armazenamento dos empréstimos em arquivo, garantindo que as informações não fossem perdidas ao encerrar o programa.

- Criar relatório de atrasos: implementaria um comando atrasados para mostrar todos os empréstimos vencidos, agrupados por membro.Também poderia mostrar quantos dias cada empréstimo está atrasado.

# 5. Considerações finais
A implementação buscou priorizar a legibilidade, a separação de responsabilidades e a aplicação correta das regras de negócio.

Procurei utilizar recursos nativos do Java 25, sem adicionar bibliotecas externas.

O principal objetivo foi entregar uma solução funcional, coerente com a arquitetura existente e que pudesse ser facilmente compreendida, testada e evoluída.
