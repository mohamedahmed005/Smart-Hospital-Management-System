package com.careflow.model;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

public class Patient extends Person {
    private static final long serialVersionUID = 1L;

    private String address;
    private LocalDate dateOfBirth;
    private String emergencyContact;
    private List<String> allergies;
    private boolean active;
    private MedicalRecord medicalRecord;

    public Patient(String id, String fullName, String phone, String address, LocalDate dateOfBirth, String emergencyContact) {
        super(id, fullName, phone);
        setAddress(address);
        setDateOfBirth(dateOfBirth);
        setEmergencyContact(emergencyContact);
        this.allergies = new ArrayList<>();
        this.active = true;
        this.medicalRecord = new MedicalRecord("MR-" + id, id);
    }

    protected Patient() {
        // Default constructor for serialization
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        if (address == null || address.isBlank()||address.matches("\\d+")) {
            throw new IllegalArgumentException("Address cannot be null or empty.");
        }
        this.address = address;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        if (dateOfBirth == null || dateOfBirth.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date of birth cannot be null or in the future.");
        }
        this.dateOfBirth = dateOfBirth;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(String emergencyContact) {
        if (emergencyContact == null || emergencyContact.isBlank()) {
            throw new IllegalArgumentException("Emergency contact cannot be null or empty.");
        }
        this.emergencyContact = emergencyContact;
    }

    public List<String> getAllergies() {
        return allergies;
    }

    public void setAllergies(List<String> allergies) {
        if (allergies == null) {
            throw new IllegalArgumentException("Allergies list cannot be null.");
        }
        this.allergies = allergies;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public MedicalRecord getMedicalRecord() {
        return medicalRecord;
    }

    public void setMedicalRecord(MedicalRecord medicalRecord) {
        this.medicalRecord = medicalRecord;
    }

    

    public int getAge() {
        if (dateOfBirth == null) {
            throw new IllegalStateException("Date of birth is not set.");
        }
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    public void addAllergy(String allergy) {
        if (allergy == null || allergy.isBlank() || allergy.trim().matches("\\d+")) {
            throw new IllegalArgumentException("Allergy must be a valid non-empty text.");
        }
        if (this.allergies == null) {
            this.allergies = new ArrayList<>();
        }
        String trimmedAllergy = allergy.trim();
        for (String existing : this.allergies) {
            if (existing.equalsIgnoreCase(trimmedAllergy)) {
                return; 
            }
        }
        this.allergies.add(trimmedAllergy);
    }

    public boolean matchesSearch(String query) {
        if (query == null || query.isBlank()) {
            return false;
        }
        String normalizedQuery = query.trim().toLowerCase();
        String cleanedPhoneQuery = normalizedQuery.replaceAll("[\\s-]", "");

        boolean idMatch = getId() != null && getId().toLowerCase().contains(normalizedQuery);
        boolean nameMatch = getFullName() != null && getFullName().toLowerCase().contains(normalizedQuery);
        boolean phoneMatch = getPhone() != null && !cleanedPhoneQuery.isEmpty() && getPhone().contains(cleanedPhoneQuery);

        return idMatch || nameMatch || phoneMatch;
    }
}
