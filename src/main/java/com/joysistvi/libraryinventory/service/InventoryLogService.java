package com.joysistvi.libraryinventory.service;

import com.joysistvi.libraryinventory.model.InventoryLog;

import java.util.List;

public interface InventoryLogService {
    List<InventoryLog> getAllLogs();
    boolean createLog(int bookId, String action, int quantityChange, String remarks);
    boolean updateLog(int id, int bookId, String action, int quantityChange, String remarks);
    boolean deleteLog(int id);
    List<InventoryLog> searchLogs(String keyword);
    InventoryLog findById(int id);
}