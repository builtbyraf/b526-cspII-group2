package com.joysistvi.libraryinventory.service;

import com.joysistvi.libraryinventory.model.InventoryLog;
import com.joysistvi.libraryinventory.repository.InventoryLogRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class InventoryLogServiceImpl implements InventoryLogService {
    private static final int MAX_REMARKS_LENGTH = 255;
    private static final Set<String> VALID_ACTIONS = Set.of("ADDED", "BORROWED", "RETURNED", "LOST");

    private final InventoryLogRepository inventoryLogRepository;

    public InventoryLogServiceImpl(InventoryLogRepository inventoryLogRepository) {
        this.inventoryLogRepository = inventoryLogRepository;
    }

    @Override
    public List<InventoryLog> getAllLogs() {
        try {
            return inventoryLogRepository.findAll();
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public boolean createLog(int bookId, String action, int quantityChange, String remarks) {
        if (!isValidLog(bookId, action, quantityChange, remarks)) {
            return false;
        }
        try {
            InventoryLog log = new InventoryLog();
            log.setBookId(bookId);
            log.setAction(action.trim().toUpperCase());
            log.setQuantityChange(quantityChange);
            log.setRemarks(normalizeRemarks(remarks));
            return inventoryLogRepository.create(log) > 0;
        } catch (SQLException e) {
            handleSqlException(e);
            return false;
        }
    }

    @Override
    public boolean updateLog(int id, int bookId, String action, int quantityChange, String remarks) {
        if (id <= 0) {
            System.out.println("Validation Error: Log ID must be greater than 0.");
            return false;
        }
        if (!isValidLog(bookId, action, quantityChange, remarks)) {
            return false;
        }
        try {
            InventoryLog existing = inventoryLogRepository.findById(id);
            if (existing == null) {
                System.out.println("Validation Error: Inventory log not found.");
                return false;
            }

            existing.setId(id);
            existing.setBookId(bookId);
            existing.setAction(action.trim().toUpperCase());
            existing.setQuantityChange(quantityChange);
            existing.setRemarks(normalizeRemarks(remarks));
            return inventoryLogRepository.update(existing);
        } catch (SQLException e) {
            handleSqlException(e);
            return false;
        }
    }

    @Override
    public boolean deleteLog(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Log ID must be greater than 0.");
            return false;
        }
        try {
            return inventoryLogRepository.deleteById(id);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<InventoryLog> searchLogs(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        String query = keyword.trim().toLowerCase();
        List<InventoryLog> results = new ArrayList<>();
        try {
            for (InventoryLog log : inventoryLogRepository.findAll()) {
                boolean matchesAction = log.getAction() != null && log.getAction().toLowerCase().contains(query);
                boolean matchesRemarks = log.getRemarks() != null && log.getRemarks().toLowerCase().contains(query);
                boolean matchesBookId = String.valueOf(log.getBookId()).equals(query);
                if (matchesAction || matchesRemarks || matchesBookId) {
                    results.add(log);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
        return results;
    }

    @Override
    public InventoryLog findById(int id) {
        if (id <= 0) {
            return null;
        }
        try {
            return inventoryLogRepository.findById(id);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return null;
        }
    }

    private String normalizeRemarks(String remarks) {
        if (remarks == null || remarks.trim().isEmpty()) {
            return null;
        }
        return remarks.trim();
    }

    private boolean isValidLog(int bookId, String action, int quantityChange, String remarks) {
        if (bookId <= 0) {
            System.out.println("Validation Error: Book ID must be greater than 0.");
            return false;
        }
        String normalizedAction = action == null ? "" : action.trim().toUpperCase();
        if (!VALID_ACTIONS.contains(normalizedAction)) {
            System.out.println("Validation Error: Action must be one of: ADDED, BORROWED, RETURNED, LOST.");
            return false;
        }
        if (quantityChange == 0) {
            System.out.println("Validation Error: Quantity change cannot be 0.");
            return false;
        }
        if ((normalizedAction.equals("ADDED") || normalizedAction.equals("RETURNED")) && quantityChange < 0) {
            System.out.println("Validation Error: Quantity change must be positive for " + normalizedAction + ".");
            return false;
        }
        if ((normalizedAction.equals("BORROWED") || normalizedAction.equals("LOST")) && quantityChange > 0) {
            System.out.println("Validation Error: Quantity change must be negative for " + normalizedAction + ".");
            return false;
        }
        if (remarks != null && remarks.trim().length() > MAX_REMARKS_LENGTH) {
            System.out.println("Validation Error: Remarks cannot exceed " + MAX_REMARKS_LENGTH + " characters.");
            return false;
        }
        return true;
    }

    private void handleSqlException(SQLException e) {
        if (e.getErrorCode() == 1452) {
            System.out.println("Validation Error: Referenced book ID does not exist.");
        } else if (e.getErrorCode() == 4025) {
            System.out.println("Validation Error: Database constraint check failed: " + e.getMessage());
        } else {
            System.out.println("Database Error: " + e.getMessage());
        }
    }
}