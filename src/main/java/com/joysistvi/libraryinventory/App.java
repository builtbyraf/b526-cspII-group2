package com.joysistvi.libraryinventory;

import com.joysistvi.libraryinventory.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.SQLException;

public class App {
    public static void main(String[] args) {
        try (Connection conn = DatabaseConfig.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("✔ Connected to " + conn.getCatalog() + " successfully.");
            }
        } catch (SQLException e) {
            System.out.println("✖ Connection failed: " + e.getMessage());
        }
    }
}