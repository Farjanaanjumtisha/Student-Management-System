package com.studentmanagement.model;

/**
 * Represents an authenticated user account in the system (Admin or Student).
 */
public class UserAccount {

    public enum Role {
        ADMIN,
        STUDENT
    }

    private String username;
    private String password;
    private Role role;
    private String linkedStudentId;

    public UserAccount(String username, String password, Role role, String linkedStudentId) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        if (role == null) {
            throw new IllegalArgumentException("User role is required.");
        }
        this.username = username.trim();
        this.password = password;
        this.role = role;
        this.linkedStudentId = linkedStudentId == null ? "" : linkedStudentId.trim();
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public String getLinkedStudentId() {
        return linkedStudentId;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
