package com.joysistvi.libraryinventory.cliview;

import com.joysistvi.libraryinventory.model.InventoryLog;
import com.joysistvi.libraryinventory.service.InventoryLogService;

import java.util.List;
import java.util.Scanner;

public class InventoryLogView {
    private final InventoryLogService inventoryLogService = new InventoryLogService();
    private final Scanner scanner;

    public InventoryLogView(Scanner scanner) {
        this.scanner = scanner;
    }

    public void showMenu() {
        while (true) {
            System.out.println("\n--- Inventory Logs Menu ---");
            System.out.println("1. Add Inventory Log");
            System.out.println("2. View All Logs");
            System.out.println("3. Find Log by ID");
            System.out.println("4. Update Log");
            System.out.println("5. Delete Log");
            System.out.println("0. Back");
            System.out.print("Choose: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> create();
                    case "2" -> listAll();
                    case "3" -> findById();
                    case "4" -> update();
                    case "5" -> delete();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void create() {
        int bookId = readInt("Book ID: ");
        System.out.print("Action (ADD/BORROW/RETURN/ADJUST): ");
        String action = scanner.nextLine();
        int qtyChange = readInt("Quantity Change: ");
        System.out.print("Remarks (optional): ");
        String remarks = scanner.nextLine();

        InventoryLog log = new InventoryLog();
        log.setBookId(bookId);
        log.setAction(action);
        log.setQuantityChange(qtyChange);
        log.setRemarks(remarks.isBlank() ? null : remarks);

        int id = inventoryLogService.createLog(log);
        System.out.println("Inventory log created with ID: " + id);
    }

    private void listAll() {
        List<InventoryLog> logs = inventoryLogService.getAllLogs();
        if (logs.isEmpty()) {
            System.out.println("No inventory logs found.");
            return;
        }
        for (InventoryLog l : logs) {
            printLog(l);
        }
    }

    private void findById() {
        int id = readInt("Log ID: ");
        InventoryLog l = inventoryLogService.getLogById(id);
        if (l == null) {
            System.out.println("Log not found.");
        } else {
            printLog(l);
        }
    }

    private void update() {
        int id = readInt("Log ID to update: ");
        InventoryLog existing = inventoryLogService.getLogById(id);
        if (existing == null) {
            System.out.println("Log not found.");
            return;
        }
        System.out.print("Action [" + existing.getAction() + "]: ");
        String action = scanner.nextLine();
        if (!action.isBlank()) existing.setAction(action);

        System.out.print("Quantity Change [" + existing.getQuantityChange() + "]: ");
        String qty = scanner.nextLine();
        if (!qty.isBlank()) existing.setQuantityChange(Integer.parseInt(qty.trim()));

        System.out.print("Remarks [" + existing.getRemarks() + "]: ");
        String remarks = scanner.nextLine();
        if (!remarks.isBlank()) existing.setRemarks(remarks);

        boolean ok = inventoryLogService.updateLog(existing);
        System.out.println(ok ? "Log updated." : "Update failed.");
    }

    private void delete() {
        int id = readInt("Log ID to delete: ");
        boolean ok = inventoryLogService.deleteLog(id);
        System.out.println(ok ? "Log deleted." : "Log not found.");
    }

    private void printLog(InventoryLog l) {
        System.out.printf("ID: %d | BookID: %d | Action: %s | QtyChange: %d | Remarks: %s | LoggedAt: %s%n",
                l.getId(), l.getBookId(), l.getAction(), l.getQuantityChange(), l.getRemarks(), l.getLoggedAt());
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(scanner.nextLine().trim());
    }
}
