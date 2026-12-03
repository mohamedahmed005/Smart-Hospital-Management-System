package com.careflow.model;

import java.time.LocalDate;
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
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.emergencyContact = emergencyContact;
        this.allergies = new ArrayList<>();
        this.active = true;
        this.medicalRecord = new MedicalRecord("MR-" + id, id);
    }

    public int getAge() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void addAllergy(String allergy) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public boolean matchesSearch(String query) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
