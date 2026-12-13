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
        setSpecialty(specialty);
        setDepartmentId(departmentId);
        setConsultationFee(consultationFee);
        setSlotDurationMinutes(slotDurationMinutes);
        setWorkingSchedule(new ArrayList<>()); // Initialize with an empty schedule
    }

    protected Doctor() {
        // Default constructor for serialization
    }

    public boolean isAvailableAt(LocalDateTime dateTime) {
    if (dateTime == null || workingSchedule == null) {
        return false;
    }
    for (WorkingHours hours : workingSchedule) {
        if (hours.getDayOfWeek() == dateTime.getDayOfWeek()
                && hours.contains(dateTime.toLocalTime(), slotDurationMinutes)) {
            return true;
        }
    }
    return false;
    }

    public void addWorkingHours(WorkingHours hours) {
        if (hours == null) {
            throw new IllegalArgumentException("Working hours cannot be null.");
        }
        for (WorkingHours existingHours : workingSchedule) {
            if (existingHours.overlaps(hours)) {
                throw new IllegalArgumentException("New working hours overlap with existing schedule.");
            }
        }
        workingSchedule.add(hours);
    }

   public void updateWorkingSchedule(List<WorkingHours> schedule, int slotDurationMinutes, double fee) {
        if (schedule == null) {
            throw new IllegalArgumentException("Schedule cannot be null.");
        }
        List<WorkingHours> validatedSchedule = new ArrayList<>();
        for (WorkingHours hours : schedule) {
            if (hours == null) {
                throw new IllegalArgumentException("Working hours in the schedule cannot be null.");
            }
            for (WorkingHours existing : validatedSchedule) {
                if (existing.overlaps(hours)) {
                    throw new IllegalArgumentException("Schedule contains overlapping working hours.");
                }
            }
            validatedSchedule.add(hours);
        }
        setSlotDurationMinutes(slotDurationMinutes);
        setConsultationFee(fee);
        this.workingSchedule = validatedSchedule;
    }

    @Override
    public Set<Permission> getAllowedPermissions() {
        Set<Permission> permissions = new HashSet<>();
        permissions.add(Permission.MANAGE_APPOINTMENTS);
        permissions.add(Permission.MANAGE_PATIENTS);
        permissions.add(Permission.VIEW_REPORTS);
        return permissions;
    }

    public String getDepartmentId() {
        return departmentId;
    }
    public void setSpecialty(String specialty) {
    if (specialty == null || specialty.isBlank() || !specialty.trim().matches("[a-zA-Z\\s]+")) {
        throw new IllegalArgumentException("Specialty must contain alphabetic characters only.");
    }
    this.specialty = specialty.trim();
    }

    public void setDepartmentId(String departmentId) {
        if (departmentId == null || departmentId.isBlank()) {
            throw new IllegalArgumentException("Department ID cannot be null or empty.");
        }
        String trimmedDepartmentId = departmentId.trim();
        if (trimmedDepartmentId.length() == 1 && Character.isDigit(trimmedDepartmentId.charAt(0))) {
            throw new IllegalArgumentException("Department ID cannot be a single digit.");
        }
        this.departmentId = trimmedDepartmentId;
    }

    public void setConsultationFee(double consultationFee) {
        if (consultationFee < 0) {
            throw new IllegalArgumentException("Consultation fee cannot be negative.");
        }
        this.consultationFee = consultationFee;
    }

    public void setSlotDurationMinutes(int slotDurationMinutes) {
        if (slotDurationMinutes <= 0) {
            throw new IllegalArgumentException("Slot duration must be a positive integer.");
        }
        this.slotDurationMinutes = slotDurationMinutes;
    }

    public void setWorkingSchedule(List<WorkingHours> workingSchedule) {
        this.workingSchedule = new ArrayList<>(workingSchedule);
    }
    public String getSpecialty() {
        return specialty;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public int getSlotDurationMinutes() {
        return slotDurationMinutes;
    }

    public List<WorkingHours> getWorkingSchedule() {
        return workingSchedule;
    }
}
