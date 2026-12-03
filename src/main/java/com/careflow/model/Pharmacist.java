package com.careflow.model;

import java.util.Set;

public class Pharmacist extends User {
    private static final long serialVersionUID = 1L;

    private String licenseNumber;

    public Pharmacist(String id, String fullName, String phone, String username, String passwordHash, String licenseNumber) {
        super(id, fullName, phone, username, passwordHash, UserRole.PHARMACIST);
        this.licenseNumber = licenseNumber;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    @Override
    public Set<Permission> getAllowedPermissions() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
