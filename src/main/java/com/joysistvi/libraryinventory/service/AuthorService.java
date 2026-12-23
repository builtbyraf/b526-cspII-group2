package com.joysistvi.libraryinventory.service;

import com.joysistvi.libraryinventory.model.Author;

import java.util.List;

public interface AuthorService {
    List<Author> getAllActiveAuthors();
    List<Author> getAllArchivedAuthors();
    boolean createAuthor(String fullName, String bio);
    boolean updateAuthor(int id, String fullName, String bio);
    boolean deleteAuthor(int id);
    boolean archiveAuthor(int id);
    boolean restoreAuthor(int id);
    List<Author> searchAuthors(String keyword);
    Author findById(int id);
}