import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class LibraryManagementSystem {
    private final Library library = new Library();
    private final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        LibraryManagementSystem app = new LibraryManagementSystem();
        app.seedDemoData();
        app.run();
    }

    private void run() {
        System.out.println("Welcome to the School Library Management System!\n");
        boolean exit = false;
        while (!exit) {
            printMainMenu();
            int choice = readInt("Make all choices through Integers\nEnter your choice: ");
            switch (choice) {
                case 1 -> bookManagementMenu();
                case 2 -> memberManagementMenu();
                case 3 -> borrowingMenu();
                case 4 -> searchMenu();
                case 5 -> reportsMenu();
                case 6 -> exit = true;
                default -> System.out.println("Invalid choice.");
            }
            System.out.println();
        }
        System.out.println("Goodbye!");
    }

    // ---------------------- Menus ----------------------
    private void printMainMenu() {
        System.out.println(
                " ================================================\n" +
                        " ||          LIBRARY MANAGEMENT SYSTEM         ||\n" +
                        " ================================================\n" +
                        " || 1. Book Management                         ||\n" +
                        " || 2. Member Management                       ||\n" +
                        " || 3. Borrowing & Returning                   ||\n" +
                        " || 4. Search Books                            ||\n" +
                        " || 5. Display Reports                         ||\n" +
                        " || 6. Exit                                    ||\n" +
                        " ================================================"
        );
    }

    private void bookManagementMenu() {
        System.out.println(
                " ================================================\n" +
                        " ||              BOOK MANAGEMENT               ||\n" +
                        " ================================================\n" +
                        " || 1. Add Book                                ||\n" +
                        " || 2. Remove Book (only if available)         ||\n" +
                        " || 3. Edit Book (title/author/year)           ||\n" +
                        " || 4. Back                                    ||\n" +
                        " ================================================"
        );
        int c = readInt("Choose: ");
        switch (c) {
            case 1 -> addBookFlow();
            case 2 -> removeBookFlow();
            case 3 -> editBookFlow();
            case 4 -> {}
            default -> System.out.println("Invalid choice.");
        }
    }

    private void memberManagementMenu() {
        System.out.println(
                " ================================================\n" +
                        " ||             MEMBER MANAGEMENT              ||\n" +
                        " ================================================\n" +
                        " || 1. Register Member                         ||\n" +
                        " || 2. Deregister Member (only if no loans)    ||\n" +
                        " || 3. List Members                            ||\n" +
                        " || 4. Back                                    ||\n" +
                        " ================================================"
        );
        int c = readInt("Choose: ");
        switch (c) {
            case 1 -> registerMemberFlow();
            case 2 -> deregisterMemberFlow();
            case 3 -> library.listMembers().forEach(System.out::println);
            case 4 -> {}
            default -> System.out.println("Invalid choice.");
        }
    }

    private void borrowingMenu() {
        System.out.println(
                " ================================================\n" +
                        " ||           BORROWING & RETURNING            ||\n" +
                        " ================================================\n" +
                        " || 1. Borrow Book                             ||\n" +
                        " || 2. Return Book                             ||\n" +
                        " || 3. Back                                    ||\n" +
                        " ================================================"
        );
        int c = readInt("Choose: ");
        switch (c) {
            case 1 -> borrowFlow();
            case 2 -> returnFlow();
            case 3 -> {}
            default -> System.out.println("Invalid choice.");
        }
    }

    private void searchMenu() {
        System.out.println(
                " ================================================\n" +
                        " ||               SEARCH BOOKS                 ||\n" +
                        " ================================================\n" +
                        " || 1. By Title                                ||\n" +
                        " || 2. By Author                               ||\n" +
                        " || 3. By ISBN                                 ||\n" +
                        " || 4. Back                                    ||\n" +
                        " ================================================"
        );
        int c = readInt("Choose: ");
        switch (c) {
            case 1 -> {
                String q = readLine("Title contains: ");
                printBooks(library.searchByTitle(q));
            }
            case 2 -> {
                String q = readLine("Author contains: ");
                printBooks(library.searchByAuthor(q));
            }
            case 3 -> {
                String q = readLine("ISBN: ");
                library.findByIsbn(q).ifPresentOrElse(
                        System.out::println,
                        () -> System.out.println("No match.")
                );
            }
            case 4 -> {}
            default -> System.out.println("Invalid choice.");
        }
    }

    private void reportsMenu() {
        System.out.println(
                " ================================================\n" +
                        " ||                 REPORTS                    ||\n" +
                        " ================================================\n" +
                        " || 1. List Available Books                    ||\n" +
                        " || 2. List Borrowed Books                     ||\n" +
                        " || 3. Back                                    ||\n" +
                        " ================================================"
        );
        int c = readInt("Choose: ");
        switch (c) {
            case 1 -> printBooks(library.listAvailableBooks());
            case 2 -> printBooks(library.listBorrowedBooks());
            case 3 -> {}
            default -> System.out.println("Invalid choice.");
        }
    }

    // ---------------------- Flows ----------------------
    private void addBookFlow() {
        String isbn = readLine("ISBN: ");
        String title = readLine("Title: ");
        String author = readLine("Author: ");
        int year = readInt("Publication year: ");
        boolean ok = library.addBook(new Book(isbn, title, author, year));
        System.out.println(ok ? "Book added." : "Could not add (maybe ISBN already exists).");
    }

    private void removeBookFlow() {
        String isbn = readLine("ISBN to remove: ");
        boolean ok = library.removeBook(isbn);
        System.out.println(ok ? "Removed." : "Could not remove (not found or currently borrowed).");
    }

    private void editBookFlow() {
        String isbn = readLine("ISBN to edit: ");
        library.findByIsbn(isbn).ifPresentOrElse(b -> {
            String title = readLine("New title (blank to keep): ");
            String author = readLine("New author (blank to keep): ");
            String yearStr = readLine("New year (blank to keep): ");
            if (!title.isBlank()) b.setTitle(title);
            if (!author.isBlank()) b.setAuthor(author);
            if (!yearStr.isBlank()) {
                try { b.setPublicationYear(Integer.parseInt(yearStr.trim())); }
                catch (NumberFormatException e) { System.out.println("Invalid year, unchanged."); }
            }
            System.out.println("Updated: " + b);
        }, () -> System.out.println("Book not found."));
    }

    private void registerMemberFlow() {
        int id = readInt("Member ID (integer): ");
        String name = readLine("Name: ");
        String contact = readLine("Contact (email/phone): ");
        boolean ok = library.registerMember(new Member(id, name, contact));
        System.out.println(ok ? "Member registered." : "Could not register (ID may already exist).");
    }

    private void deregisterMemberFlow() {
        int id = readInt("Member ID to remove: ");
        boolean ok = library.deregisterMember(id);
        System.out.println(ok ? "Member removed." : "Could not remove (not found or has borrowed books).");
    }

    private void borrowFlow() {
        String isbn = readLine("ISBN to borrow: ");
        int memberId = readInt("Member ID: ");
        System.out.println(library.borrowBook(isbn, memberId));
    }

    private void returnFlow() {
        String isbn = readLine("ISBN to return: ");
        int memberId = readInt("Member ID: ");
        System.out.println(library.returnBook(isbn, memberId));
    }

    // ---------------------- Helpers ----------------------
    private void printBooks(List<Book> books) {
        if (books.isEmpty()) System.out.println("No books to show.");
        else books.forEach(System.out::println);
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int v = Integer.parseInt(in.nextLine().trim());
                return v;
            } catch (NumberFormatException | InputMismatchException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return in.nextLine();
    }

    private void seedDemoData() {
        library.addBook(new Book("9780134685991", "Effective Java", "Joshua Bloch", 2018));
        library.addBook(new Book("9780596009205", "Head First Java", "Kathy Sierra", 2005));
        library.addBook(new Book("9780321356680", "Java Concurrency in Practice", "Brian Goetz", 2006));
        library.registerMember(new Member(1001, "Alice Johnson", "alice@example.com"));
        library.registerMember(new Member(1002, "Bob Smith", "bob@example.com"));
    }
}
