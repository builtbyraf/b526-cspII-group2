package com.joysistvi.libraryinventory.cliview;

import com.joysistvi.libraryinventory.model.User;
import com.joysistvi.libraryinventory.repository.UserRepository;
import com.joysistvi.libraryinventory.service.UserService;
import com.joysistvi.libraryinventory.service.UserServiceImpl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class UserView {
    private static final String EMAIL_REGEX = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int MAX_NAME_DISPLAY = 28;
    private static final int MAX_EMAIL_DISPLAY = 32;

    private final UserService userService;
    private final Scanner scanner;

    public UserView(Scanner scanner) {
        this.userService = new UserServiceImpl(new UserRepository());
        this.scanner = scanner;
    }

    public void showMenu() {
        while (true) {
            System.out.println("\n┌──────────────────────────────────┐");
            System.out.println("│            USERS MENU            │");
            System.out.println("├──────────────────────────────────┤");
            System.out.println("│ 1. Add User                      │");
            System.out.println("│ 2. View All Active Users         │");
            System.out.println("│ 3. View All Archived Users       │");
            System.out.println("│ 4. Search Users                  │");
            System.out.println("│ 5. Find User by ID               │");
            System.out.println("│ 6. Find User by Email            │");
            System.out.println("│ 7. Update User                   │");
            System.out.println("│ 8. Archive User                  │");
            System.out.println("│ 9. Restore User                  │");
            System.out.println("│ 10. Delete User                  │");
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
                case "6" -> { findByEmail(); pause(); }
                case "7" -> { update(); pause(); }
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
        System.out.println("\n── Add User ──");
        System.out.print("Full Name: ");
        String fullName = scanner.nextLine();
        String email = readEmail("Email: ");
        System.out.print("Password (min 8 chars): ");
        String password = scanner.nextLine();
        System.out.print("Role (USER/ADMIN, default USER): ");
        String role = scanner.nextLine();

        boolean ok = userService.createUser(fullName, email, password, role);
        System.out.println(ok ? "✔ User created." : "✖ User creation failed.");
    }

    private void listActive() {
        List<User> users = userService.getAllActiveUsers();
        if (users.isEmpty()) {
            System.out.println("\nNo active users found.");
            return;
        }
        System.out.println("\nActive Users");
        printUsers(users);
    }

    private void listArchived() {
        List<User> users = userService.getAllArchivedUsers();
        if (users.isEmpty()) {
            System.out.println("\nNo archived users found.");
            return;
        }
        System.out.println("\nArchived Users");
        printUsers(users);
    }

    private void search() {
        System.out.print("\nSearch keyword (name or email): ");
        String keyword = scanner.nextLine().trim();
        if (keyword.isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return;
        }
        List<User> users = userService.searchUsers(keyword);
        if (users.isEmpty()) {
            System.out.println("No matching users found.");
            return;
        }
        System.out.println("\nSearch Results");
        printUsers(users);
    }

    private void findById() {
        int id = readInt("\nUser ID: ");
        User u = userService.findById(id);
        if (u == null) {
            System.out.println("✖ User not found.");
        } else {
            System.out.println("\nUser Details");
            printUsers(List.of(u));
        }
    }

    private void findByEmail() {
        System.out.print("\nEmail: ");
        String email = scanner.nextLine();
        User u = userService.findByEmail(email);
        if (u == null) {
            System.out.println("✖ User not found.");
        } else {
            System.out.println("\nUser Details");
            printUsers(List.of(u));
        }
    }

    private void update() {
        List<User> activeUsers = userService.getAllActiveUsers();
        User existing = selectUser(activeUsers, "Select User to Update", "No active users to update.");
        if (existing == null) {
            return;
        }

        System.out.println("\nEditing: " + safe(existing.getFullName()) + " (" + safe(existing.getEmail()) + ")");

        System.out.print("Full Name [" + existing.getFullName() + "]: ");
        String fullName = scanner.nextLine();
        if (fullName.isBlank()) {
            fullName = existing.getFullName();
        }

        String email = readOptionalEmail("Email [" + existing.getEmail() + "]: ", existing.getEmail());

        System.out.print("New Password (leave blank to keep current): ");
        String password = scanner.nextLine();

        System.out.print("Role [" + existing.getRole() + "]: ");
        String role = scanner.nextLine();
        if (role.isBlank()) {
            role = existing.getRole();
        }

        boolean ok = userService.updateUser(existing.getId(), fullName, email, password, role);
        System.out.println(ok ? "✔ User updated." : "✖ Update failed.");
    }

    private void archive() {
        List<User> activeUsers = userService.getAllActiveUsers();
        User selected = selectUser(activeUsers, "Select User to Archive", "No active users to archive.");
        if (selected == null) {
            return;
        }

        boolean ok = userService.archiveUser(selected.getId());
        System.out.println(ok ? "✔ User archived." : "✖ Failed to archive user.");
    }

    private void restore() {
        List<User> archivedUsers = userService.getAllArchivedUsers();
        User selected = selectUser(archivedUsers, "Select User to Restore", "No archived users to restore.");
        if (selected == null) {
            return;
        }

        boolean ok = userService.restoreUser(selected.getId());
        System.out.println(ok ? "✔ User restored." : "✖ Failed to restore user.");
    }

    private void delete() {
        List<User> allUsers = new ArrayList<>();
        allUsers.addAll(userService.getAllActiveUsers());
        allUsers.addAll(userService.getAllArchivedUsers());

        User selected = selectUser(allUsers, "Select User to Delete", "No users to delete.");
        if (selected == null) {
            return;
        }

        System.out.print("Delete \"" + safe(selected.getFullName()) + "\" (" + safe(selected.getEmail()) + ")? (y/n): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        boolean ok = userService.deleteUser(selected.getId());
        System.out.println(ok ? "✔ User deleted." : "✖ Delete failed.");
    }

    private User selectUser(List<User> users, String title, String emptyMessage) {
        if (users.isEmpty()) {
            System.out.println("\n" + emptyMessage);
            return null;
        }

        List<User> displayed = users;
        System.out.println("\n" + title);
        printUsers(displayed);

        while (true) {
            System.out.print("Select User ID (or name/email to filter, 'all' to reset, 0 to cancel): ");
            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                System.out.println("Cancelled.");
                return null;
            }
            if (input.isEmpty()) {
                System.out.println("✖ Please enter a User ID, keyword, or 0 to cancel.");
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
                System.out.println("✖ User ID " + id + " is not in the list above. Try again, enter 'all', or 0 to cancel.");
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
                System.out.println("✖ No user matched \"" + input + "\". Try again, enter 'all', or 0 to cancel.");
            } else if (matches.size() == 1) {
                return matches.get(0);
            } else {
                displayed = matches;
                System.out.println("\nFiltered Users (" + matches.size() + " matches)");
                printUsers(displayed);
            }
        }
    }

    private void printUsers(List<User> users) {
        int idW = "ID".length();
        int nameW = "NAME".length();
        int emailW = "EMAIL".length();
        int roleW = "ROLE".length();
        int statusW = "STATUS".length();
        int createdW = "CREATED".length();

        for (User u : users) {
            idW = Math.max(idW, String.valueOf(u.getId()).length());
            nameW = Math.max(nameW, truncate(safe(u.getFullName()), MAX_NAME_DISPLAY).length());
            emailW = Math.max(emailW, truncate(safe(u.getEmail()), MAX_EMAIL_DISPLAY).length());
            roleW = Math.max(roleW, safe(u.getRole()).length());
            statusW = Math.max(statusW, (u.isArchived() ? "Archived" : "Active").length());
            createdW = Math.max(createdW, formatDateTime(u.getCreatedAt()).length());
        }

        String top = buildBorder('┌', '┬', '┐', idW, nameW, emailW, roleW, statusW, createdW);
        String sep = buildBorder('├', '┼', '┤', idW, nameW, emailW, roleW, statusW, createdW);
        String bot = buildBorder('└', '┴', '┘', idW, nameW, emailW, roleW, statusW, createdW);
        String rowFmt = "│ %-" + idW + "s │ %-" + nameW + "s │ %-" + emailW + "s │ %-" + roleW
                + "s │ %-" + statusW + "s │ %-" + createdW + "s │%n";

        System.out.println(top);
        System.out.printf(rowFmt, "ID", "NAME", "EMAIL", "ROLE", "STATUS", "CREATED");
        System.out.println(sep);
        for (User u : users) {
            System.out.printf(rowFmt,
                    u.getId(),
                    truncate(safe(u.getFullName()), MAX_NAME_DISPLAY),
                    truncate(safe(u.getEmail()), MAX_EMAIL_DISPLAY),
                    safe(u.getRole()),
                    u.isArchived() ? "Archived" : "Active",
                    formatDateTime(u.getCreatedAt()));
        }
        System.out.println(bot);
        System.out.println("Total: " + users.size());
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

    private String readEmail(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty() || !input.matches(EMAIL_REGEX)) {
                System.out.println("Validation Error: Please enter a valid email address.");
                continue;
            }
            return input;
        }
    }

    private String readOptionalEmail(String prompt, String currentEmail) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return currentEmail;
            }
            if (!input.matches(EMAIL_REGEX)) {
                System.out.println("Validation Error: Please enter a valid email address.");
                continue;
            }
            return input;
        }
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