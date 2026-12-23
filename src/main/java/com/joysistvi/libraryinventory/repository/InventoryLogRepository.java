package com.joysistvi.libraryinventory.repository;

import com.joysistvi.libraryinventory.config.DatabaseConfig;
import com.joysistvi.libraryinventory.model.InventoryLog;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryLogRepository {

    public int create(InventoryLog log) throws SQLException {
        String sql = "INSERT INTO inventory_logs (book_id, action, quantity_change, remarks) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, log.getBookId());
            ps.setString(2, log.getAction());
            ps.setInt(3, log.getQuantityChange());
            ps.setString(4, log.getRemarks());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public InventoryLog findById(int id) throws SQLException {
        String sql = "SELECT id, book_id, action, quantity_change, remarks, logged_at FROM inventory_logs WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<InventoryLog> findAll() throws SQLException {
        String sql = "SELECT id, book_id, action, quantity_change, remarks, logged_at FROM inventory_logs ORDER BY id";
        List<InventoryLog> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean update(InventoryLog log) throws SQLException {
        String sql = "UPDATE inventory_logs SET book_id = ?, action = ?, quantity_change = ?, remarks = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, log.getBookId());
            ps.setString(2, log.getAction());
            ps.setInt(3, log.getQuantityChange());
            ps.setString(4, log.getRemarks());
            ps.setInt(5, log.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int id) throws SQLException {
        String sql = "DELETE FROM inventory_logs WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private InventoryLog mapRow(ResultSet rs) throws SQLException {
        InventoryLog log = new InventoryLog();
        log.setId(rs.getInt("id"));
        log.setBookId(rs.getInt("book_id"));
        log.setAction(rs.getString("action"));
        log.setQuantityChange(rs.getInt("quantity_change"));
        log.setRemarks(rs.getString("remarks"));
        Timestamp loggedAt = rs.getTimestamp("logged_at");
        if (loggedAt != null) {
            log.setLoggedAt(loggedAt.toLocalDateTime());
        }
        return log;
    }
}
