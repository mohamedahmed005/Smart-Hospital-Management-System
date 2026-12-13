package com.careflow.model;

import java.util.Set;

public class Accountant extends User {
    private static final long serialVersionUID = 1L;

    private String employeeCode;

    

    public Accountant(String id, String fullName, String phone, String username, String passwordHash, String employeeCode) {
        super(id, fullName, phone, username, passwordHash, UserRole.ACCOUNTANT);
        setEmployeeCode(employeeCode);
    }
    protected Accountant() {
        // Default constructor for serialization
    }

    public String getEmployeeCode() {
        return employeeCode;
    }
    public void setEmployeeCode(String employeeCode) {
        if (employeeCode == null || employeeCode.isBlank()) {
            throw new IllegalArgumentException("Employee code cannot be null or empty.");
        }
        this.employeeCode = employeeCode;
    }

    @Override
    public Set<Permission> getAllowedPermissions() {
        Set<Permission> permissions = new java.util.HashSet<>();
        permissions.add(Permission.MANAGE_BILLING);
        permissions.add(Permission.VIEW_REPORTS);
        return permissions;
    }
}
