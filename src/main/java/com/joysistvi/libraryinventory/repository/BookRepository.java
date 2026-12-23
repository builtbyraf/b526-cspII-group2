package com.joysistvi.libraryinventory.repository;

import com.joysistvi.libraryinventory.config.DatabaseConfig;
import com.joysistvi.libraryinventory.model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BookRepository {
    private static final String BASE_SELECT = """
            SELECT b.id, b.title, b.author_id, b.category_id, b.total_copies, b.available_copies,
                   b.is_archived, b.created_at,
                   a.full_name AS author_name, c.name AS category_name
            FROM books b
            LEFT JOIN authors a ON b.author_id = a.id
            LEFT JOIN categories c ON b.category_id = c.id
            """;

    public int create(Book book) throws SQLException {
        String sql = """
                INSERT INTO books (title, author_id, category_id, total_copies, available_copies, is_archived)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, book.getTitle());
            stmt.setInt(2, book.getAuthorId());
            stmt.setInt(3, book.getCategoryId());
            stmt.setInt(4, book.getTotalCopies());
            stmt.setInt(5, book.getAvailableCopies());
            stmt.setBoolean(6, book.isArchived());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public Book findById(int id) throws SQLException {
        String sql = BASE_SELECT + " WHERE b.id = ?";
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

    public List<Book> findAll() throws SQLException {
        String sql = BASE_SELECT + " ORDER BY b.id";
        List<Book> books = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                books.add(mapRow(rs));
            }
        }
        return books;
    }

    public boolean update(Book book) throws SQLException {
        String sql = """
                UPDATE books
                SET title = ?, author_id = ?, category_id = ?, total_copies = ?, available_copies = ?, is_archived = ?
                WHERE id = ?
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, book.getTitle());
            stmt.setInt(2, book.getAuthorId());
            stmt.setInt(3, book.getCategoryId());
            stmt.setInt(4, book.getTotalCopies());
            stmt.setInt(5, book.getAvailableCopies());
            stmt.setBoolean(6, book.isArchived());
            stmt.setInt(7, book.getId());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean archive(int id, boolean archived) throws SQLException {
        String sql = "UPDATE books SET is_archived = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, archived);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int id) throws SQLException {
        String sql = "DELETE FROM books WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean decrementAvailableCopies(int id) throws SQLException {
        String sql = """
                UPDATE books
                SET available_copies = available_copies - 1
                WHERE id = ? AND is_archived = 0 AND available_copies > 0
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean incrementAvailableCopies(int id) throws SQLException {
        String sql = """
                UPDATE books
                SET available_copies = available_copies + 1
                WHERE id = ? AND available_copies < total_copies
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public Map<Integer, String> findActiveAuthors() throws SQLException {
        String sql = "SELECT id, full_name FROM authors WHERE is_archived = 0 ORDER BY full_name, id";
        Map<Integer, String> authors = new LinkedHashMap<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                authors.put(rs.getInt("id"), rs.getString("full_name"));
            }
        }
        return authors;
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setId(rs.getInt("id"));
        book.setTitle(rs.getString("title"));
        book.setAuthorId(rs.getInt("author_id"));
        book.setCategoryId(rs.getInt("category_id"));
        book.setTotalCopies(rs.getInt("total_copies"));
        book.setAvailableCopies(rs.getInt("available_copies"));
        book.setArchived(rs.getBoolean("is_archived"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            book.setCreatedAt(createdAt.toLocalDateTime());
        }

        book.setAuthorName(rs.getString("author_name"));
        book.setCategoryName(rs.getString("category_name"));
        return book;
    }
}