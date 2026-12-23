package com.joysistvi.libraryinventory.service;

import com.joysistvi.libraryinventory.model.Book;
import com.joysistvi.libraryinventory.model.BorrowRecord;
import com.joysistvi.libraryinventory.model.InventoryLog;
import com.joysistvi.libraryinventory.model.User;
import com.joysistvi.libraryinventory.repository.BookRepository;
import com.joysistvi.libraryinventory.repository.BorrowRecordRepository;
import com.joysistvi.libraryinventory.repository.InventoryLogRepository;
import com.joysistvi.libraryinventory.repository.UserRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BorrowRecordServiceImpl implements BorrowRecordService {
    private static final int MAX_REMARKS_LENGTH = 255;

    private final BorrowRecordRepository borrowRecordRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final InventoryLogRepository inventoryLogRepository;

    public BorrowRecordServiceImpl(BorrowRecordRepository borrowRecordRepository,
                                   BookRepository bookRepository,
                                   UserRepository userRepository,
                                   InventoryLogRepository inventoryLogRepository) {
        this.borrowRecordRepository = borrowRecordRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.inventoryLogRepository = inventoryLogRepository;
    }

    @Override
    public List<BorrowRecord> getAllRecords() {
        try {
            return borrowRecordRepository.findAll();
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public List<BorrowRecord> getActiveBorrows() {
        List<BorrowRecord> active = new ArrayList<>();
        try {
            for (BorrowRecord record : borrowRecordRepository.findAll()) {
                if (!"RETURNED".equalsIgnoreCase(record.getStatus())) {
                    active.add(record);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
        return active;
    }

    @Override
    public List<BorrowRecord> getReturnedRecords() {
        List<BorrowRecord> returned = new ArrayList<>();
        try {
            for (BorrowRecord record : borrowRecordRepository.findAll()) {
                if ("RETURNED".equalsIgnoreCase(record.getStatus())) {
                    returned.add(record);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
        return returned;
    }

    @Override
    public List<BorrowRecord> getOverdueRecords() {
        List<BorrowRecord> overdue = new ArrayList<>();
        LocalDate today = LocalDate.now();
        try {
            for (BorrowRecord record : borrowRecordRepository.findAll()) {
                if (!"RETURNED".equalsIgnoreCase(record.getStatus())
                        && record.getDueDate() != null
                        && record.getDueDate().isBefore(today)) {
                    overdue.add(record);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
        return overdue;
    }

    @Override
    public List<BorrowRecord> getRecordsByUser(int userId) {
        if (userId <= 0) {
            return new ArrayList<>();
        }
        try {
            return borrowRecordRepository.findByUserId(userId);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public boolean borrowBook(int userId, int bookId, LocalDate dueDate) {
        if (userId <= 0) {
            System.out.println("Validation Error: Please select a valid user.");
            return false;
        }
        if (bookId <= 0) {
            System.out.println("Validation Error: Please select a valid book.");
            return false;
        }
        LocalDate borrowDate = LocalDate.now();
        if (dueDate == null || dueDate.isBefore(borrowDate)) {
            System.out.println("Validation Error: Due date cannot be before today (" + borrowDate + ").");
            return false;
        }

        boolean stockDecremented = false;
        try {
            User user = userRepository.findById(userId);
            if (user == null || user.isArchived()) {
                System.out.println("Validation Error: Selected user does not exist or is archived.");
                return false;
            }

            Book book = bookRepository.findById(bookId);
            if (book == null || book.isArchived()) {
                System.out.println("Validation Error: Selected book does not exist or is archived.");
                return false;
            }
            if (book.getAvailableCopies() <= 0) {
                System.out.println("Validation Error: No available copies left for \"" + book.getTitle() + "\".");
                return false;
            }

            if (!bookRepository.decrementAvailableCopies(bookId)) {
                System.out.println("Validation Error: No available copies left for \"" + book.getTitle() + "\".");
                return false;
            }
            stockDecremented = true;

            BorrowRecord record = new BorrowRecord();
            record.setUserId(userId);
            record.setBookId(bookId);
            record.setBorrowDate(borrowDate);
            record.setDueDate(dueDate);
            record.setReturnDate(null);
            record.setStatus("BORROWED");

            int recordId = borrowRecordRepository.create(record);
            if (recordId <= 0) {
                rollbackStockDecrement(bookId);
                return false;
            }

            logStockChange(bookId, "BORROWED", -1,
                    "Borrowed by " + user.getFullName() + " (Record #" + recordId + ")");
            return true;
        } catch (SQLException e) {
            if (stockDecremented) {
                rollbackStockDecrement(bookId);
            }
            if (e.getErrorCode() == 1452) {
                System.out.println("Validation Error: Referenced user or book does not exist.");
            } else {
                System.out.println("Database Error: " + e.getMessage());
            }
            return false;
        }
    }

    @Override
    public boolean returnBook(int recordId, LocalDate returnDate) {
        if (recordId <= 0) {
            System.out.println("Validation Error: Borrow record ID must be greater than 0.");
            return false;
        }
        if (returnDate == null) {
            System.out.println("Validation Error: Return date is required.");
            return false;
        }

        BorrowRecord existing = null;
        LocalDate previousReturnDate = null;
        String previousStatus = null;
        boolean recordUpdated = false;
        try {
            existing = borrowRecordRepository.findById(recordId);
            if (existing == null) {
                System.out.println("Validation Error: Borrow record not found.");
                return false;
            }
            if ("RETURNED".equalsIgnoreCase(existing.getStatus())) {
                System.out.println("Validation Error: This book has already been returned.");
                return false;
            }
            if (existing.getBorrowDate() != null && returnDate.isBefore(existing.getBorrowDate())) {
                System.out.println("Validation Error: Return date cannot be before borrow date (" + existing.getBorrowDate() + ").");
                return false;
            }

            previousReturnDate = existing.getReturnDate();
            previousStatus = existing.getStatus();

            existing.setReturnDate(returnDate);
            existing.setStatus("RETURNED");
            if (!borrowRecordRepository.update(existing)) {
                return false;
            }
            recordUpdated = true;

            boolean restocked = bookRepository.incrementAvailableCopies(existing.getBookId());
            if (!restocked) {
                System.out.println("Warning: Record marked returned, but available copies were already at total stock.");
            }

            String borrower = existing.getUserName() != null ? existing.getUserName() : "User #" + existing.getUserId();
            logStockChange(existing.getBookId(), "RETURNED", 1,
                    "Returned by " + borrower + " (Record #" + recordId + ")");
            return true;
        } catch (SQLException e) {
            if (recordUpdated) {
                rollbackReturnUpdate(existing, previousReturnDate, previousStatus);
            }
            System.out.println("Database Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateDueDate(int recordId, LocalDate newDueDate) {
        if (recordId <= 0) {
            System.out.println("Validation Error: Borrow record ID must be greater than 0.");
            return false;
        }
        if (newDueDate == null) {
            System.out.println("Validation Error: New due date is required.");
            return false;
        }

        try {
            BorrowRecord existing = borrowRecordRepository.findById(recordId);
            if (existing == null) {
                System.out.println("Validation Error: Borrow record not found.");
                return false;
            }
            if ("RETURNED".equalsIgnoreCase(existing.getStatus())) {
                System.out.println("Validation Error: Cannot change the due date of a returned record.");
                return false;
            }
            if (existing.getBorrowDate() != null && newDueDate.isBefore(existing.getBorrowDate())) {
                System.out.println("Validation Error: Due date cannot be before borrow date (" + existing.getBorrowDate() + ").");
                return false;
            }

            existing.setDueDate(newDueDate);
            existing.setStatus(newDueDate.isBefore(LocalDate.now()) ? "OVERDUE" : "BORROWED");
            return borrowRecordRepository.update(existing);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteRecord(int recordId) {
        if (recordId <= 0) {
            System.out.println("Validation Error: Borrow record ID must be greater than 0.");
            return false;
        }

        try {
            BorrowRecord existing = borrowRecordRepository.findById(recordId);
            if (existing == null) {
                System.out.println("Validation Error: Borrow record not found.");
                return false;
            }
            if (!"RETURNED".equalsIgnoreCase(existing.getStatus())) {
                System.out.println("Validation Error: Cannot delete an active borrow record. Mark it as returned first.");
                return false;
            }
            return borrowRecordRepository.deleteById(recordId);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<BorrowRecord> searchRecords(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        String query = keyword.trim().toLowerCase();
        List<BorrowRecord> results = new ArrayList<>();
        try {
            for (BorrowRecord record : borrowRecordRepository.findAll()) {
                String displayStatus = getEffectiveStatus(record).toLowerCase();
                boolean matchesUser = record.getUserName() != null && record.getUserName().toLowerCase().contains(query);
                boolean matchesEmail = record.getUserEmail() != null && record.getUserEmail().toLowerCase().contains(query);
                boolean matchesBook = record.getBookTitle() != null && record.getBookTitle().toLowerCase().contains(query);
                boolean matchesStatus = displayStatus.contains(query);
                if (matchesUser || matchesEmail || matchesBook || matchesStatus) {
                    results.add(record);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
        return results;
    }

    @Override
    public BorrowRecord findById(int id) {
        if (id <= 0) {
            return null;
        }
        try {
            return borrowRecordRepository.findById(id);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return null;
        }
    }

    private String getEffectiveStatus(BorrowRecord record) {
        if ("RETURNED".equalsIgnoreCase(record.getStatus())) {
            return "RETURNED";
        }
        if (record.getDueDate() != null && record.getDueDate().isBefore(LocalDate.now())) {
            return "OVERDUE";
        }
        return record.getStatus() != null ? record.getStatus().toUpperCase() : "BORROWED";
    }

    private void rollbackStockDecrement(int bookId) {
        try {
            bookRepository.incrementAvailableCopies(bookId);
        } catch (SQLException e) {
            System.out.println("Warning: Failed to restore available copies after borrow error: " + e.getMessage());
        }
    }

    private void rollbackReturnUpdate(BorrowRecord record, LocalDate previousReturnDate, String previousStatus) {
        try {
            record.setReturnDate(previousReturnDate);
            record.setStatus(previousStatus);
            borrowRecordRepository.update(record);
        } catch (SQLException e) {
            System.out.println("Warning: Failed to revert borrow record after restock error: " + e.getMessage());
        }
    }

    private void logStockChange(int bookId, String action, int quantityChange, String remarks) {
        try {
            InventoryLog log = new InventoryLog();
            log.setBookId(bookId);
            log.setAction(action);
            log.setQuantityChange(quantityChange);
            log.setRemarks(truncate(remarks, MAX_REMARKS_LENGTH));
            inventoryLogRepository.create(log);
        } catch (SQLException e) {
            System.out.println("Warning: Borrow record saved, but failed to write inventory log: " + e.getMessage());
        }
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength - 3) + "...";
    }
}