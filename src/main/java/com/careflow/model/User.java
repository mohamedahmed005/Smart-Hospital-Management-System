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
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = true;
        this.customPermissions = new HashSet<>();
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

    public boolean authenticate(String password) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean hasPermission(Permission permission) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void updatePermissions(Set<Permission> permissions) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public abstract Set<Permission> getAllowedPermissions();
}
