package com.joysistvi.libraryinventory;

import com.joysistvi.libraryinventory.cliview.AuthorView;
import com.joysistvi.libraryinventory.cliview.BookView;
import com.joysistvi.libraryinventory.cliview.BorrowRecordView;
import com.joysistvi.libraryinventory.cliview.CategoryView;
import com.joysistvi.libraryinventory.cliview.InventoryLogView;
import com.joysistvi.libraryinventory.cliview.UserView;
import com.joysistvi.libraryinventory.config.DatabaseConfig;
import com.joysistvi.libraryinventory.model.Book;
import com.joysistvi.libraryinventory.model.BorrowRecord;
import com.joysistvi.libraryinventory.model.User;
import com.joysistvi.libraryinventory.repository.BookRepository;
import com.joysistvi.libraryinventory.repository.BorrowRecordRepository;
import com.joysistvi.libraryinventory.repository.CategoryRepository;
import com.joysistvi.libraryinventory.repository.InventoryLogRepository;
import com.joysistvi.libraryinventory.repository.UserRepository;
import com.joysistvi.libraryinventory.service.BookService;
import com.joysistvi.libraryinventory.service.BookServiceImpl;
import com.joysistvi.libraryinventory.service.BorrowRecordService;
import com.joysistvi.libraryinventory.service.BorrowRecordServiceImpl;
import com.joysistvi.libraryinventory.service.UserService;
import com.joysistvi.libraryinventory.service.UserServiceImpl;
import com.joysistvi.libraryinventory.ui.ConsoleGrid;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class App {
    private static final int MAX_LOGIN_ATTEMPTS = 3;
    private static final int BOX_INNER_WIDTH = 34;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final int MAX_TITLE_DISPLAY = 32;
    private static final int MAX_NAME_DISPLAY = 28;
    private static final int MAX_CATEGORY_DISPLAY = 20;

    private final Scanner scanner;
    private final UserService userService;
    private final BookService bookService;
    private final BorrowRecordService borrowRecordService;

    private final CategoryView categoryView;
    private final AuthorView authorView;
    private final UserView userView;
    private final BookView bookView;
    private final BorrowRecordView borrowRecordView;
    private final InventoryLogView inventoryLogView;

    public App() {
        this.scanner = new Scanner(System.in);

        UserRepository userRepository = new UserRepository();
        BookRepository bookRepository = new BookRepository();
        CategoryRepository categoryRepository = new CategoryRepository();
        BorrowRecordRepository borrowRecordRepository = new BorrowRecordRepository();
        InventoryLogRepository inventoryLogRepository = new InventoryLogRepository();

        this.userService = new UserServiceImpl(userRepository);
        this.bookService = new BookServiceImpl(bookRepository, categoryRepository, inventoryLogRepository);
        this.borrowRecordService = new BorrowRecordServiceImpl(
                borrowRecordRepository,
                bookRepository,
                userRepository,
                inventoryLogRepository
        );

        this.categoryView = new CategoryView(scanner);
        this.authorView = new AuthorView(scanner);
        this.userView = new UserView(scanner);
        this.bookView = new BookView(scanner);
        this.borrowRecordView = new BorrowRecordView(scanner);
        this.inventoryLogView = new InventoryLogView(scanner);
    }

    public static void main(String[] args) {
        if (!isDatabaseConnected()) {
            return;
        }
        new App().run();
    }

    public void run() {
        try {
            while (true) {
                User currentUser = showAuthMenuAndAuthenticate();
                if (currentUser == null) {
                    System.out.println("Goodbye!");
                    break;
                }

                String role = currentUser.getRole() != null
                        ? currentUser.getRole().trim().toUpperCase()
                        : "USER";
                if ("ADMIN".equals(role)) {
                    adminDashboard(currentUser);
                } else {
                    userDashboard(currentUser);
                }
            }
        } finally {
            scanner.close();
        }
    }

    private User showAuthMenuAndAuthenticate() {
        while (true) {
            printBox(
                    "LIBRARY INVENTORY SYSTEM",
                    "1. Login",
                    "2. Register",
                    "0. Exit"
            );

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1 -> {
                    User loggedIn = promptLogin();
                    pressEnterToContinue();
                    if (loggedIn != null) {
                        return loggedIn;
                    }
                }
                case 2 -> {
                    promptRegisterAccount();
                    pressEnterToContinue();
                }
                case 0 -> {
                    return null;
                }
                default -> {
                    System.out.println("✖ Invalid choice. Please try again.");
                    pressEnterToContinue();
                }
            }
        }
    }

    private User promptLogin() {
        for (int attempt = 1; attempt <= MAX_LOGIN_ATTEMPTS; attempt++) {
            printBox("LIBRARY INVENTORY SIGN IN");
            System.out.print("Email:    ");
            String email = scanner.nextLine().trim();
            System.out.print("Password: ");
            String password = scanner.nextLine();

            if (email.isEmpty() || password.trim().isEmpty()) {
                System.out.println("Validation Error: Email and password are required.");
                attempt--;
                continue;
            }

            User user = userService.loginUser(email, password);
            if (user != null) {
                System.out.println("✔ Welcome, " + user.getFullName() + " (" + user.getRole() + ").");
                return user;
            }

            int remaining = MAX_LOGIN_ATTEMPTS - attempt;
            if (remaining > 0) {
                String label = remaining == 1 ? "attempt" : "attempts";
                System.out.println("✖ Invalid credentials or inactive account. " + remaining + " " + label + " remaining.");
            }
        }

        System.out.println("✖ Too many failed login attempts. Please try again later.");
        return null;
    }

    private void promptRegisterAccount() {
        printBox("REGISTER BORROWER ACCOUNT");
        System.out.print("Full Name: ");
        String fullName = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Password (min 8 chars): ");
        String password = scanner.nextLine();

        if (userService.createUser(fullName, email, password, "USER")) {
            System.out.println("✔ Account registered. You can now log in.");
        }
    }

    private void adminDashboard(User currentUser) {
        viewSummaryDashboard();
        while (true) {
            printBox(
                    "ADMIN (LIBRARIAN) DASHBOARD",
                    "1. Books Management",
                    "2. Authors Management",
                    "3. Categories Management",
                    "4. Users Management",
                    "5. Borrow Records Management",
                    "6. View Inventory Logs",
                    "7. View Summary Dashboard",
                    "8. Browse Catalog & Book Details",
                    "0. Logout"
            );
            System.out.println("Signed in as: " + currentUser.getFullName() + " [ADMIN]");

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1 -> bookView.showMenu();
                case 2 -> authorView.showMenu();
                case 3 -> categoryView.showMenu();
                case 4 -> {
                    userView.showMenu();
                    User refreshed = userService.findById(currentUser.getId());
                    if (refreshed == null || refreshed.isArchived()
                            || refreshed.getRole() == null
                            || !"ADMIN".equalsIgnoreCase(refreshed.getRole().trim())) {
                        System.out.println("⚠ Your account was changed or deactivated. Logging out...");
                        pressEnterToContinue();
                        return;
                    }
                    currentUser = refreshed;
                }
                case 5 -> borrowRecordView.showMenu();
                case 6 -> inventoryLogView.showMenu();
                case 7 -> {
                    viewSummaryDashboard();
                    pressEnterToContinue();
                }
                case 8 -> browseCatalog();
                case 0 -> {
                    System.out.println("✔ Logging out...");
                    pressEnterToContinue();
                    return;
                }
                default -> {
                    System.out.println("✖ Invalid choice. Please try again.");
                    pressEnterToContinue();
                }
            }
        }
    }

    private void userDashboard(User currentUser) {
        while (true) {
            printBox(
                    "USER (BORROWER) DASHBOARD",
                    "1. Browse Catalog",
                    "2. Search / View Book Details",
                    "3. Borrow a Book",
                    "4. View Currently Borrowed & Due",
                    "5. View My Borrow History",
                    "6. Return a Borrowed Book",
                    "0. Logout"
            );
            System.out.println("Signed in as: " + currentUser.getFullName() + " [USER]");

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1 -> browseCatalog();
                case 2 -> {
                    searchOrViewBookDetails();
                    pressEnterToContinue();
                }
                case 3 -> {
                    borrowBook(currentUser);
                    pressEnterToContinue();
                }
                case 4 -> {
                    List<BorrowRecord> active = borrowRecordService.getRecordsByUser(currentUser.getId()).stream()
                            .filter(r -> !"RETURNED".equalsIgnoreCase(r.getStatus()))
                            .toList();
                    printBorrowRecords(active, "Currently Borrowed & Due Dates");
                    pressEnterToContinue();
                }
                case 5 -> {
                    printBorrowRecords(
                            borrowRecordService.getRecordsByUser(currentUser.getId()),
                            "My Borrow History"
                    );
                    pressEnterToContinue();
                }
                case 6 -> {
                    returnBorrowedBook(currentUser);
                    pressEnterToContinue();
                }
                case 0 -> {
                    System.out.println("✔ Logging out...");
                    pressEnterToContinue();
                    return;
                }
                default -> {
                    System.out.println("✖ Invalid choice. Please try again.");
                    pressEnterToContinue();
                }
            }
        }
    }

    private void browseCatalog() {
        while (true) {
            printBox(
                    "BROWSE CATALOG",
                    "1. View Active Books",
                    "2. View Available Books",
                    "3. View Book Details & Stock",
                    "0. Back"
            );

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1 -> {
                    printBooks(bookService.getAllActiveBooks(), "Active Books", true);
                    pressEnterToContinue();
                }
                case 2 -> {
                    printBooks(bookService.getAvailableBooks(), "Available Books", true);
                    pressEnterToContinue();
                }
                case 3 -> {
                    viewBookDetailsAndStock();
                    pressEnterToContinue();
                }
                case 0 -> {
                    return;
                }
                default -> {
                    System.out.println("✖ Invalid choice. Please try again.");
                    pressEnterToContinue();
                }
            }
        }
    }

    private void viewSummaryDashboard() {
        List<Book> activeBooks = bookService.getAllActiveBooks();
        int totalCopies = 0;
        int availableCopies = 0;
        for (Book book : activeBooks) {
            totalCopies += book.getTotalCopies();
            availableCopies += book.getAvailableCopies();
        }

        int activeBorrows = borrowRecordService.getActiveBorrows().size();
        int overdueBorrows = borrowRecordService.getOverdueRecords().size();
        int activeUsers = userService.getAllActiveUsers().size();

        printBox(
                "SUMMARY DASHBOARD",
                "Active Books:    " + activeBooks.size(),
                "Stock Available: " + availableCopies + "/" + totalCopies,
                "Active Borrows:  " + activeBorrows,
                "Overdue Borrows: " + overdueBorrows,
                "Active Users:    " + activeUsers
        );
    }

    private void searchOrViewBookDetails() {
        System.out.print("Search keyword (title, author, category): ");
        String keyword = scanner.nextLine().trim();
        if (!keyword.isEmpty()) {
            printBooks(bookService.searchBooks(keyword), "Search Results", true);
        }
        System.out.print("\nInspect Book ID details (0 to skip): ");
        String rawId = scanner.nextLine().trim();
        if (rawId.isEmpty() || "0".equals(rawId)) {
            return;
        }
        try {
            int bookId = Integer.parseInt(rawId);
            if (bookId > 0) {
                printBookDetails(bookId);
            } else {
                System.out.println("✖ Book ID must be greater than 0.");
            }
        } catch (NumberFormatException ignored) {
            System.out.println("✖ Invalid number.");
        }
    }

    private void viewBookDetailsAndStock() {
        int bookId = promptForInt("Enter Book ID (0 to cancel): ");
        if (bookId == 0) {
            System.out.println("Cancelled.");
            return;
        }
        if (bookId < 0) {
            System.out.println("✖ Book ID must be greater than 0.");
            return;
        }
        printBookDetails(bookId);
    }

    private void printBookDetails(int bookId) {
        Book book = bookService.findById(bookId);
        if (book == null || book.isArchived()) {
            System.out.println("✖ Active book not found.");
            return;
        }
        printBooks(List.of(book), "Book Details & Stock", true);
        System.out.println("Availability: " + (book.getAvailableCopies() > 0 ? "AVAILABLE" : "UNAVAILABLE"));
    }

    private void borrowBook(User currentUser) {
        List<Book> available = bookService.getAvailableBooks();
        printBooks(available, "Available Books", true);
        if (available.isEmpty()) {
            return;
        }

        int bookId = promptForInt("Enter Book ID to borrow (0 to cancel): ");
        if (bookId == 0) {
            System.out.println("Cancelled.");
            return;
        }
        if (bookId < 0) {
            System.out.println("✖ Book ID must be greater than 0.");
            return;
        }

        Book selected = bookService.findById(bookId);
        if (selected == null || selected.isArchived() || selected.getAvailableCopies() <= 0) {
            System.out.println("✖ Book is archived or has no available copies.");
            return;
        }

        LocalDate dueDate = promptForDate(
                "Due date (YYYY-MM-DD, blank for +7 days): ",
                LocalDate.now().plusDays(7)
        );

        if (borrowRecordService.borrowBook(currentUser.getId(), bookId, dueDate)) {
            System.out.println("✔ Book borrowed! Due on " + dueDate + ".");
        }
    }

    private void returnBorrowedBook(User currentUser) {
        List<BorrowRecord> active = borrowRecordService.getRecordsByUser(currentUser.getId()).stream()
                .filter(r -> !"RETURNED".equalsIgnoreCase(r.getStatus()))
                .toList();

        printBorrowRecords(active, "My Active Borrows");
        if (active.isEmpty()) {
            return;
        }

        int recordId = promptForInt("Enter Borrow Record ID to return (0 to cancel): ");
        if (recordId == 0) {
            System.out.println("Cancelled.");
            return;
        }
        if (recordId < 0) {
            System.out.println("✖ Borrow Record ID must be greater than 0.");
            return;
        }

        boolean ownsRecord = active.stream().anyMatch(r -> r.getId() == recordId);
        if (!ownsRecord) {
            System.out.println("✖ You can only return your own active borrow records.");
            return;
        }

        LocalDate returnDate = promptForDate(
                "Return date (YYYY-MM-DD, blank for today): ",
                LocalDate.now()
        );

        if (borrowRecordService.returnBook(recordId, returnDate)) {
            System.out.println("✔ Book returned on " + returnDate + ".");
        }
    }

    private void printBooks(List<Book> books, String title, boolean includeDetails) {
        if (books == null || books.isEmpty()) {
            System.out.println("\nNo books found.");
            return;
        }
        System.out.println("\n" + title);

        ConsoleGrid grid = includeDetails
                ? new ConsoleGrid(
                List.of("ID", "TITLE", "AUTHOR", "CATEGORY", "AVAIL", "TOTAL", "STATUS"),
                List.of(6, MAX_TITLE_DISPLAY, MAX_NAME_DISPLAY, MAX_CATEGORY_DISPLAY, 6, 6, 10),
                List.of(
                        ConsoleGrid.Align.LEFT,
                        ConsoleGrid.Align.LEFT,
                        ConsoleGrid.Align.LEFT,
                        ConsoleGrid.Align.LEFT,
                        ConsoleGrid.Align.RIGHT,
                        ConsoleGrid.Align.RIGHT,
                        ConsoleGrid.Align.LEFT
                )
        ).showTotal(books.size() > 1)
                : new ConsoleGrid(
                List.of("ID", "TITLE", "AUTHOR", "CATEGORY"),
                List.of(6, MAX_TITLE_DISPLAY, MAX_NAME_DISPLAY, MAX_CATEGORY_DISPLAY),
                List.of(
                        ConsoleGrid.Align.LEFT,
                        ConsoleGrid.Align.LEFT,
                        ConsoleGrid.Align.LEFT,
                        ConsoleGrid.Align.LEFT
                )
        );

        for (Book book : books) {
            if (includeDetails) {
                grid.addRow(
                        String.valueOf(book.getId()),
                        book.getTitle(),
                        book.getAuthorName(),
                        book.getCategoryName(),
                        String.valueOf(book.getAvailableCopies()),
                        String.valueOf(book.getTotalCopies()),
                        book.isArchived() ? "Archived" : "Active"
                );
            } else {
                grid.addRow(
                        String.valueOf(book.getId()),
                        book.getTitle(),
                        book.getAuthorName(),
                        book.getCategoryName()
                );
            }
        }
        grid.print();
    }

    private void printBorrowRecords(List<BorrowRecord> records, String title) {
        if (records == null || records.isEmpty()) {
            System.out.println("\nNo borrow records found.");
            return;
        }
        System.out.println("\n" + title);

        ConsoleGrid grid = new ConsoleGrid(
                List.of("ID", "BORROWER", "BOOK", "BORROWED", "DUE", "RETURNED", "STATUS"),
                List.of(6, MAX_NAME_DISPLAY, MAX_TITLE_DISPLAY, 10, 10, 10, 10),
                List.of(
                        ConsoleGrid.Align.LEFT,
                        ConsoleGrid.Align.LEFT,
                        ConsoleGrid.Align.LEFT,
                        ConsoleGrid.Align.LEFT,
                        ConsoleGrid.Align.LEFT,
                        ConsoleGrid.Align.LEFT,
                        ConsoleGrid.Align.LEFT
                )
        );

        for (BorrowRecord record : records) {
            grid.addRow(
                    String.valueOf(record.getId()),
                    record.getUserName(),
                    record.getBookTitle() != null ? record.getBookTitle() : "Book #" + record.getBookId(),
                    formatDate(record.getBorrowDate()),
                    formatDate(record.getDueDate()),
                    formatDate(record.getReturnDate()),
                    formatStatus(record)
            );
        }
        grid.print();
    }

    private String formatStatus(BorrowRecord record) {
        if ("RETURNED".equalsIgnoreCase(record.getStatus())) {
            return "RETURNED";
        }
        if (record.getDueDate() != null && record.getDueDate().isBefore(LocalDate.now())) {
            return "OVERDUE";
        }
        return (record.getStatus() == null || record.getStatus().isBlank())
                ? "BORROWED"
                : record.getStatus().trim().toUpperCase();
    }

    private String formatDate(LocalDate date) {
        return date == null ? "N/A" : date.format(DATE_FORMAT);
    }

    private void printBox(String title, String... lines) {
        String border = "─".repeat(BOX_INNER_WIDTH);
        System.out.println("\n┌" + border + "┐");
        System.out.println("│" + centerText(title, BOX_INNER_WIDTH) + "│");
        if (lines.length > 0) {
            System.out.println("├" + border + "┤");
            for (String line : lines) {
                System.out.println("│ " + fitLeft(line, BOX_INNER_WIDTH - 1) + "│");
            }
        }
        System.out.println("└" + border + "┘");
    }

    private String centerText(String text, int width) {
        String value = text == null ? "" : text;
        if (value.length() >= width) {
            return value.substring(0, width);
        }
        int totalPadding = width - value.length();
        int left = totalPadding / 2;
        int right = totalPadding - left;
        return " ".repeat(left) + value + " ".repeat(right);
    }

    private String fitLeft(String text, int width) {
        String value = text == null ? "" : text;
        if (value.length() >= width) {
            return value.substring(0, width);
        }
        return value + " ".repeat(width - value.length());
    }

    private void pressEnterToContinue() {
        System.out.print("\nPress Enter to continue...");
        System.out.flush();
        scanner.nextLine();
    }

    private int promptForInt(String promptMessage) {
        while (true) {
            System.out.print(promptMessage);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("✖ Invalid input. Please enter a valid number.");
            }
        }
    }

    private LocalDate promptForDate(String promptMessage, LocalDate defaultValue) {
        while (true) {
            System.out.print(promptMessage);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return defaultValue;
            }
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("✖ Invalid date format. Use YYYY-MM-DD (e.g., " + defaultValue + ").");
            }
        }
    }

    private static boolean isDatabaseConnected() {
        try (Connection conn = DatabaseConfig.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                return true;
            }
        } catch (SQLException e) {
            System.out.println("✖ Database connection failed: " + e.getMessage());
        }
        return false;
    }
}