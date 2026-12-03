package com.careflow.model;

import java.util.Set;

public class Administrator extends User {
    private static final long serialVersionUID = 1L;

    private int adminLevel;

    public Administrator(String id, String fullName, String phone, String username, String passwordHash, int adminLevel) {
        super(id, fullName, phone, username, passwordHash, UserRole.ADMINISTRATOR);
        this.adminLevel = adminLevel;
    }

    public int getAdminLevel() {
        return adminLevel;
    }

    @Override
    public Set<Permission> getAllowedPermissions() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
