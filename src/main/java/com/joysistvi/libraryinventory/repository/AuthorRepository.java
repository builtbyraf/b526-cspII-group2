package com.joysistvi.libraryinventory.repository;

import com.joysistvi.libraryinventory.config.DatabaseConfig;
import com.joysistvi.libraryinventory.model.Author;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class AuthorRepository {
    public int create(Author author) throws SQLException {
        String sql = "INSERT INTO authors (full_name, bio, is_archived) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, author.getFullName());
            if (author.getBio() != null) {
                stmt.setString(2, author.getBio());
            } else {
                stmt.setNull(2, Types.VARCHAR);
            }
            stmt.setBoolean(3, author.isArchived());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public Author findById(int id) throws SQLException {
        String sql = "SELECT id, full_name, bio, is_archived, created_at FROM authors WHERE id = ?";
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

    public List<Author> findAll() throws SQLException {
        String sql = "SELECT id, full_name, bio, is_archived, created_at FROM authors ORDER BY id";
        List<Author> authors = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                authors.add(mapRow(rs));
            }
        }
        return authors;
    }

    public boolean update(Author author) throws SQLException {
        String sql = "UPDATE authors SET full_name = ?, bio = ?, is_archived = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, author.getFullName());
            if (author.getBio() != null) {
                stmt.setString(2, author.getBio());
            } else {
                stmt.setNull(2, Types.VARCHAR);
            }
            stmt.setBoolean(3, author.isArchived());
            stmt.setInt(4, author.getId());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean archive(int id, boolean archived) throws SQLException {
        String sql = "UPDATE authors SET is_archived = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, archived);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int id) throws SQLException {
        String sql = "DELETE FROM authors WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    private Author mapRow(ResultSet rs) throws SQLException {
        Author author = new Author();
        author.setId(rs.getInt("id"));
        author.setFullName(rs.getString("full_name"));
        author.setBio(rs.getString("bio"));
        author.setArchived(rs.getBoolean("is_archived"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            author.setCreatedAt(createdAt.toLocalDateTime());
        }
        return author;
    }
}