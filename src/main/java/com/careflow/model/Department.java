package com.careflow.model;

import java.io.*;
import java.util.*;

public class Department implements Serializable {
    private static final long serialVersionUID = 1L;

    private String departmentId;
    private String name;
    private boolean active;

    public Department(String departmentId, String name) {
        this.departmentId = departmentId;
        this.name = name;
        this.active = true;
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
