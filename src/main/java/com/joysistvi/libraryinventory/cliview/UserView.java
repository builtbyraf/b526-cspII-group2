package com.joysistvi.libraryinventory.cliview;

import com.joysistvi.libraryinventory.model.User;
import com.joysistvi.libraryinventory.service.UserService;

import java.util.List;
import java.util.Scanner;

public class UserView {
    private final UserService userService = new UserService();
    private final Scanner scanner;

    public UserView(Scanner scanner) {
        this.scanner = scanner;
    }

    public void showMenu() {
        while (true) {
            System.out.println("\n--- Users Menu ---");
            System.out.println("1. Add User");
            System.out.println("2. View All Users");
            System.out.println("3. Find User by ID");
            System.out.println("4. Find User by Email");
            System.out.println("5. Update User");
            System.out.println("6. Archive / Unarchive User");
            System.out.println("7. Delete User");
            System.out.println("0. Back");
            System.out.print("Choose: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> create();
                    case "2" -> listAll();
                    case "3" -> findById();
                    case "4" -> findByEmail();
                    case "5" -> update();
                    case "6" -> archive();
                    case "7" -> delete();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void create() {
        System.out.print("Full Name: ");
        String fullName = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Password Hash: ");
        String passwordHash = scanner.nextLine();
        System.out.print("Role (USER/ADMIN, default USER): ");
        String role = scanner.nextLine();

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash(passwordHash);
        user.setRole(role.isBlank() ? "USER" : role);
        user.setArchived(false);

        int id = userService.createUser(user);
        System.out.println("User created with ID: " + id);
    }

    private void listAll() {
        List<User> users = userService.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }
        for (User u : users) {
            printUser(u);
        }
    }

    private void findById() {
        int id = readInt("User ID: ");
        User u = userService.getUserById(id);
        if (u == null) {
            System.out.println("User not found.");
        } else {
            printUser(u);
        }
    }

    private void findByEmail() {
        System.out.print("Email: ");
        String email = scanner.nextLine();
        User u = userService.getUserByEmail(email);
        if (u == null) {
            System.out.println("User not found.");
        } else {
            printUser(u);
        }
    }

    private void update() {
        int id = readInt("User ID to update: ");
        User existing = userService.getUserById(id);
        if (existing == null) {
            System.out.println("User not found.");
            return;
        }
        System.out.print("Full Name [" + existing.getFullName() + "]: ");
        String fullName = scanner.nextLine();
        if (!fullName.isBlank()) existing.setFullName(fullName);

        System.out.print("Email [" + existing.getEmail() + "]: ");
        String email = scanner.nextLine();
        if (!email.isBlank()) existing.setEmail(email);

        System.out.print("Role [" + existing.getRole() + "]: ");
        String role = scanner.nextLine();
        if (!role.isBlank()) existing.setRole(role);

        boolean ok = userService.updateUser(existing);
        System.out.println(ok ? "User updated." : "Update failed.");
    }

    private void archive() {
        int id = readInt("User ID: ");
        System.out.print("Archive? (y/n): ");
        boolean archived = scanner.nextLine().trim().equalsIgnoreCase("y");
        boolean ok = userService.archiveUser(id, archived);
        System.out.println(ok ? "User archive status updated." : "User not found.");
    }

    private void delete() {
        int id = readInt("User ID to delete: ");
        boolean ok = userService.deleteUser(id);
        System.out.println(ok ? "User deleted." : "User not found.");
    }

    private void printUser(User u) {
        System.out.printf("ID: %d | Name: %s | Email: %s | Role: %s | Archived: %s | Created: %s%n",
                u.getId(), u.getFullName(), u.getEmail(), u.getRole(), u.isArchived(), u.getCreatedAt());
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(scanner.nextLine().trim());
    }
}
