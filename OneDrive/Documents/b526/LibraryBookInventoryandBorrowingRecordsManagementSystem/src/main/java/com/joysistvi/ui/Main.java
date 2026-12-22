package com.joysistvi.ui;

import com.joysistvi.config.DbConnection;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        try (Connection conn = DbConnection.getConnection()) {
            System.out.println("Connected to library_db!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}