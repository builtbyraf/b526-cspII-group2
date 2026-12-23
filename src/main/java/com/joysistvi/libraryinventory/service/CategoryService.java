package com.joysistvi.libraryinventory.service;

import com.joysistvi.libraryinventory.model.Category;

import java.util.List;

public interface CategoryService {
    List<Category> getAllActiveCategories();
    List<Category> getAllArchivedCategories();
    boolean createCategory(String name);
    boolean updateCategory(int id, String name);
    boolean deleteCategory(int id);
    boolean archiveCategory(int id);
    boolean restoreCategory(int id);
    List<Category> searchCategories(String keyword);
    Category findById(int id);
}