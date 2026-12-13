package com.careflow.model;

import java.util.Set;

public class Receptionist extends User {
    private static final long serialVersionUID = 1L;

    private String assignedDesk;



    public Receptionist(String id, String fullName, String phone, String username, String passwordHash, String assignedDesk) {
        super(id, fullName, phone, username, passwordHash, UserRole.RECEPTIONIST);
        setAssignedDesk(assignedDesk);
    }
    protected Receptionist() {
        // Default constructor for serialization
    }

    public String getAssignedDesk() {
        return assignedDesk;
    }
        public void setAssignedDesk(String assignedDesk) {
        if (assignedDesk == null || assignedDesk.isBlank()) {
            throw new IllegalArgumentException("Assigned desk cannot be null or empty.");
        }
        String trimmedDesk = assignedDesk.trim();
        if (trimmedDesk.length() == 1 && Character.isDigit(trimmedDesk.charAt(0))) {
            throw new IllegalArgumentException("Assigned desk cannot be a single digit.");
        }
        this.assignedDesk = trimmedDesk;
    }

    @Override
    public Set<Permission> getAllowedPermissions() {
        Set<Permission> permissions = new java.util.HashSet<>();
        permissions.add(Permission.MANAGE_APPOINTMENTS);
        permissions.add(Permission.MANAGE_QUEUE);
        permissions.add(Permission.MANAGE_PATIENTS);
        return permissions;
    }
}
