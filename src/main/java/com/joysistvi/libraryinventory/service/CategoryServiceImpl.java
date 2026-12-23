package com.joysistvi.libraryinventory.service;

import com.joysistvi.libraryinventory.model.Category;
import com.joysistvi.libraryinventory.repository.CategoryRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryServiceImpl implements CategoryService {
    private static final int MAX_NAME_LENGTH = 50;

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public List<Category> getAllActiveCategories() {
        List<Category> active = new ArrayList<>();
        try {
            for (Category category : categoryRepository.findAll()) {
                if (!category.isArchived()) {
                    active.add(category);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
        return active;
    }

    @Override
    public List<Category> getAllArchivedCategories() {
        List<Category> archived = new ArrayList<>();
        try {
            for (Category category : categoryRepository.findAll()) {
                if (category.isArchived()) {
                    archived.add(category);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
        return archived;
    }

    @Override
    public boolean createCategory(String name) {
        if (!isValidName(name)) {
            return false;
        }
        String trimmedName = name.trim();
        try {
            for (Category existing : categoryRepository.findAll()) {
                if (existing.getName() != null && existing.getName().equalsIgnoreCase(trimmedName)) {
                    if (existing.isArchived()) {
                        System.out.println("Validation Error: Category already exists in archived categories. Restore it instead.");
                    } else {
                        System.out.println("Validation Error: Category name already exists.");
                    }
                    return false;
                }
            }

            Category category = new Category();
            category.setName(trimmedName);
            category.setArchived(false);
            return categoryRepository.create(category) > 0;
        } catch (SQLException e) {
            handleSqlException(e);
            return false;
        }
    }

    @Override
    public boolean updateCategory(int id, String name) {
        if (id <= 0) {
            System.out.println("Validation Error: Category ID must be greater than 0.");
            return false;
        }
        if (!isValidName(name)) {
            return false;
        }
        String trimmedName = name.trim();
        try {
            Category existing = categoryRepository.findById(id);
            if (existing == null || existing.isArchived()) {
                System.out.println("Validation Error: Active category not found.");
                return false;
            }

            for (Category other : categoryRepository.findAll()) {
                if (other.getId() != id && other.getName() != null && other.getName().equalsIgnoreCase(trimmedName)) {
                    if (other.isArchived()) {
                        System.out.println("Validation Error: Category name already exists in archived categories.");
                    } else {
                        System.out.println("Validation Error: Category name already exists.");
                    }
                    return false;
                }
            }

            existing.setId(id);
            existing.setName(trimmedName);
            return categoryRepository.update(existing);
        } catch (SQLException e) {
            handleSqlException(e);
            return false;
        }
    }

    @Override
    public boolean deleteCategory(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Category ID must be greater than 0.");
            return false;
        }
        try {
            return categoryRepository.deleteById(id);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                System.out.println("Validation Error: Cannot delete category because it is referenced by books. Archive it instead.");
            } else {
                System.out.println("Database Error: " + e.getMessage());
            }
            return false;
        }
    }

    @Override
    public boolean archiveCategory(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Category ID must be greater than 0.");
            return false;
        }
        try {
            return categoryRepository.archive(id, true);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean restoreCategory(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Category ID must be greater than 0.");
            return false;
        }
        try {
            return categoryRepository.archive(id, false);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Category> searchCategories(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        String query = keyword.trim().toLowerCase();
        List<Category> results = new ArrayList<>();
        try {
            for (Category category : categoryRepository.findAll()) {
                if (!category.isArchived()
                        && category.getName() != null
                        && category.getName().toLowerCase().contains(query)) {
                    results.add(category);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
        return results;
    }

    @Override
    public Category findById(int id) {
        if (id <= 0) {
            return null;
        }
        try {
            return categoryRepository.findById(id);
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return null;
        }
    }

    private boolean isValidName(String name) {
        String trimmedName = name == null ? "" : name.trim();
        if (trimmedName.isEmpty()) {
            System.out.println("Validation Error: Category name cannot be blank.");
            return false;
        }
        if (trimmedName.length() > MAX_NAME_LENGTH) {
            System.out.println("Validation Error: Category name cannot exceed " + MAX_NAME_LENGTH + " characters.");
            return false;
        }
        return true;
    }

    private void handleSqlException(SQLException e) {
        if (e.getErrorCode() == 1062) {
            System.out.println("Validation Error: Category name already exists.");
        } else {
            System.out.println("Database Error: " + e.getMessage());
        }
    }
}