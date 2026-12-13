package com.careflow.model;

import java.util.Set;

public class Pharmacist extends User {
    private static final long serialVersionUID = 1L;

    private String licenseNumber;



    public Pharmacist(String id, String fullName, String phone, String username, String passwordHash, String licenseNumber) {
        super(id, fullName, phone, username, passwordHash, UserRole.PHARMACIST);
        setLicenseNumber(licenseNumber);
    }
    protected Pharmacist() {
        // Default constructor for serialization
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }
    public void setLicenseNumber(String licenseNumber) {
        if (licenseNumber == null || licenseNumber.isBlank() || !(licenseNumber.matches("\\d+"))) {
            throw new IllegalArgumentException("License number must be non-empty and contain digits only");
        }
        this.licenseNumber = licenseNumber;
    }

    @Override
    public Set<Permission> getAllowedPermissions() {
        Set<Permission> permissions = new java.util.HashSet<>();
        permissions.add(Permission.DISPENSE_MEDICATION);
        permissions.add(Permission.MANAGE_INVENTORY);
        return permissions;
    }
}
