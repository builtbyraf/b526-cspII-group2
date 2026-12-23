package com.joysistvi.libraryinventory.service;

import com.joysistvi.libraryinventory.model.Author;
import com.joysistvi.libraryinventory.repository.AuthorRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AuthorServiceImpl implements AuthorService {
    private static final int MAX_FULL_NAME_LENGTH = 100;
    private static final int MAX_BIO_LENGTH = 1000;

    private final AuthorRepository authorRepository;

    public AuthorServiceImpl(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    @Override
    public List<Author> getAllActiveAuthors() {
        List<Author> active = new ArrayList<>();
        try {
            for (Author author : authorRepository.findAll()) {
                if (!author.isArchived()) {
                    active.add(author);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
        return active;
    }

    @Override
    public List<Author> getAllArchivedAuthors() {
        List<Author> archived = new ArrayList<>();
        try {
            for (Author author : authorRepository.findAll()) {
                if (author.isArchived()) {
                    archived.add(author);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
        return archived;
    }

    @Override
    public boolean createAuthor(String fullName, String bio) {
        if (!isValidAuthor(fullName, bio)) {
            return false;
        }
        String trimmedName = fullName.trim();
        try {
            for (Author existing : authorRepository.findAll()) {
                if (existing.getFullName() != null && existing.getFullName().equalsIgnoreCase(trimmedName)) {
                    if (existing.isArchived()) {
                        System.out.println("Validation Error: Author already exists in archived authors. Restore them instead.");
                    } else {
                        System.out.println("Validation Error: Author already exists.");
                    }
                    return false;
                }
            }

            Author author = new Author();
            author.setFullName(trimmedName);
            author.setBio(normalizeBio(bio));
            author.setArchived(false);
            return authorRepository.create(author) > 0;
        } catch (SQLException e) {
            handleSqlException(e);
            return false;
        }
    }

    @Override
    public boolean updateAuthor(int id, String fullName, String bio) {
        if (id <= 0) {
            System.out.println("Validation Error: Author ID must be greater than 0.");
            return false;
        }
        if (!isValidAuthor(fullName, bio)) {
            return false;
        }

        String trimmedName = fullName.trim();
        try {
            Author existing = authorRepository.findById(id);
            if (existing == null || existing.isArchived()) {
                System.out.println("Validation Error: Active author not found.");
                return false;
            }

            for (Author other : authorRepository.findAll()) {
                if (other.getId() != id && other.getFullName() != null && other.getFullName().equalsIgnoreCase(trimmedName)) {
                    if (other.isArchived()) {
                        System.out.println("Validation Error: Author name already exists in archived authors.");
                    } else {
                        System.out.println("Validation Error: Author name already exists.");
                    }
                    return false;
                }
            }

            existing.setId(id);
            existing.setFullName(trimmedName);
            existing.setBio(normalizeBio(bio));
            return authorRepository.update(existing);
        } catch (SQLException e) {
            handleSqlException(e);
            return false;
        }
    }

    @Override
    public boolean deleteAuthor(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Author ID must be greater than 0.");
            return false;
        }
        try {
            return authorRepository.deleteById(id);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                System.out.println("Validation Error: Cannot delete author because they are referenced by books. Archive them instead.");
            } else {
                System.out.println("Database Error: " + e.getMessage());
            }
            return false;
        }
    }

    @Override
    public boolean archiveAuthor(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Author ID must be greater than 0.");
            return false;
        }
        try {
            return authorRepository.archive(id, true);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean restoreAuthor(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Author ID must be greater than 0.");
            return false;
        }
        try {
            return authorRepository.archive(id, false);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Author> searchAuthors(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        String query = keyword.trim().toLowerCase();
        List<Author> results = new ArrayList<>();
        try {
            for (Author author : authorRepository.findAll()) {
                if (author.isArchived()) {
                    continue;
                }
                boolean matchesName = author.getFullName() != null && author.getFullName().toLowerCase().contains(query);
                boolean matchesBio = author.getBio() != null && author.getBio().toLowerCase().contains(query);
                if (matchesName || matchesBio) {
                    results.add(author);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
        return results;
    }

    @Override
    public Author findById(int id) {
        if (id <= 0) {
            return null;
        }
        try {
            return authorRepository.findById(id);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return null;
        }
    }

    private String normalizeBio(String bio) {
        if (bio == null || bio.trim().isEmpty()) {
            return null;
        }
        return bio.trim();
    }

    private boolean isValidAuthor(String fullName, String bio) {
        String trimmedName = fullName == null ? "" : fullName.trim();
        if (trimmedName.isEmpty()) {
            System.out.println("Validation Error: Author name cannot be blank.");
            return false;
        }
        if (trimmedName.length() > MAX_FULL_NAME_LENGTH) {
            System.out.println("Validation Error: Author name cannot exceed " + MAX_FULL_NAME_LENGTH + " characters.");
            return false;
        }
        if (bio != null && bio.trim().length() > MAX_BIO_LENGTH) {
            System.out.println("Validation Error: Bio cannot exceed " + MAX_BIO_LENGTH + " characters.");
            return false;
        }
        return true;
    }

    private void handleSqlException(SQLException e) {
        if (e.getErrorCode() == 1062) {
            System.out.println("Validation Error: Author already exists.");
        } else {
            System.out.println("Database Error: " + e.getMessage());
        }
    }
}