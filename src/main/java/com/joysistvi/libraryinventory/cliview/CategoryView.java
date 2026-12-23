package com.joysistvi.libraryinventory.cliview;

import com.joysistvi.libraryinventory.model.Category;
import com.joysistvi.libraryinventory.repository.CategoryRepository;
import com.joysistvi.libraryinventory.service.CategoryService;
import com.joysistvi.libraryinventory.service.CategoryServiceImpl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CategoryView {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int MAX_NAME_DISPLAY = 28;

    private final CategoryService categoryService;
    private final Scanner scanner;

    public CategoryView(Scanner scanner) {
        this.categoryService = new CategoryServiceImpl(new CategoryRepository());
        this.scanner = scanner;
    }

    public void showMenu() {
        while (true) {
            System.out.println("\n┌──────────────────────────────────┐");
            System.out.println("│         CATEGORIES MENU          │");
            System.out.println("├──────────────────────────────────┤");
            System.out.println("│ 1. Add Category                  │");
            System.out.println("│ 2. View All Active Categories    │");
            System.out.println("│ 3. View All Archived Categories  │");
            System.out.println("│ 4. Search Categories             │");
            System.out.println("│ 5. Find Category by ID           │");
            System.out.println("│ 6. Update Category               │");
            System.out.println("│ 7. Archive Category              │");
            System.out.println("│ 8. Restore Category              │");
            System.out.println("│ 9. Delete Category               │");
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
        System.out.println("\n── Add Category ──");
        System.out.print("Category Name: ");
        String name = scanner.nextLine();
        boolean ok = categoryService.createCategory(name);
        System.out.println(ok ? "✔ Category created." : "✖ Category creation failed.");
    }

    private void listActive() {
        List<Category> categories = categoryService.getAllActiveCategories();
        if (categories.isEmpty()) {
            System.out.println("\nNo active categories found.");
            return;
        }
        System.out.println("\nActive Categories");
        printCategories(categories);
    }

    private void listArchived() {
        List<Category> categories = categoryService.getAllArchivedCategories();
        if (categories.isEmpty()) {
            System.out.println("\nNo archived categories found.");
            return;
        }
        System.out.println("\nArchived Categories");
        printCategories(categories);
    }

    private void search() {
        System.out.print("\nSearch keyword (category name): ");
        String keyword = scanner.nextLine().trim();
        if (keyword.isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return;
        }
        List<Category> categories = categoryService.searchCategories(keyword);
        if (categories.isEmpty()) {
            System.out.println("No matching categories found.");
            return;
        }
        System.out.println("\nSearch Results");
        printCategories(categories);
    }

    private void findById() {
        int id = readInt("\nCategory ID: ");
        Category c = categoryService.findById(id);
        if (c == null) {
            System.out.println("✖ Category not found.");
        } else {
            System.out.println("\nCategory Details");
            printCategories(List.of(c));
        }
    }

    private void update() {
        List<Category> activeCategories = categoryService.getAllActiveCategories();
        Category existing = selectCategory(activeCategories, "Select Category to Update", "No active categories to update.");
        if (existing == null) {
            return;
        }

        System.out.println("\nEditing: " + safe(existing.getName()));
        System.out.print("Name [" + existing.getName() + "]: ");
        String name = scanner.nextLine();
        if (name.isBlank()) {
            name = existing.getName();
        }

        boolean ok = categoryService.updateCategory(existing.getId(), name);
        System.out.println(ok ? "✔ Category updated." : "✖ Update failed.");
    }

    private void archive() {
        List<Category> activeCategories = categoryService.getAllActiveCategories();
        Category selected = selectCategory(activeCategories, "Select Category to Archive", "No active categories to archive.");
        if (selected == null) {
            return;
        }

        boolean ok = categoryService.archiveCategory(selected.getId());
        System.out.println(ok ? "✔ Category archived." : "✖ Failed to archive category.");
    }

    private void restore() {
        List<Category> archivedCategories = categoryService.getAllArchivedCategories();
        Category selected = selectCategory(archivedCategories, "Select Category to Restore", "No archived categories to restore.");
        if (selected == null) {
            return;
        }

        boolean ok = categoryService.restoreCategory(selected.getId());
        System.out.println(ok ? "✔ Category restored." : "✖ Failed to restore category.");
    }

    private void delete() {
        List<Category> allCategories = new ArrayList<>();
        allCategories.addAll(categoryService.getAllActiveCategories());
        allCategories.addAll(categoryService.getAllArchivedCategories());

        Category selected = selectCategory(allCategories, "Select Category to Delete", "No categories to delete.");
        if (selected == null) {
            return;
        }

        System.out.print("Delete \"" + safe(selected.getName()) + "\"? (y/n): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        boolean ok = categoryService.deleteCategory(selected.getId());
        System.out.println(ok ? "✔ Category deleted." : "✖ Delete failed.");
    }

    private Category selectCategory(List<Category> categories, String title, String emptyMessage) {
        if (categories.isEmpty()) {
            System.out.println("\n" + emptyMessage);
            return null;
        }

        List<Category> displayed = categories;
        System.out.println("\n" + title);
        printCategories(displayed);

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
                printCategories(displayed);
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
                printCategories(displayed);
            }
        }
    }

    private void printCategories(List<Category> categories) {
        int idW = "ID".length();
        int nameW = "NAME".length();
        int statusW = "STATUS".length();
        int createdW = "CREATED".length();

        for (Category c : categories) {
            idW = Math.max(idW, String.valueOf(c.getId()).length());
            nameW = Math.max(nameW, truncate(safe(c.getName()), MAX_NAME_DISPLAY).length());
            statusW = Math.max(statusW, (c.isArchived() ? "Archived" : "Active").length());
            createdW = Math.max(createdW, formatDateTime(c.getCreatedAt()).length());
        }

        String top = buildBorder('┌', '┬', '┐', idW, nameW, statusW, createdW);
        String sep = buildBorder('├', '┼', '┤', idW, nameW, statusW, createdW);
        String bot = buildBorder('└', '┴', '┘', idW, nameW, statusW, createdW);
        String rowFmt = "│ %-" + idW + "s │ %-" + nameW + "s │ %-" + statusW + "s │ %-" + createdW + "s │%n";

        System.out.println(top);
        System.out.printf(rowFmt, "ID", "NAME", "STATUS", "CREATED");
        System.out.println(sep);
        for (Category c : categories) {
            System.out.printf(rowFmt,
                    c.getId(),
                    truncate(safe(c.getName()), MAX_NAME_DISPLAY),
                    c.isArchived() ? "Archived" : "Active",
                    formatDateTime(c.getCreatedAt()));
        }
        System.out.println(bot);
        System.out.println("Total: " + categories.size());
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