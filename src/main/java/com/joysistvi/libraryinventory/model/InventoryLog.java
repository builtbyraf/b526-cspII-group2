package com.joysistvi.libraryinventory.model;

import java.time.LocalDateTime;

public class InventoryLog {
    private int id;
    private int bookId;
    private String action;
    private int quantityChange;
    private String remarks;
    private LocalDateTime loggedAt;

    public InventoryLog() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public int getQuantityChange() { return quantityChange; }
    public void setQuantityChange(int quantityChange) { this.quantityChange = quantityChange; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public LocalDateTime getLoggedAt() { return loggedAt; }
    public void setLoggedAt(LocalDateTime loggedAt) { this.loggedAt = loggedAt; }
}
