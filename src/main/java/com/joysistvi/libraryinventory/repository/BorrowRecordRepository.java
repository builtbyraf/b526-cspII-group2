package com.joysistvi.libraryinventory.repository;

import com.joysistvi.libraryinventory.config.DatabaseConfig;
import com.joysistvi.libraryinventory.model.BorrowRecord;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class BorrowRecordRepository {
    private static final String BASE_SELECT = """
            SELECT br.id, br.user_id, br.book_id, br.borrow_date, br.due_date, br.return_date, br.status,
                   u.full_name AS user_name, u.email AS user_email,
                   b.title AS book_title
            FROM borrow_records br
            LEFT JOIN users u ON br.user_id = u.id
            LEFT JOIN books b ON br.book_id = b.id
            """;

    public int create(BorrowRecord record) throws SQLException {
        String sql = """
                INSERT INTO borrow_records (user_id, book_id, borrow_date, due_date, return_date, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, record.getUserId());
            stmt.setInt(2, record.getBookId());
            stmt.setDate(3, Date.valueOf(record.getBorrowDate()));
            stmt.setDate(4, Date.valueOf(record.getDueDate()));
            if (record.getReturnDate() != null) {
                stmt.setDate(5, Date.valueOf(record.getReturnDate()));
            } else {
                stmt.setNull(5, Types.DATE);
            }
            stmt.setString(6, record.getStatus());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public BorrowRecord findById(int id) throws SQLException {
        String sql = BASE_SELECT + " WHERE br.id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<BorrowRecord> findAll() throws SQLException {
        String sql = BASE_SELECT + " ORDER BY br.id DESC";
        List<BorrowRecord> records = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                records.add(mapRow(rs));
            }
        }
        return records;
    }

    public List<BorrowRecord> findByUserId(int userId) throws SQLException {
        String sql = BASE_SELECT + " WHERE br.user_id = ? ORDER BY br.id DESC";
        List<BorrowRecord> records = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapRow(rs));
                }
            }
        }
        return records;
    }

    public boolean update(BorrowRecord record) throws SQLException {
        String sql = """
                UPDATE borrow_records
                SET user_id = ?, book_id = ?, borrow_date = ?, due_date = ?, return_date = ?, status = ?
                WHERE id = ?
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, record.getUserId());
            stmt.setInt(2, record.getBookId());
            stmt.setDate(3, Date.valueOf(record.getBorrowDate()));
            stmt.setDate(4, Date.valueOf(record.getDueDate()));
            if (record.getReturnDate() != null) {
                stmt.setDate(5, Date.valueOf(record.getReturnDate()));
            } else {
                stmt.setNull(5, Types.DATE);
            }
            stmt.setString(6, record.getStatus());
            stmt.setInt(7, record.getId());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int id) throws SQLException {
        String sql = "DELETE FROM borrow_records WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    private BorrowRecord mapRow(ResultSet rs) throws SQLException {
        BorrowRecord record = new BorrowRecord();
        record.setId(rs.getInt("id"));
        record.setUserId(rs.getInt("user_id"));
        record.setBookId(rs.getInt("book_id"));

        Date borrowDate = rs.getDate("borrow_date");
        Date dueDate = rs.getDate("due_date");
        Date returnDate = rs.getDate("return_date");
        if (borrowDate != null) {
            record.setBorrowDate(borrowDate.toLocalDate());
        }
        if (dueDate != null) {
            record.setDueDate(dueDate.toLocalDate());
        }
        if (returnDate != null) {
            record.setReturnDate(returnDate.toLocalDate());
        }

        record.setStatus(rs.getString("status"));
        record.setUserName(rs.getString("user_name"));
        record.setUserEmail(rs.getString("user_email"));
        record.setBookTitle(rs.getString("book_title"));
        return record;
    }
}