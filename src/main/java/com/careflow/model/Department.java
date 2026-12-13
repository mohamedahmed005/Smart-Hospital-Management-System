package com.careflow.model;

import java.io.*;
import java.util.*;

public class Department implements Serializable {
    private static final long serialVersionUID = 1L;

    private String departmentId;
    private String name;
    private boolean active;

    

    public Department(String departmentId, String name) {
        setDepartmentId(departmentId);
        setName(name);
        this.active = true; 
    }
    protected Department() {
        // Default constructor for serialization
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public String getName() {
        return name;
    }

    public void addDoctor(Doctor doctor) {
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor cannot be null.");
        }
        if (!this.active) {
            throw new IllegalStateException("Cannot assign a doctor to an inactive department.");
        }
        doctor.setDepartmentId(this.departmentId);
    }

    // public void removeDoctor(String doctorId) {
    //     for (Doctor existingDoctor : getActiveDoctors()) {
    //         if (existingDoctor.getId().equals(doctorId)) {
    //             existingDoctor.deactivate();
    //             return;
    //         }
    //     }
    //     throw new IllegalArgumentException("Doctor with ID " + doctorId + " not found in the department.");
    // }

    // public List<Doctor> getActiveDoctors() {
    //    for (Doctor doctor : DoctorRepository.getAllDoctors()) {
    //         if (doctor.getDepartmentId().equals(this.departmentId) && doctor.isActive()) {
    //             return Collections.singletonList(doctor);
    //         }
    //     }
    //     return Collections.emptyList();
    // }
    // gemini tell me this methods without any using now 
    // and there is to methods in other classes will handle them
    public void setDepartmentId(String departmentId) {
        if (departmentId == null || departmentId.isBlank()) {
            throw new IllegalArgumentException("Department ID cannot be null or empty.");
        }
        String trimmedId = departmentId.trim();
        if (trimmedId.length() == 1 && Character.isDigit(trimmedId.charAt(0))) {
            throw new IllegalArgumentException("Department ID cannot be a single digit.");
        }
        this.departmentId = trimmedId;
    }

    public void setName(String name) {
        if (name == null || name.isBlank() || !name.trim().matches("[a-zA-Z\\s]+")) {
            throw new IllegalArgumentException("Department name must contain alphabetic characters only.");
        }
        this.name = name.trim();
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
