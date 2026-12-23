package com.joysistvi.libraryinventory.cliview;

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

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class BorrowRecordView {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final int MAX_NAME_DISPLAY = 28;
    private static final int MAX_TITLE_DISPLAY = 32;
    private static final int MAX_EMAIL_DISPLAY = 32;

    private final BorrowRecordService borrowRecordService;
    private final UserService userService;
    private final BookService bookService;
    private final Scanner scanner;

    public BorrowRecordView(Scanner scanner) {
        UserRepository userRepository = new UserRepository();
        BookRepository bookRepository = new BookRepository();
        InventoryLogRepository inventoryLogRepository = new InventoryLogRepository();
        this.borrowRecordService = new BorrowRecordServiceImpl(
                new BorrowRecordRepository(),
                bookRepository,
                userRepository,
                inventoryLogRepository
        );
        this.userService = new UserServiceImpl(userRepository);
        this.bookService = new BookServiceImpl(bookRepository, new CategoryRepository(), inventoryLogRepository);
        this.scanner = scanner;
    }

    public void showMenu() {
        while (true) {
            System.out.println("\n┌──────────────────────────────────┐");
            System.out.println("│       BORROW RECORDS MENU        │");
            System.out.println("├──────────────────────────────────┤");
            System.out.println("│ 1. Issue Book to Borrower        │");
            System.out.println("│ 2. Process Book Return           │");
            System.out.println("│ 3. View Active Borrows           │");
            System.out.println("│ 4. View Overdue Borrows          │");
            System.out.println("│ 5. View All Borrow Records       │");
            System.out.println("│ 6. Search Borrow Records         │");
            System.out.println("│ 7. Find Record by ID             │");
            System.out.println("│ 8. Update Due Date               │");
            System.out.println("│ 9. Delete Returned Record        │");
            System.out.println("│ 0. Back                          │");
            System.out.println("└──────────────────────────────────┘");
            System.out.print("Choose: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> { borrowBook(); pause(); }
                case "2" -> { returnBook(); pause(); }
                case "3" -> { listActive(); pause(); }
                case "4" -> { listOverdue(); pause(); }
                case "5" -> { listAll(); pause(); }
                case "6" -> { search(); pause(); }
                case "7" -> { findById(); pause(); }
                case "8" -> { updateDueDate(); pause(); }
                case "9" -> { delete(); pause(); }
                case "0" -> { return; }
                default -> {
                    System.out.println("✖ Invalid option.");
                    pause();
                }
            }
        }
    }

    private void borrowBook() {
        System.out.println("\n── Issue Book to Borrower ──");
        List<User> borrowers = userService.getAllActiveUsers().stream()
                .filter(u -> u.getRole() != null && "USER".equalsIgnoreCase(u.getRole().trim()))
                .toList();
        User borrower = selectUser(borrowers, "Select Borrower");
        if (borrower == null) {
            return;
        }

        Book book = selectBook(bookService.getAvailableBooks(), "Select Book to Borrow");
        if (book == null) {
            return;
        }

        LocalDate defaultDue = LocalDate.now().plusDays(7);
        LocalDate dueDate = readDate("Due Date YYYY-MM-DD [" + defaultDue + "]: ", defaultDue);

        boolean ok = borrowRecordService.borrowBook(borrower.getId(), book.getId(), dueDate);
        System.out.println(ok ? "✔ Book issued, stock updated, and inventory logged." : "✖ Issue transaction failed.");
    }

    private void returnBook() {
        System.out.println("\n── Process Book Return ──");
        BorrowRecord record = selectRecord(
                borrowRecordService.getActiveBorrows(),
                "Select Borrow Record to Return",
                "No active borrow records to return."
        );
        if (record == null) {
            return;
        }

        LocalDate today = LocalDate.now();
        LocalDate returnDate = readDate("Return Date YYYY-MM-DD [" + today + "]: ", today);

        boolean ok = borrowRecordService.returnBook(record.getId(), returnDate);
        System.out.println(ok ? "✔ Book returned, stock restored, and inventory logged." : "✖ Return failed.");
    }

    private void listAll() {
        List<BorrowRecord> records = borrowRecordService.getAllRecords();
        if (records.isEmpty()) {
            System.out.println("\nNo borrow records found.");
            return;
        }
        System.out.println("\nAll Borrow Records");
        printRecords(records);
    }

    private void listActive() {
        List<BorrowRecord> records = borrowRecordService.getActiveBorrows();
        if (records.isEmpty()) {
            System.out.println("\nNo active borrows found.");
            return;
        }
        System.out.println("\nActive Borrows");
        printRecords(records);
    }

    private void listOverdue() {
        List<BorrowRecord> records = borrowRecordService.getOverdueRecords();
        if (records.isEmpty()) {
            System.out.println("\nNo overdue borrows found.");
            return;
        }
        System.out.println("\nOverdue Borrows");
        printRecords(records);
    }

    private void search() {
        System.out.print("\nSearch keyword (borrower, email, book title, or status): ");
        String keyword = scanner.nextLine().trim();
        if (keyword.isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return;
        }
        List<BorrowRecord> records = borrowRecordService.searchRecords(keyword);
        if (records.isEmpty()) {
            System.out.println("No matching borrow records found.");
            return;
        }
        System.out.println("\nSearch Results");
        printRecords(records);
    }

    private void findById() {
        int id = readInt("\nRecord ID: ");
        BorrowRecord r = borrowRecordService.findById(id);
        if (r == null) {
            System.out.println("✖ Borrow record not found.");
        } else {
            System.out.println("\nBorrow Record Details");
            printRecords(List.of(r));
        }
    }

    private void updateDueDate() {
        BorrowRecord record = selectRecord(
                borrowRecordService.getActiveBorrows(),
                "Select Borrow Record to Update Due Date",
                "No active borrow records to update."
        );
        if (record == null) {
            return;
        }

        System.out.println("\nEditing: " + safe(record.getBookTitle()) + " (" + safe(record.getUserName()) + ")");
        LocalDate newDueDate = readDate("New Due Date YYYY-MM-DD [" + record.getDueDate() + "]: ", record.getDueDate());
        boolean ok = borrowRecordService.updateDueDate(record.getId(), newDueDate);
        System.out.println(ok ? "✔ Due date updated." : "✖ Update failed.");
    }

    private void delete() {
        BorrowRecord record = selectRecord(
                borrowRecordService.getReturnedRecords(),
                "Select Returned Record to Delete",
                "No returned records available to delete."
        );
        if (record == null) {
            return;
        }

        System.out.print("Delete record for \"" + safe(record.getBookTitle())
                + "\" borrowed by " + safe(record.getUserName()) + "? (y/n): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        boolean ok = borrowRecordService.deleteRecord(record.getId());
        System.out.println(ok ? "✔ Borrow record deleted." : "✖ Delete failed.");
    }

    private User selectUser(List<User> users, String title) {
        if (users.isEmpty()) {
            System.out.println("\nNo active borrower (USER) accounts found.");
            return null;
        }

        List<User> displayed = users;
        System.out.println("\n" + title);
        printUsers(displayed);

        while (true) {
            System.out.print("Select Borrower ID (or name/email to filter, 'all' to reset, 0 to cancel): ");
            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                System.out.println("Cancelled.");
                return null;
            }
            if (input.isEmpty()) {
                System.out.println("✖ Please enter a Borrower ID, keyword, or 0 to cancel.");
                continue;
            }
            if (input.equalsIgnoreCase("all")) {
                displayed = users;
                printUsers(displayed);
                continue;
            }

            try {
                int id = Integer.parseInt(input);
                for (User u : displayed) {
                    if (u.getId() == id) {
                        return u;
                    }
                }
                System.out.println("✖ Borrower ID " + id + " is not in the list above. Try again, enter 'all', or 0 to cancel.");
                continue;
            } catch (NumberFormatException ignored) {
            }

            String query = input.toLowerCase();
            List<User> exactMatches = new ArrayList<>();
            for (User u : users) {
                if (u.getEmail() != null && u.getEmail().equalsIgnoreCase(query)) {
                    exactMatches.add(u);
                }
            }
            if (exactMatches.size() == 1) {
                return exactMatches.get(0);
            }

            List<User> matches = new ArrayList<>();
            for (User u : users) {
                boolean matchesName = u.getFullName() != null && u.getFullName().toLowerCase().contains(query);
                boolean matchesEmail = u.getEmail() != null && u.getEmail().toLowerCase().contains(query);
                if (matchesName || matchesEmail) {
                    matches.add(u);
                }
            }

            if (matches.isEmpty()) {
                System.out.println("✖ No borrower matched \"" + input + "\". Try again, enter 'all', or 0 to cancel.");
            } else if (matches.size() == 1) {
                return matches.get(0);
            } else {
                displayed = matches;
                System.out.println("\nFiltered Borrowers (" + matches.size() + " matches)");
                printUsers(displayed);
            }
        }
    }

    private Book selectBook(List<Book> books, String title) {
        if (books.isEmpty()) {
            System.out.println("\nNo available books to borrow.");
            return null;
        }

        List<Book> displayed = books;
        System.out.println("\n" + title);
        printBooks(displayed);

        while (true) {
            System.out.print("Select Book ID (or title/author/category to filter, 'all' to reset, 0 to cancel): ");
            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                System.out.println("Cancelled.");
                return null;
            }
            if (input.isEmpty()) {
                System.out.println("✖ Please enter a Book ID, keyword, or 0 to cancel.");
                continue;
            }
            if (input.equalsIgnoreCase("all")) {
                displayed = books;
                printBooks(displayed);
                continue;
            }

            try {
                int id = Integer.parseInt(input);
                for (Book b : displayed) {
                    if (b.getId() == id) {
                        return b;
                    }
                }
                System.out.println("✖ Book ID " + id + " is not in the list above. Try again, enter 'all', or 0 to cancel.");
                continue;
            } catch (NumberFormatException ignored) {
            }

            String query = input.toLowerCase();
            List<Book> exactMatches = new ArrayList<>();
            for (Book b : books) {
                if (b.getTitle() != null && b.getTitle().equalsIgnoreCase(query)) {
                    exactMatches.add(b);
                }
            }
            if (exactMatches.size() == 1) {
                return exactMatches.get(0);
            }

            List<Book> matches = new ArrayList<>();
            for (Book b : books) {
                boolean matchesTitle = b.getTitle() != null && b.getTitle().toLowerCase().contains(query);
                boolean matchesAuthor = b.getAuthorName() != null && b.getAuthorName().toLowerCase().contains(query);
                boolean matchesCategory = b.getCategoryName() != null && b.getCategoryName().toLowerCase().contains(query);
                if (matchesTitle || matchesAuthor || matchesCategory) {
                    matches.add(b);
                }
            }

            if (matches.isEmpty()) {
                System.out.println("✖ No book matched \"" + input + "\". Try again, enter 'all', or 0 to cancel.");
            } else if (matches.size() == 1) {
                return matches.get(0);
            } else {
                displayed = matches;
                System.out.println("\nFiltered Books (" + matches.size() + " matches)");
                printBooks(displayed);
            }
        }
    }

    private BorrowRecord selectRecord(List<BorrowRecord> records, String title, String emptyMessage) {
        if (records.isEmpty()) {
            System.out.println("\n" + emptyMessage);
            return null;
        }

        List<BorrowRecord> displayed = records;
        System.out.println("\n" + title);
        printRecords(displayed);

        while (true) {
            System.out.print("Select Record ID (or borrower/email/book/status to filter, 'all' to reset, 0 to cancel): ");
            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                System.out.println("Cancelled.");
                return null;
            }
            if (input.isEmpty()) {
                System.out.println("✖ Please enter a Record ID, keyword, or 0 to cancel.");
                continue;
            }
            if (input.equalsIgnoreCase("all")) {
                displayed = records;
                printRecords(displayed);
                continue;
            }

            try {
                int id = Integer.parseInt(input);
                for (BorrowRecord r : displayed) {
                    if (r.getId() == id) {
                        return r;
                    }
                }
                System.out.println("✖ Record ID " + id + " is not in the list above. Try again, enter 'all', or 0 to cancel.");
                continue;
            } catch (NumberFormatException ignored) {
            }

            String query = input.toLowerCase();
            List<BorrowRecord> exactMatches = new ArrayList<>();
            for (BorrowRecord r : records) {
                boolean exactEmail = r.getUserEmail() != null && r.getUserEmail().equalsIgnoreCase(query);
                boolean exactTitle = r.getBookTitle() != null && r.getBookTitle().equalsIgnoreCase(query);
                if (exactEmail || exactTitle) {
                    exactMatches.add(r);
                }
            }
            if (exactMatches.size() == 1) {
                return exactMatches.get(0);
            }

            List<BorrowRecord> matches = new ArrayList<>();
            for (BorrowRecord r : records) {
                boolean matchesUser = r.getUserName() != null && r.getUserName().toLowerCase().contains(query);
                boolean matchesEmail = r.getUserEmail() != null && r.getUserEmail().toLowerCase().contains(query);
                boolean matchesBook = r.getBookTitle() != null && r.getBookTitle().toLowerCase().contains(query);
                boolean matchesStatus = formatStatus(r).toLowerCase().contains(query);
                if (matchesUser || matchesEmail || matchesBook || matchesStatus) {
                    matches.add(r);
                }
            }

            if (matches.isEmpty()) {
                System.out.println("✖ No record matched \"" + input + "\". Try again, enter 'all', or 0 to cancel.");
            } else if (matches.size() == 1) {
                return matches.get(0);
            } else {
                displayed = matches;
                System.out.println("\nFiltered Records (" + matches.size() + " matches)");
                printRecords(displayed);
            }
        }
    }

    private void printUsers(List<User> users) {
        int idW = "ID".length();
        int nameW = "NAME".length();
        int emailW = "EMAIL".length();

        for (User u : users) {
            idW = Math.max(idW, String.valueOf(u.getId()).length());
            nameW = Math.max(nameW, truncate(safe(u.getFullName()), MAX_NAME_DISPLAY).length());
            emailW = Math.max(emailW, truncate(safe(u.getEmail()), MAX_EMAIL_DISPLAY).length());
        }

        String top = buildBorder('┌', '┬', '┐', idW, nameW, emailW);
        String sep = buildBorder('├', '┼', '┤', idW, nameW, emailW);
        String bot = buildBorder('└', '┴', '┘', idW, nameW, emailW);
        String rowFmt = "│ %-" + idW + "s │ %-" + nameW + "s │ %-" + emailW + "s │%n";

        System.out.println(top);
        System.out.printf(rowFmt, "ID", "NAME", "EMAIL");
        System.out.println(sep);
        for (User u : users) {
            System.out.printf(rowFmt,
                    u.getId(),
                    truncate(safe(u.getFullName()), MAX_NAME_DISPLAY),
                    truncate(safe(u.getEmail()), MAX_EMAIL_DISPLAY));
        }
        System.out.println(bot);
        System.out.println("Total: " + users.size());
    }

    private void printBooks(List<Book> books) {
        int idW = "ID".length();
        int titleW = "TITLE".length();
        int authorW = "AUTHOR".length();
        int availW = "AVAIL".length();

        for (Book b : books) {
            idW = Math.max(idW, String.valueOf(b.getId()).length());
            titleW = Math.max(titleW, truncate(safe(b.getTitle()), MAX_TITLE_DISPLAY).length());
            authorW = Math.max(authorW, truncate(safe(b.getAuthorName()), MAX_NAME_DISPLAY).length());
            availW = Math.max(availW, String.valueOf(b.getAvailableCopies()).length());
        }

        String top = buildBorder('┌', '┬', '┐', idW, titleW, authorW, availW);
        String sep = buildBorder('├', '┼', '┤', idW, titleW, authorW, availW);
        String bot = buildBorder('└', '┴', '┘', idW, titleW, authorW, availW);
        String rowFmt = "│ %-" + idW + "s │ %-" + titleW + "s │ %-" + authorW + "s │ %" + availW + "s │%n";

        System.out.println(top);
        System.out.printf(rowFmt, "ID", "TITLE", "AUTHOR", "AVAIL");
        System.out.println(sep);
        for (Book b : books) {
            System.out.printf(rowFmt,
                    b.getId(),
                    truncate(safe(b.getTitle()), MAX_TITLE_DISPLAY),
                    truncate(safe(b.getAuthorName()), MAX_NAME_DISPLAY),
                    b.getAvailableCopies());
        }
        System.out.println(bot);
        System.out.println("Total: " + books.size());
    }

    private void printRecords(List<BorrowRecord> records) {
        int idW = "ID".length();
        int borrowerW = "BORROWER".length();
        int bookW = "BOOK".length();
        int borrowW = "BORROWED".length();
        int dueW = "DUE".length();
        int returnW = "RETURNED".length();
        int statusW = "STATUS".length();

        for (BorrowRecord r : records) {
            idW = Math.max(idW, String.valueOf(r.getId()).length());
            borrowerW = Math.max(borrowerW, truncate(safe(r.getUserName()), MAX_NAME_DISPLAY).length());
            bookW = Math.max(bookW, truncate(safe(r.getBookTitle()), MAX_TITLE_DISPLAY).length());
            borrowW = Math.max(borrowW, formatDate(r.getBorrowDate()).length());
            dueW = Math.max(dueW, formatDate(r.getDueDate()).length());
            returnW = Math.max(returnW, formatDate(r.getReturnDate()).length());
            statusW = Math.max(statusW, formatStatus(r).length());
        }

        String top = buildBorder('┌', '┬', '┐', idW, borrowerW, bookW, borrowW, dueW, returnW, statusW);
        String sep = buildBorder('├', '┼', '┤', idW, borrowerW, bookW, borrowW, dueW, returnW, statusW);
        String bot = buildBorder('└', '┴', '┘', idW, borrowerW, bookW, borrowW, dueW, returnW, statusW);
        String rowFmt = "│ %-" + idW + "s │ %-" + borrowerW + "s │ %-" + bookW + "s │ %-" + borrowW
                + "s │ %-" + dueW + "s │ %-" + returnW + "s │ %-" + statusW + "s │%n";

        System.out.println(top);
        System.out.printf(rowFmt, "ID", "BORROWER", "BOOK", "BORROWED", "DUE", "RETURNED", "STATUS");
        System.out.println(sep);
        for (BorrowRecord r : records) {
            System.out.printf(rowFmt,
                    r.getId(),
                    truncate(safe(r.getUserName()), MAX_NAME_DISPLAY),
                    truncate(safe(r.getBookTitle()), MAX_TITLE_DISPLAY),
                    formatDate(r.getBorrowDate()),
                    formatDate(r.getDueDate()),
                    formatDate(r.getReturnDate()),
                    formatStatus(r));
        }
        System.out.println(bot);
        System.out.println("Total: " + records.size());
    }

    private String formatStatus(BorrowRecord r) {
        String status = r.getStatus() == null ? "" : r.getStatus().trim();
        if ("RETURNED".equalsIgnoreCase(status)) {
            return "RETURNED";
        }
        if (r.getDueDate() != null && r.getDueDate().isBefore(LocalDate.now())) {
            return "OVERDUE";
        }
        return status.isEmpty() ? "BORROWED" : status.toUpperCase();
    }

    private String buildBorder(char left, char mid, char right, int... widths) {
        StringBuilder sb = new StringBuilder();
        sb.append(left);
        for (int i = 0; i < widths.length; i++) {
            sb.append("─".repeat(widths[i] + 2));
            if (i < widths.length - 1) {
                sb.append(mid);
            }
        }
        sb.append(right);
        return sb.toString();
    }

    private String formatDate(LocalDate date) {
        return date == null ? "N/A" : date.format(DATE_FORMAT);
    }

    private String truncate(String value, int maxLength) {
        return value.length() <= maxLength ? value : value.substring(0, maxLength - 3) + "...";
    }

    private String safe(String value) {
        return (value == null || value.isBlank()) ? "N/A" : value.replaceAll("\\r?\\n", " ");
    }

    private void pause() {
        System.out.print("\nPress Enter to continue...");
        System.out.flush();
        scanner.nextLine();
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("✖ Please enter a valid number.");
            }
        }
    }

    private LocalDate readDate(String prompt, LocalDate defaultValue) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return defaultValue;
            }
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                LocalDate example = defaultValue != null ? defaultValue : LocalDate.now();
                System.out.println("✖ Invalid date. Use YYYY-MM-DD (e.g., " + example + ").");
            }
        }
    }
}