package com.careflow.model;

import java.io.Serializable;

public abstract class Person implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String fullName;
    private String phone;

    protected Person(String id, String fullName, String phone) {
        setId(id);
        setFullName(fullName);
        setPhone(phone);
    }

    protected Person() {
        // Default constructor for serialization
    }

    protected void setId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID cannot be null or empty.");
        }
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().length() < 2 || !fullName.trim().matches("[a-zA-Z\\s]+")) {
            throw new IllegalArgumentException("Full name must be at least 2 alphabetic characters.");
        }
        this.fullName = fullName.trim();
    }

    public String getFullName() {
        return fullName;
    }

    public void setPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Phone cannot be null or empty");
        }
        String cleanedPhone = phone.trim().replaceAll("[\\s-]", "");
        if (!cleanedPhone.matches("^01[0125]\\d{8}$")) {
            throw new IllegalArgumentException("Invalid Egyptian mobile number.");
        }
        this.phone = cleanedPhone;
    }

    public String getPhone() {
        return phone;
    }

    public void validateContactInfo() {
        setFullName(this.fullName);
        setPhone(this.phone);
    }
}