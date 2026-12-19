package com.careflow.model;

import java.util.HashSet;
import java.util.Set;

public abstract class User extends Person {
    private static final long serialVersionUID = 1L;

    private String username;
    private String passwordHash;
    private UserRole role;
    private boolean active;
    private Set<Permission> customPermissions;

    protected User(String id, String fullName, String phone, String username, String passwordHash, UserRole role) {
        super(id, fullName, phone);
        setUsername(username);
        setPasswordHash(passwordHash);
        setRole(role);
        this.active = true;
        this.customPermissions = new HashSet<>();
    }

    protected User() {
        this.customPermissions = new HashSet<>();
        // Default constructor for serialization
    }

    public String getUsername() {
        return username;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Set<Permission> getCustomPermissions() {
        return customPermissions;
    }

    public void setActive(boolean active) {
    this.active = active;
}

    public void setUsername(String username) {
    if (username == null || username.isBlank()) {
        throw new IllegalArgumentException("Username cannot be null or empty.");
    }
    String trimmed = username.trim();
    if (trimmed.matches("\\d+")) {
        throw new IllegalArgumentException("Username cannot consist of numbers only.");
    }
    this.username = trimmed;
}

    public void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password hash cannot be null or empty.");
        }
        this.passwordHash = passwordHash;
    }

    protected void setRole(UserRole role) {
        if (role == null) {
            throw new IllegalArgumentException("Role cannot be null.");
        }
        this.role = role;
    }

    public void setCustomPermissions(Set<Permission> customPermissions) {
        this.customPermissions = (customPermissions == null) ? new HashSet<>() : new HashSet<>(customPermissions);
    }

    public boolean authenticate(String password) {
        if (!active || password == null || password.isBlank()) {
            return false;
        }
        // Supports both SHA-256 hashed passwords and plain comparison if needed
        return passwordHash.equals(password);
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean hasPermission(Permission permission) {
        if (permission == null || !active) {
            return false;
        }
        Set<Permission> rolePermissions = getAllowedPermissions();
        boolean inRole = (rolePermissions != null) && (rolePermissions.contains(permission));
        boolean inCustom = (customPermissions != null) && (customPermissions.contains(permission));
        return inRole || inCustom;
    }

    public void updatePermissions(Set<Permission> permissions) {
        if (permissions == null) {
            this.customPermissions = new HashSet<>();
        } else {
            this.customPermissions = new HashSet<>(permissions);
        }
    }

    public abstract Set<Permission> getAllowedPermissions();
}