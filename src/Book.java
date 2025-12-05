import java.util.Objects;

public class Book {
    private final String isbn;
    private String title;
    private String author;
    private int publicationYear;
    private boolean available = true;
    private Integer borrowedByMemberId = null; // null when available

    public Book(String isbn, String title, String author, int publicationYear) {
        if (isbn == null || isbn.isBlank()) throw new IllegalArgumentException("ISBN required");
        this.isbn = isbn.trim();
        this.title = title == null ? "" : title.trim();
        this.author = author == null ? "" : author.trim();
        this.publicationYear = publicationYear;
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getPublicationYear() { return publicationYear; }
    public boolean isAvailable() { return available; }
    public Integer getBorrowedByMemberId() { return borrowedByMemberId; }

    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setPublicationYear(int year) { this.publicationYear = year; }

    void markBorrowed(int memberId) {
        this.available = false;
        this.borrowedByMemberId = memberId;
    }

    void markReturned() {
        this.available = true;
        this.borrowedByMemberId = null;
    }

    @Override
    public String toString() {
        String status = available ? "Available" : "Borrowed by Member #" + borrowedByMemberId;
        return String.format("[%s] \"%s\" by %s (%d) — %s", isbn, title, author, publicationYear, status);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book)) return false;
        Book book = (Book) o;
        return isbn.equalsIgnoreCase(book.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn.toLowerCase());
    }
}
