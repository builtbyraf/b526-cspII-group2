package com.joysistvi.libraryinventory.service;

import com.joysistvi.libraryinventory.model.Book;
import com.joysistvi.libraryinventory.model.Category;
import com.joysistvi.libraryinventory.model.InventoryLog;
import com.joysistvi.libraryinventory.repository.BookRepository;
import com.joysistvi.libraryinventory.repository.CategoryRepository;
import com.joysistvi.libraryinventory.repository.InventoryLogRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BookServiceImpl implements BookService {
    private static final int MAX_TITLE_LENGTH = 150;
    private static final int MAX_REMARKS_LENGTH = 255;

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final InventoryLogRepository inventoryLogRepository;

    public BookServiceImpl(BookRepository bookRepository,
                           CategoryRepository categoryRepository,
                           InventoryLogRepository inventoryLogRepository) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
        this.inventoryLogRepository = inventoryLogRepository;
    }

    @Override
    public List<Book> getAllActiveBooks() {
        List<Book> active = new ArrayList<>();
        try {
            for (Book book : bookRepository.findAll()) {
                if (!book.isArchived()) {
                    active.add(book);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
        return active;
    }

    @Override
    public List<Book> getAllArchivedBooks() {
        List<Book> archived = new ArrayList<>();
        try {
            for (Book book : bookRepository.findAll()) {
                if (book.isArchived()) {
                    archived.add(book);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
        return archived;
    }

    @Override
    public List<Book> getAvailableBooks() {
        List<Book> available = new ArrayList<>();
        try {
            for (Book book : bookRepository.findAll()) {
                if (!book.isArchived() && book.getAvailableCopies() > 0) {
                    available.add(book);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
        return available;
    }

    @Override
    public boolean createBook(String title, int authorId, int categoryId, int totalCopies) {
        if (!isValidTitle(title)) {
            return false;
        }
        if (authorId <= 0) {
            System.out.println("Validation Error: Please select a valid author.");
            return false;
        }
        if (categoryId <= 0) {
            System.out.println("Validation Error: Please select a valid category.");
            return false;
        }
        if (totalCopies < 1) {
            System.out.println("Validation Error: Total copies must be at least 1.");
            return false;
        }

        String trimmedTitle = title.trim();
        try {
            if (!bookRepository.findActiveAuthors().containsKey(authorId)) {
                System.out.println("Validation Error: Selected author does not exist or is archived.");
                return false;
            }

            Category category = categoryRepository.findById(categoryId);
            if (category == null || category.isArchived()) {
                System.out.println("Validation Error: Selected category does not exist or is archived.");
                return false;
            }

            for (Book existing : bookRepository.findAll()) {
                if (existing.getAuthorId() == authorId
                        && existing.getTitle() != null
                        && existing.getTitle().equalsIgnoreCase(trimmedTitle)) {
                    System.out.println("Validation Error: A book with this title and author already exists.");
                    return false;
                }
            }

            Book book = new Book();
            book.setTitle(trimmedTitle);
            book.setAuthorId(authorId);
            book.setCategoryId(categoryId);
            book.setTotalCopies(totalCopies);
            book.setAvailableCopies(totalCopies);
            book.setArchived(false);

            int newId = bookRepository.create(book);
            if (newId > 0) {
                logStockChange(newId, "ADDED", totalCopies, "Initial stock for \"" + trimmedTitle + "\"");
                return true;
            }
            return false;
        } catch (SQLException e) {
            handleSqlException(e);
            return false;
        }
    }

    @Override
    public boolean updateBook(int id, String title, int authorId, int categoryId, int totalCopies) {
        if (id <= 0) {
            System.out.println("Validation Error: Book ID must be greater than 0.");
            return false;
        }
        if (!isValidTitle(title)) {
            return false;
        }
        if (authorId <= 0) {
            System.out.println("Validation Error: Please select a valid author.");
            return false;
        }
        if (categoryId <= 0) {
            System.out.println("Validation Error: Please select a valid category.");
            return false;
        }
        if (totalCopies < 0) {
            System.out.println("Validation Error: Total copies cannot be negative.");
            return false;
        }

        String trimmedTitle = title.trim();
        try {
            Book existing = bookRepository.findById(id);
            if (existing == null || existing.isArchived()) {
                System.out.println("Validation Error: Active book not found.");
                return false;
            }

            if (authorId != existing.getAuthorId() && !bookRepository.findActiveAuthors().containsKey(authorId)) {
                System.out.println("Validation Error: Selected author does not exist or is archived.");
                return false;
            }

            if (categoryId != existing.getCategoryId()) {
                Category category = categoryRepository.findById(categoryId);
                if (category == null || category.isArchived()) {
                    System.out.println("Validation Error: Selected category does not exist or is archived.");
                    return false;
                }
            }

            for (Book other : bookRepository.findAll()) {
                if (other.getId() != id
                        && other.getAuthorId() == authorId
                        && other.getTitle() != null
                        && other.getTitle().equalsIgnoreCase(trimmedTitle)) {
                    System.out.println("Validation Error: A book with this title and author already exists.");
                    return false;
                }
            }

            int delta = totalCopies - existing.getTotalCopies();
            int newAvailable = existing.getAvailableCopies() + delta;
            if (newAvailable < 0) {
                int borrowedCount = existing.getTotalCopies() - existing.getAvailableCopies();
                System.out.println("Validation Error: Total copies cannot be less than currently borrowed copies (" + borrowedCount + ").");
                return false;
            }

            Book updated = new Book();
            updated.setId(id);
            updated.setTitle(trimmedTitle);
            updated.setAuthorId(authorId);
            updated.setCategoryId(categoryId);
            updated.setTotalCopies(totalCopies);
            updated.setAvailableCopies(newAvailable);
            updated.setArchived(existing.isArchived());

            boolean ok = bookRepository.update(updated);
            if (ok && delta != 0) {
                String action = delta > 0 ? "ADDED" : "LOST";
                logStockChange(id, action, delta, "Stock updated via book edit for \"" + trimmedTitle + "\"");
            }
            return ok;
        } catch (SQLException e) {
            handleSqlException(e);
            return false;
        }
    }

    @Override
    public boolean adjustStock(int id, int quantityChange, String remarks) {
        if (id <= 0) {
            System.out.println("Validation Error: Book ID must be greater than 0.");
            return false;
        }
        if (quantityChange == 0) {
            System.out.println("Validation Error: Quantity change cannot be 0.");
            return false;
        }

        try {
            Book existing = bookRepository.findById(id);
            if (existing == null || existing.isArchived()) {
                System.out.println("Validation Error: Active book not found.");
                return false;
            }

            int newTotal = existing.getTotalCopies() + quantityChange;
            int newAvailable = existing.getAvailableCopies() + quantityChange;
            if (newAvailable < 0) {
                int borrowedCount = existing.getTotalCopies() - existing.getAvailableCopies();
                if (borrowedCount > 0) {
                    System.out.println("Validation Error: Cannot remove more than currently available copies ("
                            + existing.getAvailableCopies() + "). Currently borrowed: " + borrowedCount + ".");
                } else {
                    System.out.println("Validation Error: Cannot remove more than currently available copies ("
                            + existing.getAvailableCopies() + ").");
                }
                return false;
            }
            if (newTotal < 0) {
                System.out.println("Validation Error: Total copies cannot be negative (current total: "
                        + existing.getTotalCopies() + ").");
                return false;
            }

            existing.setTotalCopies(newTotal);
            existing.setAvailableCopies(newAvailable);

            boolean ok = bookRepository.update(existing);
            if (ok) {
                String action = quantityChange > 0 ? "ADDED" : "LOST";
                String note = (remarks == null || remarks.trim().isEmpty())
                        ? "Manual stock adjustment for \"" + existing.getTitle() + "\""
                        : remarks.trim();
                logStockChange(id, action, quantityChange, note);
            }
            return ok;
        } catch (SQLException e) {
            handleSqlException(e);
            return false;
        }
    }

    @Override
    public boolean archiveBook(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Book ID must be greater than 0.");
            return false;
        }
        try {
            return bookRepository.archive(id, true);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean restoreBook(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Book ID must be greater than 0.");
            return false;
        }
        try {
            return bookRepository.archive(id, false);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteBook(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Book ID must be greater than 0.");
            return false;
        }
        try {
            return bookRepository.deleteById(id);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                System.out.println("Validation Error: Cannot delete book because it has borrow records or inventory logs. Archive it instead.");
            } else {
                System.out.println("Database Error: " + e.getMessage());
            }
            return false;
        }
    }

    @Override
    public List<Book> searchBooks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        String query = keyword.trim().toLowerCase();
        List<Book> results = new ArrayList<>();
        try {
            for (Book book : bookRepository.findAll()) {
                if (book.isArchived()) {
                    continue;
                }
                boolean matchesTitle = book.getTitle() != null && book.getTitle().toLowerCase().contains(query);
                boolean matchesAuthor = book.getAuthorName() != null && book.getAuthorName().toLowerCase().contains(query);
                boolean matchesCategory = book.getCategoryName() != null && book.getCategoryName().toLowerCase().contains(query);
                if (matchesTitle || matchesAuthor || matchesCategory) {
                    results.add(book);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
        return results;
    }

    @Override
    public Book findById(int id) {
        if (id <= 0) {
            return null;
        }
        try {
            return bookRepository.findById(id);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return null;
        }
    }

    @Override
    public Map<Integer, String> getActiveAuthors() {
        try {
            return bookRepository.findActiveAuthors();
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return new LinkedHashMap<>();
        }
    }

    private boolean isValidTitle(String title) {
        String trimmedTitle = title == null ? "" : title.trim();
        if (trimmedTitle.isEmpty()) {
            System.out.println("Validation Error: Book title cannot be blank.");
            return false;
        }
        if (trimmedTitle.length() > MAX_TITLE_LENGTH) {
            System.out.println("Validation Error: Book title cannot exceed " + MAX_TITLE_LENGTH + " characters.");
            return false;
        }
        return true;
    }

    private void logStockChange(int bookId, String action, int quantityChange, String remarks) {
        try {
            InventoryLog log = new InventoryLog();
            log.setBookId(bookId);
            log.setAction(action);
            log.setQuantityChange(quantityChange);
            log.setRemarks(truncate(remarks, MAX_REMARKS_LENGTH));
            inventoryLogRepository.create(log);
        } catch (SQLException e) {
            System.out.println("Warning: Book saved, but failed to write inventory log: " + e.getMessage());
        }
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength - 3) + "...";
    }

    private void handleSqlException(SQLException e) {
        if (e.getErrorCode() == 1062) {
            System.out.println("Validation Error: A book with this title and author already exists.");
        } else if (e.getErrorCode() == 1452) {
            System.out.println("Validation Error: Referenced author or category does not exist.");
        } else if (e.getErrorCode() == 4025) {
            System.out.println("Validation Error: Database constraint check failed: " + e.getMessage());
        } else {
            System.out.println("Database Error: " + e.getMessage());
        }
    }
}