package com.joysistvi.libraryinventory.cliview;

import com.joysistvi.libraryinventory.model.Book;
import com.joysistvi.libraryinventory.model.Category;
import com.joysistvi.libraryinventory.repository.BookRepository;
import com.joysistvi.libraryinventory.repository.CategoryRepository;
import com.joysistvi.libraryinventory.repository.InventoryLogRepository;
import com.joysistvi.libraryinventory.service.BookService;
import com.joysistvi.libraryinventory.service.BookServiceImpl;
import com.joysistvi.libraryinventory.service.CategoryService;
import com.joysistvi.libraryinventory.service.CategoryServiceImpl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class BookView {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int MAX_TITLE_DISPLAY = 32;
    private static final int MAX_NAME_DISPLAY = 28;
    private static final int MAX_CATEGORY_DISPLAY = 20;

    private final BookService bookService;
    private final CategoryService categoryService;
    private final Scanner scanner;

    public BookView(Scanner scanner) {
        this.bookService = new BookServiceImpl(
                new BookRepository(),
                new CategoryRepository(),
                new InventoryLogRepository()
        );
        this.categoryService = new CategoryServiceImpl(new CategoryRepository());
        this.scanner = scanner;
    }

    public void showMenu() {
        while (true) {
            System.out.println("\n┌──────────────────────────────────┐");
            System.out.println("│            BOOKS MENU            │");
            System.out.println("├──────────────────────────────────┤");
            System.out.println("│ 1. Add Book                      │");
            System.out.println("│ 2. View All Active Books         │");
            System.out.println("│ 3. View All Archived Books       │");
            System.out.println("│ 4. Search Books                  │");
            System.out.println("│ 5. Find Book by ID               │");
            System.out.println("│ 6. Update Book                   │");
            System.out.println("│ 7. Adjust Stock                  │");
            System.out.println("│ 8. Archive Book                  │");
            System.out.println("│ 9. Restore Book                  │");
            System.out.println("│ 10. Delete Book                  │");
            System.out.println("│ 0. Back                          │");
            System.out.println("└──────────────────────────────────┘");
            System.out.print("Choose: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> { create(); pause(); }
                case "2" -> { listActive(); pause(); }
                case "3" -> { listArchived(); pause(); }
                case "4" -> { search(); pause(); }
                case "5" -> { findById(); pause(); }
                case "6" -> { update(); pause(); }
                case "7" -> { adjustStock(); pause(); }
                case "8" -> { archive(); pause(); }
                case "9" -> { restore(); pause(); }
                case "10" -> { delete(); pause(); }
                case "0" -> { return; }
                default -> {
                    System.out.println("✖ Invalid option.");
                    pause();
                }
            }
        }
    }

    private void create() {
        System.out.println("\n── Add Book ──");

        Map<Integer, String> authors = bookService.getActiveAuthors();
        int authorId = selectAuthor(authors, "Select Author");
        if (authorId <= 0) {
            return;
        }

        List<Category> categories = categoryService.getAllActiveCategories();
        Category category = selectCategory(categories, "Select Category");
        if (category == null) {
            return;
        }

        System.out.print("\nTitle: ");
        String title = scanner.nextLine();
        int totalCopies = readInt("Total Copies: ");

        boolean ok = bookService.createBook(title, authorId, category.getId(), totalCopies);
        System.out.println(ok ? "✔ Book created and initial stock logged." : "✖ Book creation failed.");
    }

    private void listActive() {
        List<Book> books = bookService.getAllActiveBooks();
        if (books.isEmpty()) {
            System.out.println("\nNo active books found.");
            return;
        }
        System.out.println("\nActive Books");
        printBooks(books);
    }

    private void listArchived() {
        List<Book> books = bookService.getAllArchivedBooks();
        if (books.isEmpty()) {
            System.out.println("\nNo archived books found.");
            return;
        }
        System.out.println("\nArchived Books");
        printBooks(books);
    }

    private void search() {
        System.out.print("\nSearch keyword (title, author, or category): ");
        String keyword = scanner.nextLine().trim();
        if (keyword.isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return;
        }
        List<Book> books = bookService.searchBooks(keyword);
        if (books.isEmpty()) {
            System.out.println("No matching books found.");
            return;
        }
        System.out.println("\nSearch Results");
        printBooks(books);
    }

    private void findById() {
        int id = readInt("\nBook ID: ");
        Book b = bookService.findById(id);
        if (b == null) {
            System.out.println("✖ Book not found.");
        } else {
            System.out.println("\nBook Details");
            printBooks(List.of(b));
        }
    }

    private void update() {
        Book existing = selectBook(bookService.getAllActiveBooks(), "Select Book to Update", "No active books to update.");
        if (existing == null) {
            return;
        }

        System.out.println("\nEditing: " + safe(existing.getTitle()));
        System.out.print("Title [" + existing.getTitle() + "]: ");
        String title = scanner.nextLine();
        if (title.isBlank()) {
            title = existing.getTitle();
        }

        int authorId = existing.getAuthorId();
        System.out.print("Change author [" + safe(existing.getAuthorName()) + "]? (y/n): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            int picked = selectAuthor(bookService.getActiveAuthors(), "Select New Author");
            if (picked <= 0) {
                return;
            }
            authorId = picked;
        }

        int categoryId = existing.getCategoryId();
        System.out.print("Change category [" + safe(existing.getCategoryName()) + "]? (y/n): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            Category picked = selectCategory(categoryService.getAllActiveCategories(), "Select New Category");
            if (picked == null) {
                return;
            }
            categoryId = picked.getId();
        }

        int totalCopies = readOptionalInt("Total Copies [" + existing.getTotalCopies() + "]: ", existing.getTotalCopies());

        boolean ok = bookService.updateBook(existing.getId(), title, authorId, categoryId, totalCopies);
        System.out.println(ok ? "✔ Book updated." : "✖ Update failed.");
    }

    private void adjustStock() {
        System.out.println("\n── Adjust Stock ──");
        Book existing = selectBook(bookService.getAllActiveBooks(), "Select Book to Adjust Stock", "No active books available.");
        if (existing == null) {
            return;
        }

        System.out.printf("%nSelected: %s (Available: %d / Total: %d)%n",
                safe(existing.getTitle()), existing.getAvailableCopies(), existing.getTotalCopies());
        int qtyChange = readInt("Quantity Change (e.g., 5 to add, -2 to remove): ");
        System.out.print("Remarks (optional): ");
        String remarks = scanner.nextLine();

        boolean ok = bookService.adjustStock(existing.getId(), qtyChange, remarks);
        System.out.println(ok ? "✔ Stock adjusted and logged." : "✖ Stock adjustment failed.");
    }

    private void archive() {
        Book selected = selectBook(bookService.getAllActiveBooks(), "Select Book to Archive", "No active books to archive.");
        if (selected == null) {
            return;
        }

        boolean ok = bookService.archiveBook(selected.getId());
        System.out.println(ok ? "✔ Book archived." : "✖ Failed to archive book.");
    }

    private void restore() {
        Book selected = selectBook(bookService.getAllArchivedBooks(), "Select Book to Restore", "No archived books to restore.");
        if (selected == null) {
            return;
        }

        boolean ok = bookService.restoreBook(selected.getId());
        System.out.println(ok ? "✔ Book restored." : "✖ Failed to restore book.");
    }

    private void delete() {
        List<Book> allBooks = new ArrayList<>();
        allBooks.addAll(bookService.getAllActiveBooks());
        allBooks.addAll(bookService.getAllArchivedBooks());

        Book selected = selectBook(allBooks, "Select Book to Delete", "No books to delete.");
        if (selected == null) {
            return;
        }

        System.out.print("Delete \"" + safe(selected.getTitle()) + "\"? (y/n): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        boolean ok = bookService.deleteBook(selected.getId());
        System.out.println(ok ? "✔ Book deleted." : "✖ Delete failed.");
    }

    private Book selectBook(List<Book> books, String title, String emptyMessage) {
        if (books.isEmpty()) {
            System.out.println("\n" + emptyMessage);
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

    private int selectAuthor(Map<Integer, String> authors, String title) {
        if (authors.isEmpty()) {
            System.out.println("\nNo active authors found. Add an author first.");
            return -1;
        }

        List<Integer> allIds = new ArrayList<>(authors.keySet());
        List<Integer> displayedIds = allIds;

        System.out.println("\n" + title);
        printSimpleList(displayedIds, toAuthorNames(displayedIds, authors), "AUTHOR");

        while (true) {
            System.out.print("Select Author ID (or name to filter, 'all' to reset, 0 to cancel): ");
            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                System.out.println("Cancelled.");
                return -1;
            }
            if (input.isEmpty()) {
                System.out.println("✖ Please enter an Author ID, keyword, or 0 to cancel.");
                continue;
            }
            if (input.equalsIgnoreCase("all")) {
                displayedIds = allIds;
                printSimpleList(displayedIds, toAuthorNames(displayedIds, authors), "AUTHOR");
                continue;
            }

            try {
                int id = Integer.parseInt(input);
                if (displayedIds.contains(id)) {
                    return id;
                }
                System.out.println("✖ Author ID " + id + " is not in the list above. Try again, enter 'all', or 0 to cancel.");
                continue;
            } catch (NumberFormatException ignored) {
            }

            String query = input.toLowerCase();
            List<Integer> exactMatches = new ArrayList<>();
            for (Integer id : allIds) {
                String name = authors.get(id);
                if (name != null && name.equalsIgnoreCase(query)) {
                    exactMatches.add(id);
                }
            }
            if (exactMatches.size() == 1) {
                return exactMatches.get(0);
            }

            List<Integer> matches = new ArrayList<>();
            for (Integer id : allIds) {
                String name = authors.get(id);
                if (name != null && name.toLowerCase().contains(query)) {
                    matches.add(id);
                }
            }

            if (matches.isEmpty()) {
                System.out.println("✖ No author matched \"" + input + "\". Try again, enter 'all', or 0 to cancel.");
            } else if (matches.size() == 1) {
                return matches.get(0);
            } else {
                displayedIds = matches;
                System.out.println("\nFiltered Authors (" + matches.size() + " matches)");
                printSimpleList(displayedIds, toAuthorNames(displayedIds, authors), "AUTHOR");
            }
        }
    }

    private List<String> toAuthorNames(List<Integer> ids, Map<Integer, String> authors) {
        List<String> names = new ArrayList<>();
        for (Integer id : ids) {
            names.add(authors.get(id));
        }
        return names;
    }

    private Category selectCategory(List<Category> categories, String title) {
        if (categories.isEmpty()) {
            System.out.println("\nNo active categories found. Add a category first.");
            return null;
        }

        List<Category> displayed = categories;
        System.out.println("\n" + title);
        printSimpleList(
                displayed.stream().map(Category::getId).toList(),
                displayed.stream().map(Category::getName).toList(),
                "CATEGORY"
        );

        while (true) {
            System.out.print("Select Category ID (or name to filter, 'all' to reset, 0 to cancel): ");
            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                System.out.println("Cancelled.");
                return null;
            }
            if (input.isEmpty()) {
                System.out.println("✖ Please enter a Category ID, keyword, or 0 to cancel.");
                continue;
            }
            if (input.equalsIgnoreCase("all")) {
                displayed = categories;
                printSimpleList(
                        displayed.stream().map(Category::getId).toList(),
                        displayed.stream().map(Category::getName).toList(),
                        "CATEGORY"
                );
                continue;
            }

            try {
                int id = Integer.parseInt(input);
                for (Category c : displayed) {
                    if (c.getId() == id) {
                        return c;
                    }
                }
                System.out.println("✖ Category ID " + id + " is not in the list above. Try again, enter 'all', or 0 to cancel.");
                continue;
            } catch (NumberFormatException ignored) {
            }

            String query = input.toLowerCase();
            List<Category> exactMatches = new ArrayList<>();
            for (Category c : categories) {
                if (c.getName() != null && c.getName().equalsIgnoreCase(query)) {
                    exactMatches.add(c);
                }
            }
            if (exactMatches.size() == 1) {
                return exactMatches.get(0);
            }

            List<Category> matches = new ArrayList<>();
            for (Category c : categories) {
                if (c.getName() != null && c.getName().toLowerCase().contains(query)) {
                    matches.add(c);
                }
            }

            if (matches.isEmpty()) {
                System.out.println("✖ No category matched \"" + input + "\". Try again, enter 'all', or 0 to cancel.");
            } else if (matches.size() == 1) {
                return matches.get(0);
            } else {
                displayed = matches;
                System.out.println("\nFiltered Categories (" + matches.size() + " matches)");
                printSimpleList(
                        displayed.stream().map(Category::getId).toList(),
                        displayed.stream().map(Category::getName).toList(),
                        "CATEGORY"
                );
            }
        }
    }

    private void printSimpleList(List<Integer> ids, List<String> names, String header) {
        int idW = "ID".length();
        int nameW = header.length();
        for (int i = 0; i < ids.size(); i++) {
            idW = Math.max(idW, String.valueOf(ids.get(i)).length());
            nameW = Math.max(nameW, truncate(safe(names.get(i)), MAX_NAME_DISPLAY).length());
        }

        String top = buildBorder('┌', '┬', '┐', idW, nameW);
        String sep = buildBorder('├', '┼', '┤', idW, nameW);
        String bot = buildBorder('└', '┴', '┘', idW, nameW);
        String rowFmt = "│ %-" + idW + "s │ %-" + nameW + "s │%n";

        System.out.println(top);
        System.out.printf(rowFmt, "ID", header);
        System.out.println(sep);
        for (int i = 0; i < ids.size(); i++) {
            System.out.printf(rowFmt, ids.get(i), truncate(safe(names.get(i)), MAX_NAME_DISPLAY));
        }
        System.out.println(bot);
        System.out.println("Total: " + ids.size());
    }

    private void printBooks(List<Book> books) {
        int idW = "ID".length();
        int titleW = "TITLE".length();
        int authorW = "AUTHOR".length();
        int categoryW = "CATEGORY".length();
        int availW = "AVAIL".length();
        int totalW = "TOTAL".length();
        int statusW = "STATUS".length();
        int createdW = "CREATED".length();

        for (Book b : books) {
            idW = Math.max(idW, String.valueOf(b.getId()).length());
            titleW = Math.max(titleW, truncate(safe(b.getTitle()), MAX_TITLE_DISPLAY).length());
            authorW = Math.max(authorW, truncate(safe(b.getAuthorName()), MAX_NAME_DISPLAY).length());
            categoryW = Math.max(categoryW, truncate(safe(b.getCategoryName()), MAX_CATEGORY_DISPLAY).length());
            availW = Math.max(availW, String.valueOf(b.getAvailableCopies()).length());
            totalW = Math.max(totalW, String.valueOf(b.getTotalCopies()).length());
            statusW = Math.max(statusW, (b.isArchived() ? "Archived" : "Active").length());
            createdW = Math.max(createdW, formatDateTime(b.getCreatedAt()).length());
        }

        String top = buildBorder('┌', '┬', '┐', idW, titleW, authorW, categoryW, availW, totalW, statusW, createdW);
        String sep = buildBorder('├', '┼', '┤', idW, titleW, authorW, categoryW, availW, totalW, statusW, createdW);
        String bot = buildBorder('└', '┴', '┘', idW, titleW, authorW, categoryW, availW, totalW, statusW, createdW);
        String rowFmt = "│ %-" + idW + "s │ %-" + titleW + "s │ %-" + authorW + "s │ %-" + categoryW
                + "s │ %" + availW + "s │ %" + totalW + "s │ %-" + statusW + "s │ %-" + createdW + "s │%n";

        System.out.println(top);
        System.out.printf(rowFmt, "ID", "TITLE", "AUTHOR", "CATEGORY", "AVAIL", "TOTAL", "STATUS", "CREATED");
        System.out.println(sep);
        for (Book b : books) {
            System.out.printf(rowFmt,
                    b.getId(),
                    truncate(safe(b.getTitle()), MAX_TITLE_DISPLAY),
                    truncate(safe(b.getAuthorName()), MAX_NAME_DISPLAY),
                    truncate(safe(b.getCategoryName()), MAX_CATEGORY_DISPLAY),
                    b.getAvailableCopies(),
                    b.getTotalCopies(),
                    b.isArchived() ? "Archived" : "Active",
                    formatDateTime(b.getCreatedAt()));
        }
        System.out.println(bot);
        System.out.println("Total: " + books.size());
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

    private int readOptionalInt(String prompt, int currentValue) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return currentValue;
            }
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("✖ Please enter a valid number or press Enter to keep current.");
            }
        }
    }
}