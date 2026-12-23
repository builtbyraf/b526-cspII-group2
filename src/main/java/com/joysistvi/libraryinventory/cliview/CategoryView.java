package com.joysistvi.libraryinventory.cliview;

import com.joysistvi.libraryinventory.model.Category;
import com.joysistvi.libraryinventory.service.CategoryService;

import java.util.List;
import java.util.Scanner;

public class CategoryView {
    private final CategoryService categoryService = new CategoryService();
    private final Scanner scanner;

    public CategoryView(Scanner scanner) {
        this.scanner = scanner;
    }

    public void showMenu() {
        while (true) {
            System.out.println("\n--- Categories Menu ---");
            System.out.println("1. Add Category");
            System.out.println("2. View All Categories");
            System.out.println("3. Find Category by ID");
            System.out.println("4. Update Category");
            System.out.println("5. Archive / Unarchive Category");
            System.out.println("6. Delete Category");
            System.out.println("0. Back");
            System.out.print("Choose: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> create();
                    case "2" -> listAll();
                    case "3" -> findById();
                    case "4" -> update();
                    case "5" -> archive();
                    case "6" -> delete();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void create() {
        System.out.print("Category Name: ");
        String name = scanner.nextLine();

        Category category = new Category();
        category.setName(name);
        category.setArchived(false);

        int id = categoryService.createCategory(category);
        System.out.println("Category created with ID: " + id);
    }

    private void listAll() {
        List<Category> categories = categoryService.getAllCategories();
        if (categories.isEmpty()) {
            System.out.println("No categories found.");
            return;
        }
        for (Category c : categories) {
            printCategory(c);
        }
    }

    private void findById() {
        int id = readInt("Category ID: ");
        Category c = categoryService.getCategoryById(id);
        if (c == null) {
            System.out.println("Category not found.");
        } else {
            printCategory(c);
        }
    }

    private void update() {
        int id = readInt("Category ID to update: ");
        Category existing = categoryService.getCategoryById(id);
        if (existing == null) {
            System.out.println("Category not found.");
            return;
        }
        System.out.print("Name [" + existing.getName() + "]: ");
        String name = scanner.nextLine();
        if (!name.isBlank()) existing.setName(name);

        boolean ok = categoryService.updateCategory(existing);
        System.out.println(ok ? "Category updated." : "Update failed.");
    }

    private void archive() {
        int id = readInt("Category ID: ");
        System.out.print("Archive? (y/n): ");
        boolean archived = scanner.nextLine().trim().equalsIgnoreCase("y");
        boolean ok = categoryService.archiveCategory(id, archived);
        System.out.println(ok ? "Category archive status updated." : "Category not found.");
    }

    private void delete() {
        int id = readInt("Category ID to delete: ");
        boolean ok = categoryService.deleteCategory(id);
        System.out.println(ok ? "Category deleted." : "Category not found.");
    }

    private void printCategory(Category c) {
        System.out.printf("ID: %d | Name: %s | Archived: %s | Created: %s%n",
                c.getId(), c.getName(), c.isArchived(), c.getCreatedAt());
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(scanner.nextLine().trim());
    }
}
