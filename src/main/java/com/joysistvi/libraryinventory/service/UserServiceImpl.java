package com.joysistvi.libraryinventory.service;

import com.joysistvi.libraryinventory.model.User;
import com.joysistvi.libraryinventory.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserServiceImpl implements UserService {
    private static final int MAX_FULL_NAME_LENGTH = 100;
    private static final int MAX_EMAIL_LENGTH = 100;
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final String EMAIL_REGEX = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<User> getAllActiveUsers() {
        List<User> active = new ArrayList<>();
        try {
            for (User user : userRepository.findAll()) {
                if (!user.isArchived()) {
                    active.add(user);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
        return active;
    }

    @Override
    public List<User> getAllArchivedUsers() {
        List<User> archived = new ArrayList<>();
        try {
            for (User user : userRepository.findAll()) {
                if (user.isArchived()) {
                    archived.add(user);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
        return archived;
    }

    @Override
    public boolean createUser(String fullName, String email, String rawPassword, String role) {
        if (!isValidUserProfile(fullName, email)) {
            return false;
        }
        String trimmedPassword = rawPassword == null ? "" : rawPassword.trim();
        if (trimmedPassword.length() < MIN_PASSWORD_LENGTH) {
            System.out.println("Validation Error: Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
            return false;
        }
        String normalizedRole = role == null || role.trim().isEmpty() ? "USER" : role.trim().toUpperCase();
        if (!normalizedRole.equals("ADMIN") && !normalizedRole.equals("USER")) {
            System.out.println("Validation Error: Role must be ADMIN or USER.");
            return false;
        }

        String trimmedEmail = email.trim().toLowerCase();
        try {
            User existing = userRepository.findByEmail(trimmedEmail);
            if (existing != null) {
                if (existing.isArchived()) {
                    System.out.println("Validation Error: Email already exists in archived users. Restore them instead.");
                } else {
                    System.out.println("Validation Error: Email already exists.");
                }
                return false;
            }

            String hashedPassword = BCrypt.hashpw(trimmedPassword, BCrypt.gensalt());
            User user = new User();
            user.setFullName(fullName.trim());
            user.setEmail(trimmedEmail);
            user.setPasswordHash(hashedPassword);
            user.setRole(normalizedRole);
            user.setArchived(false);

            return userRepository.create(user) > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                System.out.println("Validation Error: Email already exists.");
            } else {
                System.out.println("Database Error: " + e.getMessage());
            }
            return false;
        }
    }

    @Override
    public boolean updateUser(int id, String fullName, String email, String rawPassword, String role) {
        if (id <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return false;
        }
        if (!isValidUserProfile(fullName, email)) {
            return false;
        }
        String normalizedRole = role == null ? "" : role.trim().toUpperCase();
        if (!normalizedRole.equals("ADMIN") && !normalizedRole.equals("USER")) {
            System.out.println("Validation Error: Role must be ADMIN or USER.");
            return false;
        }

        try {
            User existing = userRepository.findById(id);
            if (existing == null || existing.isArchived()) {
                System.out.println("Validation Error: Active user not found.");
                return false;
            }
            if (isActiveAdmin(existing) && !"ADMIN".equals(normalizedRole) && countActiveAdmins() <= 1) {
                System.out.println("Validation Error: Cannot demote the last active ADMIN account.");
                return false;
            }

            String trimmedEmail = email.trim().toLowerCase();
            User emailOwner = userRepository.findByEmail(trimmedEmail);
            if (emailOwner != null && emailOwner.getId() != id) {
                if (emailOwner.isArchived()) {
                    System.out.println("Validation Error: Email already exists in archived users.");
                } else {
                    System.out.println("Validation Error: Email already exists.");
                }
                return false;
            }

            String passwordToStore = existing.getPasswordHash();
            String trimmedPassword = rawPassword == null ? "" : rawPassword.trim();
            if (!trimmedPassword.isEmpty()) {
                if (trimmedPassword.length() < MIN_PASSWORD_LENGTH) {
                    System.out.println("Validation Error: Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
                    return false;
                }
                passwordToStore = BCrypt.hashpw(trimmedPassword, BCrypt.gensalt());
            }

            User user = new User();
            user.setId(id);
            user.setFullName(fullName.trim());
            user.setEmail(trimmedEmail);
            user.setPasswordHash(passwordToStore);
            user.setRole(normalizedRole);
            user.setArchived(existing.isArchived());

            return userRepository.update(user);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                System.out.println("Validation Error: Email already exists.");
            } else {
                System.out.println("Database Error: " + e.getMessage());
            }
            return false;
        }
    }

    @Override
    public boolean deleteUser(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return false;
        }
        try {
            User existing = userRepository.findById(id);
            if (isActiveAdmin(existing) && countActiveAdmins() <= 1) {
                System.out.println("Validation Error: Cannot delete the last active ADMIN account.");
                return false;
            }
            return userRepository.deleteById(id);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                System.out.println("Validation Error: Cannot delete user because they have borrow records. Archive them instead.");
            } else {
                System.out.println("Database Error: " + e.getMessage());
            }
            return false;
        }
    }

    @Override
    public boolean archiveUser(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return false;
        }
        try {
            User existing = userRepository.findById(id);
            if (isActiveAdmin(existing) && countActiveAdmins() <= 1) {
                System.out.println("Validation Error: Cannot archive the last active ADMIN account.");
                return false;
            }
            return userRepository.archive(id, true);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean restoreUser(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return false;
        }
        try {
            return userRepository.archive(id, false);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<User> searchUsers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        String query = keyword.trim().toLowerCase();
        List<User> results = new ArrayList<>();
        try {
            for (User user : userRepository.findAll()) {
                if (user.isArchived()) {
                    continue;
                }
                boolean matchesName = user.getFullName() != null && user.getFullName().toLowerCase().contains(query);
                boolean matchesEmail = user.getEmail() != null && user.getEmail().toLowerCase().contains(query);
                if (matchesName || matchesEmail) {
                    results.add(user);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
        return results;
    }

    @Override
    public User loginUser(String email, String rawPassword) {
        String trimmedEmail = email == null ? "" : email.trim().toLowerCase();
        String trimmedPassword = rawPassword == null ? "" : rawPassword.trim();
        if (trimmedEmail.isEmpty() || trimmedPassword.isEmpty()) {
            System.out.println("Validation Error: Email and password are required.");
            return null;
        }

        try {
            User existing = userRepository.findByEmail(trimmedEmail);
            if (existing == null || existing.isArchived() || existing.getPasswordHash() == null) {
                return null;
            }
            if (BCrypt.checkpw(trimmedPassword, existing.getPasswordHash())) {
                return existing;
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Login Error: Account password hash is invalid. Please update it in Users Management.");
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
        return null;
    }

    @Override
    public User findById(int id) {
        if (id <= 0) {
            return null;
        }
        try {
            return userRepository.findById(id);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return null;
        }
    }

    @Override
    public User findByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        try {
            return userRepository.findByEmail(email.trim().toLowerCase());
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return null;
        }
    }

    private boolean isActiveAdmin(User user) {
        return user != null
                && !user.isArchived()
                && user.getRole() != null
                && "ADMIN".equalsIgnoreCase(user.getRole().trim());
    }

    private int countActiveAdmins() throws SQLException {
        int count = 0;
        for (User user : userRepository.findAll()) {
            if (isActiveAdmin(user)) {
                count++;
            }
        }
        return count;
    }

    private boolean isValidUserProfile(String fullName, String email) {
        String trimmedFullName = fullName == null ? "" : fullName.trim();
        if (trimmedFullName.isEmpty()) {
            System.out.println("Validation Error: Full name cannot be blank.");
            return false;
        }
        if (trimmedFullName.length() > MAX_FULL_NAME_LENGTH) {
            System.out.println("Validation Error: Full name cannot exceed " + MAX_FULL_NAME_LENGTH + " characters.");
            return false;
        }

        String trimmedEmail = email == null ? "" : email.trim();
        if (trimmedEmail.isEmpty() || !trimmedEmail.matches(EMAIL_REGEX)) {
            System.out.println("Validation Error: Please enter a valid email address.");
            return false;
        }
        if (trimmedEmail.length() > MAX_EMAIL_LENGTH) {
            System.out.println("Validation Error: Email cannot exceed " + MAX_EMAIL_LENGTH + " characters.");
            return false;
        }
        return true;
    }
}