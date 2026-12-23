package com.joysistvi.libraryinventory.service;

import com.joysistvi.libraryinventory.model.Book;

import java.util.List;
import java.util.Map;

public interface BookService {
    List<Book> getAllActiveBooks();
    List<Book> getAllArchivedBooks();
    List<Book> getAvailableBooks();
    boolean createBook(String title, int authorId, int categoryId, int totalCopies);
    boolean updateBook(int id, String title, int authorId, int categoryId, int totalCopies);
    boolean adjustStock(int id, int quantityChange, String remarks);
    boolean archiveBook(int id);
    boolean restoreBook(int id);
    boolean deleteBook(int id);
    List<Book> searchBooks(String keyword);
    Book findById(int id);
    Map<Integer, String> getActiveAuthors();
}