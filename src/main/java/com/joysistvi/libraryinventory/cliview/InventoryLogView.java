package com.joysistvi.libraryinventory.cliview;

import com.joysistvi.libraryinventory.model.Book;
import com.joysistvi.libraryinventory.model.InventoryLog;
import com.joysistvi.libraryinventory.repository.BookRepository;
import com.joysistvi.libraryinventory.repository.CategoryRepository;
import com.joysistvi.libraryinventory.repository.InventoryLogRepository;
import com.joysistvi.libraryinventory.service.BookService;
import com.joysistvi.libraryinventory.service.BookServiceImpl;
import com.joysistvi.libraryinventory.service.InventoryLogService;
import com.joysistvi.libraryinventory.service.InventoryLogServiceImpl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class InventoryLogView {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int MAX_TITLE_DISPLAY = 32;
    private static final int MAX_REMARKS_DISPLAY = 40;

    private final InventoryLogService inventoryLogService;
    private final BookService bookService;
    private final Scanner scanner;

    public InventoryLogView(Scanner scanner) {
        InventoryLogRepository inventoryLogRepository = new InventoryLogRepository();
        this.inventoryLogService = new InventoryLogServiceImpl(inventoryLogRepository);
        this.bookService = new BookServiceImpl(
                new BookRepository(),
                new CategoryRepository(),
                inventoryLogRepository
        );
        this.scanner = scanner;
    }

    public void showMenu() {
        while (true) {
            System.out.println("\n┌──────────────────────────────────┐");
            System.out.println("│       INVENTORY LOGS MENU        │");
            System.out.println("├──────────────────────────────────┤");
            System.out.println("│ 1. View All Logs                 │");
            System.out.println("│ 2. Search Logs                   │");
            System.out.println("│ 3. Find Log by ID                │");
            System.out.println("│ 0. Back                          │");
            System.out.println("└──────────────────────────────────┘");
            System.out.print("Choose: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> { listAll(); pause(); }
                case "2" -> { search(); pause(); }
                case "3" -> { findById(); pause(); }
                case "0" -> { return; }
                default -> {
                    System.out.println("✖ Invalid option.");
                    pause();
                }
            }
        }
    }

    private void listAll() {
        List<InventoryLog> logs = inventoryLogService.getAllLogs();
        if (logs.isEmpty()) {
            System.out.println("\nNo inventory logs found.");
            return;
        }
        System.out.println("\nInventory Logs");
        printLogs(logs, loadBookTitles());
    }

    private void search() {
        System.out.print("\nSearch keyword (book, action, remarks, or book ID): ");
        String keyword = scanner.nextLine().trim();
        if (keyword.isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return;
        }
        List<InventoryLog> logs = new ArrayList<>(inventoryLogService.searchLogs(keyword));
        String query = keyword.toLowerCase();
        Map<Integer, String> bookTitles = loadBookTitles();

        for (InventoryLog log : inventoryLogService.getAllLogs()) {
            boolean alreadyAdded = false;
            for (InventoryLog existing : logs) {
                if (existing.getId() == log.getId()) {
                    alreadyAdded = true;
                    break;
                }
            }
            if (!alreadyAdded) {
                String titleText = bookTitles.getOrDefault(log.getBookId(), "").toLowerCase();
                if (titleText.contains(query)) {
                    logs.add(log);
                }
            }
        }

        if (logs.isEmpty()) {
            System.out.println("No matching logs found.");
            return;
        }
        System.out.println("\nSearch Results");
        printLogs(logs, bookTitles);
    }

    private void findById() {
        int id = readInt("\nLog ID: ");
        InventoryLog l = inventoryLogService.findById(id);
        if (l == null) {
            System.out.println("✖ Log not found.");
        } else {
            System.out.println("\nInventory Log Details");
            printLogs(List.of(l), loadBookTitles());
        }
    }

    private Map<Integer, String> loadBookTitles() {
        Map<Integer, String> titles = new HashMap<>();
        for (Book b : bookService.getAllActiveBooks()) {
            titles.put(b.getId(), safe(b.getTitle()));
        }
        for (Book b : bookService.getAllArchivedBooks()) {
            titles.put(b.getId(), safe(b.getTitle()));
        }
        return titles;
    }

    private void printLogs(List<InventoryLog> logs, Map<Integer, String> bookTitles) {
        int idW = "ID".length();
        int bookW = "BOOK".length();
        int actionW = "ACTION".length();
        int qtyW = "QTY".length();
        int remarksW = "REMARKS".length();
        int loggedW = "LOGGED AT".length();

        for (InventoryLog l : logs) {
            String bookTitle = bookTitles.getOrDefault(l.getBookId(), "Book #" + l.getBookId());
            idW = Math.max(idW, String.valueOf(l.getId()).length());
            bookW = Math.max(bookW, truncate(bookTitle, MAX_TITLE_DISPLAY).length());
            actionW = Math.max(actionW, safe(l.getAction()).length());
            qtyW = Math.max(qtyW, formatQty(l.getQuantityChange()).length());
            remarksW = Math.max(remarksW, truncate(safe(l.getRemarks()), MAX_REMARKS_DISPLAY).length());
            loggedW = Math.max(loggedW, formatDateTime(l.getLoggedAt()).length());
        }

        String top = buildBorder('┌', '┬', '┐', idW, bookW, actionW, qtyW, remarksW, loggedW);
        String sep = buildBorder('├', '┼', '┤', idW, bookW, actionW, qtyW, remarksW, loggedW);
        String bot = buildBorder('└', '┴', '┘', idW, bookW, actionW, qtyW, remarksW, loggedW);
        String rowFmt = "│ %-" + idW + "s │ %-" + bookW + "s │ %-" + actionW + "s │ %" + qtyW
                + "s │ %-" + remarksW + "s │ %-" + loggedW + "s │%n";

        System.out.println(top);
        System.out.printf(rowFmt, "ID", "BOOK", "ACTION", "QTY", "REMARKS", "LOGGED AT");
        System.out.println(sep);
        for (InventoryLog l : logs) {
            String bookTitle = bookTitles.getOrDefault(l.getBookId(), "Book #" + l.getBookId());
            System.out.printf(rowFmt,
                    l.getId(),
                    truncate(bookTitle, MAX_TITLE_DISPLAY),
                    safe(l.getAction()),
                    formatQty(l.getQuantityChange()),
                    truncate(safe(l.getRemarks()), MAX_REMARKS_DISPLAY),
                    formatDateTime(l.getLoggedAt()));
        }
        System.out.println(bot);
        System.out.println("Total: " + logs.size());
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

    private String formatQty(int qty) {
        return qty > 0 ? "+" + qty : String.valueOf(qty);
    }

    private String formatDateTime(Object dateTime) {
        if (dateTime == null) {
            return "N/A";
        }
        if (dateTime instanceof LocalDateTime ldt) {
            return ldt.format(DATE_FORMAT);
        }
        return dateTime.toString().replace('T', ' ');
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
}