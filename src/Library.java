import java.util.*;
import java.util.stream.Collectors;

public class Library {
    private final Map<String, Book> booksByIsbn = new HashMap<>();
    private final Map<Integer, Member> membersById = new HashMap<>();

    // ----------------- Book ops -----------------
    public boolean addBook(Book book) {
        if (book == null) return false;
        if (booksByIsbn.containsKey(book.getIsbn())) return false;
        booksByIsbn.put(book.getIsbn(), book);
        return true;
    }

    public boolean removeBook(String isbn) {
        Book b = booksByIsbn.get(isbn);
        if (b == null || !b.isAvailable()) return false;
        booksByIsbn.remove(isbn);
        return true;
    }

    public Optional<Book> findByIsbn(String isbn) {
        return Optional.ofNullable(booksByIsbn.get(isbn));
    }

    public List<Book> searchByTitle(String title) {
        String q = title.toLowerCase();
        return booksByIsbn.values().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(q))
                .sorted(Comparator.comparing(Book::getTitle))
                .collect(Collectors.toList());
    }

    public List<Book> searchByAuthor(String author) {
        String q = author.toLowerCase();
        return booksByIsbn.values().stream()
                .filter(b -> b.getAuthor().toLowerCase().contains(q))
                .sorted(Comparator.comparing(Book::getAuthor).thenComparing(Book::getTitle))
                .collect(Collectors.toList());
    }

    public List<Book> listAvailableBooks() {
        return booksByIsbn.values().stream().filter(Book::isAvailable)
                .sorted(Comparator.comparing(Book::getTitle)).collect(Collectors.toList());
    }

    public List<Book> listBorrowedBooks() {
        return booksByIsbn.values().stream().filter(b -> !b.isAvailable())
                .sorted(Comparator.comparing(Book::getTitle)).collect(Collectors.toList());
    }

    // ----------------- Member ops -----------------
    public boolean registerMember(Member m) {
        if (m == null) return false;
        if (membersById.containsKey(m.getId())) return false;
        membersById.put(m.getId(), m);
        return true;
    }

    public boolean deregisterMember(int id) {
        Member m = membersById.get(id);
        if (m == null || !m.getBorrowedIsbns().isEmpty()) return false;
        membersById.remove(id);
        return true;
    }

    public Optional<Member> getMember(int id) {
        return Optional.ofNullable(membersById.get(id));
    }

    public Collection<Member> listMembers() {
        return membersById.values().stream()
                .sorted(Comparator.comparingInt(Member::getId)).collect(Collectors.toList());
    }

    // ----------------- Circulation -----------------
    public String borrowBook(String isbn, int memberId) {
        Book b = booksByIsbn.get(isbn);
        if (b == null) return "Book not found.";
        if (!b.isAvailable()) return "Book is already borrowed.";
        Member m = membersById.get(memberId);
        if (m == null) return "Member not found.";
        b.markBorrowed(memberId);
        m.borrow(isbn);
        return "Borrow successful.";
    }

    public String returnBook(String isbn, int memberId) {
        Book b = booksByIsbn.get(isbn);
        if (b == null) return "Book not found.";
        Member m = membersById.get(memberId);
        if (m == null) return "Member not found.";
        if (b.isAvailable() || !Objects.equals(b.getBorrowedByMemberId(), memberId))
            return "This member does not currently have that book.";
        b.markReturned();
        m.returnBook(isbn);
        return "Return successful.";
    }
}
