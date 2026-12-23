package com.joysistvi.libraryinventory.service;

import com.joysistvi.libraryinventory.model.Category;
import com.joysistvi.libraryinventory.repository.CategoryRepository;

import java.sql.SQLException;
import java.util.List;

public class CategoryService {
    private final CategoryRepository categoryRepository = new CategoryRepository();

    public int createCategory(Category category) {
        if (category == null || category.getName() == null || category.getName().isBlank()) {
            throw new IllegalArgumentException("Category name is required.");
        }
        category.setName(category.getName().trim());
        try {
            return categoryRepository.create(category);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create category: " + e.getMessage(), e);
        }
    }

    public Category getCategoryById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Category ID must be positive.");
        }
        try {
            return categoryRepository.findById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch category: " + e.getMessage(), e);
        }
    }

    public List<Category> getAllCategories() {
        try {
            return categoryRepository.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch categories: " + e.getMessage(), e);
        }
    }

    public boolean updateCategory(Category category) {
        if (category == null || category.getId() <= 0) {
            throw new IllegalArgumentException("Valid category ID is required.");
        }
        if (category.getName() == null || category.getName().isBlank()) {
            throw new IllegalArgumentException("Category name is required.");
        }
        category.setName(category.getName().trim());
        try {
            return categoryRepository.update(category);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update category: " + e.getMessage(), e);
        }
    }

    public boolean archiveCategory(int id, boolean archived) {
        if (id <= 0) {
            throw new IllegalArgumentException("Category ID must be positive.");
        }
        try {
            return categoryRepository.archive(id, archived);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to archive category: " + e.getMessage(), e);
        }
    }

    public boolean deleteCategory(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Category ID must be positive.");
        }
        try {
            return categoryRepository.deleteById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete category (it may be referenced by books): " + e.getMessage(), e);
        }
    }
}
