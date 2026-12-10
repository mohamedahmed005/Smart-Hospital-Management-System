package com.careflow.model;

import java.time.*;
import java.util.*;

public class Doctor extends User {
    private static final long serialVersionUID = 1L;

    private String specialty;
    private String departmentId;
    private double consultationFee;
    private int slotDurationMinutes;
    private List<WorkingHours> workingSchedule;

    public Doctor(String id, String fullName, String phone, String username, String passwordHash,
                  String specialty, String departmentId, double consultationFee, int slotDurationMinutes) {
        super(id, fullName, phone, username, passwordHash, UserRole.DOCTOR);
        this.specialty = specialty;
        this.departmentId = departmentId;
        this.consultationFee = consultationFee;
        this.slotDurationMinutes = slotDurationMinutes;
        this.workingSchedule = new ArrayList<>();
    }

    public boolean isAvailableAt(LocalDateTime dateTime) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void addWorkingHours(WorkingHours hours) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void updateWorkingSchedule(List<WorkingHours> schedule, int slotDurationMinutes, double fee) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public Set<Permission> getAllowedPermissions() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public String getDepartmentId() {
        return departmentId;
    }
}
