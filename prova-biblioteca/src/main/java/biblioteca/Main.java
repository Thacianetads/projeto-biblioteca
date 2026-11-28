package biblioteca;

import biblioteca.cli.Command;
import biblioteca.cli.Console;
import biblioteca.data.Library;
import biblioteca.model.Book;
import biblioteca.service.LibraryService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public final class Main {

    public static void main(String[] args) {
        LibraryService service = new LibraryService(new Library());
        Scanner scanner = new Scanner(System.in);

        Console.title("Biblioteca");
        Console.info("Digite 'ajuda' para ver os comandos, 'sair' para encerrar.");

        while (true) {
            System.out.print("\n> ");
            if (!scanner.hasNextLine()) {
                return;
            }

            Optional<Command> parsed = Command.parse(scanner.nextLine());
            if (parsed.isEmpty()) {
                continue;
            }
            Command command = parsed.get();

            switch (command.name()) {
                case "ajuda" -> showHelp();
                case "listar" -> showCatalog(service);
                case "buscar" -> searchBooks(command, service);
                case "emprestar" -> borrowBook(command, service);
                case "devolver" -> returnBook(command, service);
                case "membro" -> showMemberLoans(command, service);
                case "sair" -> {
                    Console.info("Até mais.");
                    return;
                }
            }
        }
    }

    private static void showHelp() {
        Console.title("Comandos");
        Console.table(
                List.of("comando", "o que faz"),
                List.of(
                        List.of("listar", "mostra o acervo"),
                        List.of("buscar <termo>", "procura por título, autor ou gênero"),
                        List.of("emprestar <livro> <membro>", "empresta um exemplar a um membro"),
                        List.of("devolver <livro> <membro>", "devolve um exemplar"),
                        List.of("membro <id>", "mostra os empréstimos de um membro"),
                        List.of("ajuda", "mostra esta lista"),
                        List.of("sair", "encerra o programa")));
    }

    /**
     * Comando de referência: se ficar em dúvida sobre estilo, copie o que está
     * aqui.
     *
     * <p>TODO (Tarefa 1): hoje a tabela mostra quantos exemplares a biblioteca
     * tem no total. Ela precisa mostrar quantos estão disponíveis agora. Veja o
     * enunciado.
     */
    private static void showCatalog(LibraryService service) {
        Console.title("Acervo");

        List<List<String>> rows = new ArrayList<>();
        for (Book book : service.catalog()) {
        rows.add(List.of(
                String.valueOf(book.id()),
                book.title(),
                book.author(),
                book.genre(),
                String.valueOf(book.copies()),
                String.valueOf(service.availableCopies(book))
            ));
        }

        Console.table(List.of("id", "título", "autor", "gênero", "exemplares", "livres"), rows);
    }

    private static void searchBooks(Command command, LibraryService service) {

    Optional<String> term = command.argument(0);

    if (term.isEmpty()) {
        Console.error("informe um termo para buscar");
        return;
    }

    List<Book> books = service.search(term.get());

    if (books.isEmpty()) {
        Console.info("nenhum livro encontrado.");
        return;
    }

    List<List<String>> rows = new ArrayList<>();

    for (Book book : books) {
        rows.add(List.of(
                String.valueOf(book.id()),
                book.title(),
                book.author(),
                book.genre(),
                String.valueOf(book.copies()),
                String.valueOf(service.availableCopies(book))
        ));
    }

        Console.title("Resultado da busca");

        Console.table(
                List.of("id", "título", "autor", "gênero", "exemplares", "livres"),
                rows
        );
    }

    private static void borrowBook(Command command, LibraryService service) {
        Optional<String> bookArg = command.argument(0);
        Optional<String> memberArg = command.argument(1);

        if (bookArg.isEmpty() || memberArg.isEmpty()) {
            Console.error("uso: emprestar <livro> <membro>");
            return;
    }

    // Adapte o retorno conforme o tipo que você criar no LibraryService (ex.: Resultado/String/boolean)
    String result = service.borrow(bookArg.get(), memberArg.get());
        Console.info(result);
    }

    private static void returnBook(Command command, LibraryService service) {
        Optional<String> bookArg = command.argument(0);
        Optional<String> memberArg = command.argument(1);

        if (bookArg.isEmpty() || memberArg.isEmpty()) {
            Console.error("uso: devolver <livro> <membro>");
            return;
    }

    String result = service.returnBook(bookArg.get(), memberArg.get());
        Console.info(result);
    }

    private static void showMemberLoans(Command command, LibraryService service) {
    Optional<String> memberArg = command.argument(0);

    if (memberArg.isEmpty()) {
        Console.error("uso: membro <id>");
        return;
    }

    List<String> lines = service.memberLoansSummary(memberArg.get());
    if (lines.size() == 1 && lines.get(0).startsWith("ERRO: ")) {
        Console.error(lines.get(0).substring("ERRO: ".length()));
        return;
    }
    if (lines.size() == 1 && lines.get(0).startsWith("VAZIO: ")) {
        Console.info(lines.get(0).substring("VAZIO: ".length()));
        return;
    }

    Console.title("Empréstimos do membro " + memberArg.get());
        for (String line : lines) {
            Console.info(line);
        }
    }
}
