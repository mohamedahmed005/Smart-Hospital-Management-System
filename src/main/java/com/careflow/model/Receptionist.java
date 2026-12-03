package com.careflow.model;

import java.util.Set;

public class Receptionist extends User {
    private static final long serialVersionUID = 1L;

    private String assignedDesk;

    public Receptionist(String id, String fullName, String phone, String username, String passwordHash, String assignedDesk) {
        super(id, fullName, phone, username, passwordHash, UserRole.RECEPTIONIST);
        this.assignedDesk = assignedDesk;
    }

    public String getAssignedDesk() {
        return assignedDesk;
    }

    @Override
    public Set<Permission> getAllowedPermissions() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
