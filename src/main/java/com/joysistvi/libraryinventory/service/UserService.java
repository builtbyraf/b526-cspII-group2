package com.joysistvi.libraryinventory.service;

import com.joysistvi.libraryinventory.model.User;
import com.joysistvi.libraryinventory.repository.UserRepository;

import java.sql.SQLException;
import java.util.List;

public class UserService {
    private final UserRepository userRepository = new UserRepository();

    public int createUser(User user) {
        validateUser(user, false);
        user.setFullName(user.getFullName().trim());
        user.setEmail(user.getEmail().trim().toLowerCase());
        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole("USER");
        } else {
            user.setRole(user.getRole().trim().toUpperCase());
        }
        try {
            return userRepository.create(user);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create user: " + e.getMessage(), e);
        }
    }

    public User getUserById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("User ID must be positive.");
        }
        try {
            return userRepository.findById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch user: " + e.getMessage(), e);
        }
    }

    public User getUserByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required.");
        }
        try {
            return userRepository.findByEmail(email.trim().toLowerCase());
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch user by email: " + e.getMessage(), e);
        }
    }

    public List<User> getAllUsers() {
        try {
            return userRepository.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch users: " + e.getMessage(), e);
        }
    }

    public boolean updateUser(User user) {
        validateUser(user, true);
        user.setFullName(user.getFullName().trim());
        user.setEmail(user.getEmail().trim().toLowerCase());
        try {
            return userRepository.update(user);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update user: " + e.getMessage(), e);
        }
    }

    public boolean archiveUser(int id, boolean archived) {
        if (id <= 0) {
            throw new IllegalArgumentException("User ID must be positive.");
        }
        try {
            return userRepository.archive(id, archived);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to archive user: " + e.getMessage(), e);
        }
    }

    public boolean deleteUser(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("User ID must be positive.");
        }
        try {
            return userRepository.deleteById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete user (user may have borrow records): " + e.getMessage(), e);
        }
    }

    private void validateUser(User user, boolean requireId) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }
        if (requireId && user.getId() <= 0) {
            throw new IllegalArgumentException("Valid user ID is required.");
        }
        if (user.getFullName() == null || user.getFullName().isBlank()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required.");
        }
        if (user.getPasswordHash() == null || user.getPasswordHash().isBlank()) {
            throw new IllegalArgumentException("Password hash is required.");
        }
    }
}
