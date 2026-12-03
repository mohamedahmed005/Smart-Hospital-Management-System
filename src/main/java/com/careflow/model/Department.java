package com.careflow.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Department implements Serializable {
    private static final long serialVersionUID = 1L;

    private String departmentId;
    private String name;
    private boolean active;
    private List<Doctor> doctors;

    public Department(String departmentId, String name) {
        this.departmentId = departmentId;
        this.name = name;
        this.active = true;
        this.doctors = new ArrayList<>();
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public String getName() {
        return name;
    }

    public void addDoctor(Doctor doctor) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void removeDoctor(String doctorId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Doctor> getActiveDoctors() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
