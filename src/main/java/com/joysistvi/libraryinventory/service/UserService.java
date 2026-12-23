package com.joysistvi.libraryinventory.service;

import com.joysistvi.libraryinventory.model.User;

import java.util.List;

public interface UserService {
    List<User> getAllActiveUsers();
    List<User> getAllArchivedUsers();
    boolean createUser(String fullName, String email, String password, String role);
    boolean updateUser(int id, String fullName, String email, String password, String role);
    boolean deleteUser(int id);
    boolean archiveUser(int id);
    boolean restoreUser(int id);
    List<User> searchUsers(String keyword);
    User findById(int id);
    User findByEmail(String email);
    User loginUser(String email, String password);
}