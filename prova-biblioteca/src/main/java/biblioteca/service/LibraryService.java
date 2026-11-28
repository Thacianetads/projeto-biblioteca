package biblioteca.service;
import biblioteca.data.Library;
import biblioteca.model.Book;
import biblioteca.model.Loan;
import biblioteca.model.Member;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Onde moram as regras da biblioteca.
 *
 * <p>Nada aqui dentro imprime na tela nem lê do teclado.
 * Esta classe recebe perguntas e devolve dados. Quem conversa com o usuário é a
 * camada de {@code cli}.
 */
public class LibraryService {

    private static final int LOAN_DAYS = 14;
    private static final int MAX_ACTIVE_LOANS = 3;

    private final Library library;

    public LibraryService(Library library) {
        this.library = library;
    }

    /**
     * O acervo inteiro, na ordem em que está cadastrado.
     */
    public List<Book> catalog() {
        return library.books();
    }

    public int availableCopies(Book book) {
        long borrowedCopies = library.loans().stream()
                .filter(loan -> loan.bookId() == book.id())
                .count();

        return book.copies() - (int) borrowedCopies;
    }

    // TODO (Tarefa 2): busca por título, autor ou gênero.

    public List<Book> search(String term) {
    String normalizedTerm = normalize(term);

    return library.books().stream()
            .filter(book ->
                    normalize(book.title()).contains(normalizedTerm)
                    || normalize(book.author()).contains(normalizedTerm)
                    || normalize(book.genre()).contains(normalizedTerm))
            .toList();
    }


    // TODO (Tarefa 3): emprestar e devolver, com as regras do enunciado.

    public String borrow(String bookArg, String memberArg) {
        Optional<Integer> bookId = parsePositiveInt(bookArg);
        if (bookId.isEmpty()) {
            return "recusado: informe um id de livro válido.";
        }

        Optional<Integer> memberId = parsePositiveInt(memberArg);
        if (memberId.isEmpty()) {
            return "recusado: informe um id de membro válido.";
        }

        Optional<Book> bookOpt = library.findBook(bookId.get());
        if (bookOpt.isEmpty()) {
            return "recusado: livro com id " + bookId.get() + " não encontrado.";
        }

        Optional<Member> memberOpt = library.findMember(memberId.get());
        if (memberOpt.isEmpty()) {
            return "recusado: membro com id " + memberId.get() + " não encontrado.";
        }

        Book book = bookOpt.get();
        Member member = memberOpt.get();
        LocalDate today = LocalDate.now();

        List<Loan> memberLoans = library.loans().stream()
                .filter(loan -> loan.memberId() == member.id())
                .toList();

        boolean hasOverdue = memberLoans.stream()
                .anyMatch(loan -> today.isAfter(loan.borrowedAt().plusDays(LOAN_DAYS)));
        if (hasOverdue) {
            return "recusado: " + member.name() + " possui empréstimo atrasado e não pode pegar livro novo.";
        }

        if (memberLoans.size() >= MAX_ACTIVE_LOANS) {
            return "recusado: " + member.name() + " já atingiu o limite de " + MAX_ACTIVE_LOANS + " empréstimos ativos.";
        }

        if (availableCopies(book) <= 0) {
            return "recusado: não há exemplares disponíveis de '" + book.title() + "'.";
        }

        Loan newLoan = new Loan(book.id(), member.id(), today);
        library.loans().add(newLoan);

        LocalDate dueDate = today.plusDays(LOAN_DAYS);
        return "empréstimo registrado: '" + book.title() + "' para " + member.name()
                + " (devolução até " + dueDate + ").";
    }

    public String returnBook(String bookArg, String memberArg) {
        Optional<Integer> bookId = parsePositiveInt(bookArg);
        if (bookId.isEmpty()) {
            return "recusado: informe um id de livro válido.";
        }

        Optional<Integer> memberId = parsePositiveInt(memberArg);
        if (memberId.isEmpty()) {
            return "recusado: informe um id de membro válido.";
        }

        Optional<Book> bookOpt = library.findBook(bookId.get());
        if (bookOpt.isEmpty()) {
            return "recusado: livro com id " + bookId.get() + " não encontrado.";
        }

        Optional<Member> memberOpt = library.findMember(memberId.get());
        if (memberOpt.isEmpty()) {
            return "recusado: membro com id " + memberId.get() + " não encontrado.";
        }

        Optional<Loan> activeLoanOpt = library.loans().stream()
                .filter(loan -> loan.bookId() == bookId.get() && loan.memberId() == memberId.get())
                .findFirst();

        if (activeLoanOpt.isEmpty()) {
            return "recusado: " + memberOpt.get().name() + " não possui empréstimo ativo de '"
                    + bookOpt.get().title() + "'.";
        }

        Loan loan = activeLoanOpt.get();
        library.loans().remove(loan);

        LocalDate today = LocalDate.now();
        LocalDate dueDate = loan.borrowedAt().plusDays(LOAN_DAYS);
        if (today.isAfter(dueDate)) {
            return "devolução registrada com atraso (venceu em " + dueDate + "): '"
                    + bookOpt.get().title() + "' devolvido por " + memberOpt.get().name() + ".";
        }

        return "devolução registrada: '" + bookOpt.get().title() + "' devolvido por "
                + memberOpt.get().name() + ".";
    }

    private Optional<Integer> parsePositiveInt(String value) {
        if (value == null) {
            return Optional.empty();
        }
        try {
            int parsed = Integer.parseInt(value.trim());
            return parsed > 0 ? Optional.of(parsed) : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
    
    private String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
    // TODO (Tarefa 4): o que um membro tem em mãos, e o que está atrasado.
    public List<String> memberLoansSummary(String memberArg) {
    Optional<Integer> memberId = parsePositiveInt(memberArg);
    if (memberId.isEmpty()) {
        return List.of("ERRO: informe um id de membro válido.");
    }

    Optional<Member> memberOpt = library.findMember(memberId.get());
    if (memberOpt.isEmpty()) {
        return List.of("ERRO: membro com id " + memberId.get() + " não encontrado.");
    }

    Member member = memberOpt.get();
    LocalDate today = LocalDate.now();

    List<Loan> activeLoans = library.loans().stream()
            .filter(loan -> loan.memberId() == member.id())
            .toList();

    if (activeLoans.isEmpty()) {
        return List.of("VAZIO: " + member.name() + " não possui empréstimos ativos.");
    }

    return activeLoans.stream()
            .map(loan -> {
                String bookTitle = library.findBook(loan.bookId())
                        .map(Book::title)
                        .orElse("Livro #" + loan.bookId());
                LocalDate dueDate = loan.borrowedAt().plusDays(LOAN_DAYS);
                boolean overdue = today.isAfter(dueDate);
                String status = overdue ? "ATRASADO" : "no prazo";

                return bookTitle + " | devolução até: " + dueDate + " | status: " + status;
            })
            .toList();
    }
}
