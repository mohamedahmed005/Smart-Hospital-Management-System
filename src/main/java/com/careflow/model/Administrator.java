package com.careflow.model;

import java.util.EnumSet;
import java.util.Set;

public class Administrator extends User {
    private static final long serialVersionUID = 1L;

    private int adminLevel;

    public Administrator(String id, String fullName, String phone, String username, String passwordHash, int adminLevel) {
        super(id, fullName, phone, username, passwordHash, UserRole.ADMINISTRATOR);
        setAdminLevel(adminLevel);
    }

    protected Administrator() {
    }

    public void setAdminLevel(int adminLevel) {
        if (adminLevel < 1 || adminLevel > 5) {
            throw new IllegalArgumentException("Admin level must be between 1 and 5.");
        }
        this.adminLevel = adminLevel;
    }

    public int getAdminLevel() {
        return adminLevel;
    }

    @Override
    public Set<Permission> getAllowedPermissions() {
        Set<Permission> custom = getCustomPermissions();
        if (custom != null && !custom.isEmpty()) {
            return EnumSet.copyOf(custom);
        }
        return EnumSet.allOf(Permission.class);
    }
}