package com.joysistvi.libraryinventory.service;

import com.joysistvi.libraryinventory.model.InventoryLog;
import com.joysistvi.libraryinventory.repository.InventoryLogRepository;

import java.sql.SQLException;
import java.util.List;

public class InventoryLogService {
    private final InventoryLogRepository inventoryLogRepository = new InventoryLogRepository();

    public int createLog(InventoryLog log) {
        if (log == null || log.getBookId() <= 0) {
            throw new IllegalArgumentException("Valid book ID is required.");
        }
        if (log.getAction() == null || log.getAction().isBlank()) {
            throw new IllegalArgumentException("Action is required.");
        }
        log.setAction(log.getAction().trim().toUpperCase());
        try {
            return inventoryLogRepository.create(log);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create inventory log: " + e.getMessage(), e);
        }
    }

    public InventoryLog getLogById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Log ID must be positive.");
        }
        try {
            return inventoryLogRepository.findById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch inventory log: " + e.getMessage(), e);
        }
    }

    public List<InventoryLog> getAllLogs() {
        try {
            return inventoryLogRepository.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch inventory logs: " + e.getMessage(), e);
        }
    }

    public boolean updateLog(InventoryLog log) {
        if (log == null || log.getId() <= 0) {
            throw new IllegalArgumentException("Valid log ID is required.");
        }
        if (log.getAction() == null || log.getAction().isBlank()) {
            throw new IllegalArgumentException("Action is required.");
        }
        log.setAction(log.getAction().trim().toUpperCase());
        try {
            return inventoryLogRepository.update(log);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update inventory log: " + e.getMessage(), e);
        }
    }

    public boolean deleteLog(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Log ID must be positive.");
        }
        try {
            return inventoryLogRepository.deleteById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete inventory log: " + e.getMessage(), e);
        }
    }
}
