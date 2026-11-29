package com.studentmanagement.service;

import com.studentmanagement.database.DatabaseManager;
import com.studentmanagement.model.UserAccount;
import com.studentmanagement.util.ValidationUtil;

/**
 * Handles user authentication and role lookup for Admin and Student sessions.
 */
public class AuthService {

    private final DatabaseManager dbManager;

    public AuthService(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    /**
     * Authenticates a user by username (or Student ID) and password.
     *
     * @return authenticated {@link UserAccount}
     * @throws IllegalArgumentException if inputs are missing or credentials do not match
     */
    public UserAccount authenticate(String username, String password) {
        if (!ValidationUtil.isNotBlank(username)) {
            throw new IllegalArgumentException("Please enter your Username or Student ID.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Please enter your Password.");
        }

        UserAccount account = dbManager.findUserByUsername(username.trim());
        if (account == null || !account.getPassword().equals(password)) {
            throw new IllegalArgumentException("Invalid username or password.");
        }
        return account;
    }
}
