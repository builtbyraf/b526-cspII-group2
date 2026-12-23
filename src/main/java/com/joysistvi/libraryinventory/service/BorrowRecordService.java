package com.joysistvi.libraryinventory.service;

import com.joysistvi.libraryinventory.model.BorrowRecord;

import java.time.LocalDate;
import java.util.List;

public interface BorrowRecordService {
    List<BorrowRecord> getAllRecords();
    List<BorrowRecord> getActiveBorrows();
    List<BorrowRecord> getReturnedRecords();
    List<BorrowRecord> getOverdueRecords();
    List<BorrowRecord> getRecordsByUser(int userId);
    boolean borrowBook(int userId, int bookId, LocalDate dueDate);
    boolean returnBook(int recordId, LocalDate returnDate);
    boolean updateDueDate(int recordId, LocalDate newDueDate);
    boolean deleteRecord(int recordId);
    List<BorrowRecord> searchRecords(String keyword);
    BorrowRecord findById(int id);
}