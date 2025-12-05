import java.util.ArrayList;
import java.util.List;

public class Member {
    private final int id;
    private String name;
    private String contact; // email/phone
    private final List<String> borrowedIsbns = new ArrayList<>();

    public Member(int id, String name, String contact) {
        this.id = id;
        this.name = name == null ? "" : name.trim();
        this.contact = contact == null ? "" : contact.trim();
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getContact() { return contact; }
    public List<String> getBorrowedIsbns() { return borrowedIsbns; }

    public void setName(String name) { this.name = name; }
    public void setContact(String contact) { this.contact = contact; }

    void borrow(String isbn) { borrowedIsbns.add(isbn); }
    boolean returnBook(String isbn) { return borrowedIsbns.remove(isbn); }

    @Override
    public String toString() {
        return String.format("Member #%d — %s (%s), Borrowed: %s",
                id, name, contact, borrowedIsbns.isEmpty() ? "None" : borrowedIsbns);
    }
}
