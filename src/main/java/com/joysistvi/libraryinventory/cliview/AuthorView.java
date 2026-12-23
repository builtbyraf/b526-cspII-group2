package com.joysistvi.libraryinventory.cliview;

import com.joysistvi.libraryinventory.model.Author;
import com.joysistvi.libraryinventory.repository.AuthorRepository;
import com.joysistvi.libraryinventory.service.AuthorService;
import com.joysistvi.libraryinventory.service.AuthorServiceImpl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class AuthorView {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int MAX_NAME_DISPLAY = 28;
    private static final int MAX_BIO_DISPLAY = 40;

    private final AuthorService authorService;
    private final Scanner scanner;

    public AuthorView(Scanner scanner) {
        this.authorService = new AuthorServiceImpl(new AuthorRepository());
        this.scanner = scanner;
    }

    public void showMenu() {
        while (true) {
            System.out.println("\n┌──────────────────────────────────┐");
            System.out.println("│           AUTHORS MENU           │");
            System.out.println("├──────────────────────────────────┤");
            System.out.println("│ 1. Add Author                    │");
            System.out.println("│ 2. View All Active Authors       │");
            System.out.println("│ 3. View All Archived Authors     │");
            System.out.println("│ 4. Search Authors                │");
            System.out.println("│ 5. Find Author by ID             │");
            System.out.println("│ 6. Update Author                 │");
            System.out.println("│ 7. Archive Author                │");
            System.out.println("│ 8. Restore Author                │");
            System.out.println("│ 9. Delete Author                 │");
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
                case "7" -> { archive(); pause(); }
                case "8" -> { restore(); pause(); }
                case "9" -> { delete(); pause(); }
                case "0" -> { return; }
                default -> {
                    System.out.println("✖ Invalid option.");
                    pause();
                }
            }
        }
    }

    private void create() {
        System.out.println("\n── Add Author ──");
        System.out.print("Full Name: ");
        String fullName = scanner.nextLine();
        System.out.print("Bio (optional): ");
        String bio = scanner.nextLine();

        boolean ok = authorService.createAuthor(fullName, bio);
        System.out.println(ok ? "✔ Author created." : "✖ Author creation failed.");
    }

    private void listActive() {
        List<Author> authors = authorService.getAllActiveAuthors();
        if (authors.isEmpty()) {
            System.out.println("\nNo active authors found.");
            return;
        }
        System.out.println("\nActive Authors");
        printAuthors(authors);
    }

    private void listArchived() {
        List<Author> authors = authorService.getAllArchivedAuthors();
        if (authors.isEmpty()) {
            System.out.println("\nNo archived authors found.");
            return;
        }
        System.out.println("\nArchived Authors");
        printAuthors(authors);
    }

    private void search() {
        System.out.print("\nSearch keyword (name or bio): ");
        String keyword = scanner.nextLine().trim();
        if (keyword.isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return;
        }
        List<Author> authors = authorService.searchAuthors(keyword);
        if (authors.isEmpty()) {
            System.out.println("No matching authors found.");
            return;
        }
        System.out.println("\nSearch Results");
        printAuthors(authors);
    }

    private void findById() {
        int id = readInt("\nAuthor ID: ");
        Author a = authorService.findById(id);
        if (a == null) {
            System.out.println("✖ Author not found.");
        } else {
            System.out.println("\nAuthor Details");
            printAuthors(List.of(a));
        }
    }

    private void update() {
        Author existing = selectAuthor(authorService.getAllActiveAuthors(), "Select Author to Update", "No active authors to update.");
        if (existing == null) {
            return;
        }

        System.out.println("\nEditing: " + safe(existing.getFullName()));
        System.out.print("Full Name [" + existing.getFullName() + "]: ");
        String fullName = scanner.nextLine();
        if (fullName.isBlank()) {
            fullName = existing.getFullName();
        }

        String currentBio = (existing.getBio() == null || existing.getBio().isBlank()) ? "None" : safe(existing.getBio());
        System.out.print("Bio [" + currentBio + "] (Enter to keep, '-' to clear): ");
        String bioInput = scanner.nextLine();
        String bio;
        if (bioInput.isBlank()) {
            bio = existing.getBio();
        } else if (bioInput.trim().equals("-")) {
            bio = null;
        } else {
            bio = bioInput;
        }

        boolean ok = authorService.updateAuthor(existing.getId(), fullName, bio);
        System.out.println(ok ? "✔ Author updated." : "✖ Update failed.");
    }

    private void archive() {
        Author selected = selectAuthor(authorService.getAllActiveAuthors(), "Select Author to Archive", "No active authors to archive.");
        if (selected == null) {
            return;
        }

        boolean ok = authorService.archiveAuthor(selected.getId());
        System.out.println(ok ? "✔ Author archived." : "✖ Failed to archive author.");
    }

    private void restore() {
        Author selected = selectAuthor(authorService.getAllArchivedAuthors(), "Select Author to Restore", "No archived authors to restore.");
        if (selected == null) {
            return;
        }

        boolean ok = authorService.restoreAuthor(selected.getId());
        System.out.println(ok ? "✔ Author restored." : "✖ Failed to restore author.");
    }

    private void delete() {
        List<Author> allAuthors = new ArrayList<>();
        allAuthors.addAll(authorService.getAllActiveAuthors());
        allAuthors.addAll(authorService.getAllArchivedAuthors());

        Author selected = selectAuthor(allAuthors, "Select Author to Delete", "No authors to delete.");
        if (selected == null) {
            return;
        }

        System.out.print("Delete \"" + safe(selected.getFullName()) + "\"? (y/n): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        boolean ok = authorService.deleteAuthor(selected.getId());
        System.out.println(ok ? "✔ Author deleted." : "✖ Delete failed.");
    }

    private Author selectAuthor(List<Author> authors, String title, String emptyMessage) {
        if (authors.isEmpty()) {
            System.out.println("\n" + emptyMessage);
            return null;
        }

        List<Author> displayed = authors;
        System.out.println("\n" + title);
        printAuthors(displayed);

        while (true) {
            System.out.print("Select Author ID (or name/bio to filter, 'all' to reset, 0 to cancel): ");
            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                System.out.println("Cancelled.");
                return null;
            }
            if (input.isEmpty()) {
                System.out.println("✖ Please enter an Author ID, keyword, or 0 to cancel.");
                continue;
            }
            if (input.equalsIgnoreCase("all")) {
                displayed = authors;
                printAuthors(displayed);
                continue;
            }

            try {
                int id = Integer.parseInt(input);
                for (Author a : displayed) {
                    if (a.getId() == id) {
                        return a;
                    }
                }
                System.out.println("✖ Author ID " + id + " is not in the list above. Try again, enter 'all', or 0 to cancel.");
                continue;
            } catch (NumberFormatException ignored) {
            }

            String query = input.toLowerCase();
            List<Author> exactMatches = new ArrayList<>();
            for (Author a : authors) {
                if (a.getFullName() != null && a.getFullName().equalsIgnoreCase(query)) {
                    exactMatches.add(a);
                }
            }
            if (exactMatches.size() == 1) {
                return exactMatches.get(0);
            }

            List<Author> matches = new ArrayList<>();
            for (Author a : authors) {
                boolean matchesName = a.getFullName() != null && a.getFullName().toLowerCase().contains(query);
                boolean matchesBio = a.getBio() != null && a.getBio().toLowerCase().contains(query);
                if (matchesName || matchesBio) {
                    matches.add(a);
                }
            }

            if (matches.isEmpty()) {
                System.out.println("✖ No author matched \"" + input + "\". Try again, enter 'all', or 0 to cancel.");
            } else if (matches.size() == 1) {
                return matches.get(0);
            } else {
                displayed = matches;
                System.out.println("\nFiltered Authors (" + matches.size() + " matches)");
                printAuthors(displayed);
            }
        }
    }

    private void printAuthors(List<Author> authors) {
        int idW = "ID".length();
        int nameW = "NAME".length();
        int bioW = "BIO".length();
        int statusW = "STATUS".length();
        int createdW = "CREATED".length();

        for (Author a : authors) {
            idW = Math.max(idW, String.valueOf(a.getId()).length());
            nameW = Math.max(nameW, truncate(safe(a.getFullName()), MAX_NAME_DISPLAY).length());
            bioW = Math.max(bioW, truncate(safe(a.getBio()), MAX_BIO_DISPLAY).length());
            statusW = Math.max(statusW, (a.isArchived() ? "Archived" : "Active").length());
            createdW = Math.max(createdW, formatDateTime(a.getCreatedAt()).length());
        }

        String top = buildBorder('┌', '┬', '┐', idW, nameW, bioW, statusW, createdW);
        String sep = buildBorder('├', '┼', '┤', idW, nameW, bioW, statusW, createdW);
        String bot = buildBorder('└', '┴', '┘', idW, nameW, bioW, statusW, createdW);
        String rowFmt = "│ %-" + idW + "s │ %-" + nameW + "s │ %-" + bioW + "s │ %-" + statusW + "s │ %-" + createdW + "s │%n";

        System.out.println(top);
        System.out.printf(rowFmt, "ID", "NAME", "BIO", "STATUS", "CREATED");
        System.out.println(sep);
        for (Author a : authors) {
            System.out.printf(rowFmt,
                    a.getId(),
                    truncate(safe(a.getFullName()), MAX_NAME_DISPLAY),
                    truncate(safe(a.getBio()), MAX_BIO_DISPLAY),
                    a.isArchived() ? "Archived" : "Active",
                    formatDateTime(a.getCreatedAt()));
        }
        System.out.println(bot);
        System.out.println("Total: " + authors.size());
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
}