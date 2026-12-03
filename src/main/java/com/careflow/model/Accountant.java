package com.careflow.model;

import java.util.Set;

public class Accountant extends User {
    private static final long serialVersionUID = 1L;

    private String employeeCode;

    public Accountant(String id, String fullName, String phone, String username, String passwordHash, String employeeCode) {
        super(id, fullName, phone, username, passwordHash, UserRole.ACCOUNTANT);
        this.employeeCode = employeeCode;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    @Override
    public Set<Permission> getAllowedPermissions() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
