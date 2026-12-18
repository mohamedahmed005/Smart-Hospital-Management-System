package com.careflow.service;

import com.careflow.model.Department;
import com.careflow.model.Doctor;
import com.careflow.model.User;
import com.careflow.model.WorkingHours;
import com.careflow.repository.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DoctorDepartmentService {
    private final Repository<Department, String> departmentRepo;
    private final Repository<User, String> userRepo;

    public DoctorDepartmentService(Repository<Department, String> departmentRepo, Repository<User, String> userRepo) {
        this.departmentRepo = departmentRepo;
        this.userRepo = userRepo;
    }

    public Department addDepartment(Department dept) {
    if (dept == null) {
        throw new IllegalArgumentException("Department cannot be null.");
    }
    if (dept.getDepartmentId() == null || dept.getDepartmentId().isBlank()) {
        throw new IllegalArgumentException("Department ID cannot be null or empty.");
    }
    if (dept.getName() == null || dept.getName().isBlank()) {
        throw new IllegalArgumentException("Department name cannot be null or empty.");
    }
    if (departmentRepo.findById(dept.getDepartmentId()).isPresent()) {
        throw new IllegalArgumentException("Department ID already exists.");
    }
    String trimmedName = dept.getName().trim();
    for (Department existing : departmentRepo.findAll()) {
        if (existing.getName() != null && existing.getName().equalsIgnoreCase(trimmedName)) {
            throw new IllegalArgumentException("Department name already exists.");
        }
    }
    departmentRepo.save(dept);
    return dept;
    }


    public void updateDepartment(Department dept) {
    if (dept == null) {
        throw new IllegalArgumentException("Department cannot be null.");
    }
    if (dept.getDepartmentId() == null || dept.getDepartmentId().isBlank()) {
        throw new IllegalArgumentException("Department ID cannot be null or empty.");
    }
    if (departmentRepo.findById(dept.getDepartmentId()).isEmpty()) {
        throw new IllegalArgumentException("Department not found.");
    }
    if (dept.getName() == null || dept.getName().isBlank()) {
        throw new IllegalArgumentException("Department name cannot be null or empty.");
    }
    String trimmedName = dept.getName().trim();
    for (Department existing : departmentRepo.findAll()) {
        if (!existing.getDepartmentId().equals(dept.getDepartmentId())&& existing.getName() != null&& existing.getName().equalsIgnoreCase(trimmedName)) {
            throw new IllegalArgumentException("Department name already exists.");
        }
    }
    departmentRepo.save(dept);
}

    public List<Department> getAllDepartments() {
        return departmentRepo.findAll();
    }

    public Doctor addDoctor(Doctor doctor) {
    if (doctor == null) {
        throw new IllegalArgumentException("Doctor cannot be null.");
    }
    if (doctor.getId() == null || doctor.getId().isBlank()) {
        throw new IllegalArgumentException("Doctor ID cannot be null or empty.");
    }
    if (userRepo.findById(doctor.getId()).isPresent()) {
        throw new IllegalArgumentException("Doctor ID already exists.");
    }
    if (doctor.getDepartmentId() == null || doctor.getDepartmentId().isBlank()) {
        throw new IllegalArgumentException("Doctor must be assigned to a department.");
    }
    if (departmentRepo.findById(doctor.getDepartmentId().trim()).isEmpty()) {
        throw new IllegalArgumentException("Department not found.");
    }
    userRepo.save(doctor);
    return doctor;
}

    public void updateDoctor(Doctor doctor) {
    if (doctor == null) {
        throw new IllegalArgumentException("Doctor cannot be null.");
    }
    if (userRepo.findById(doctor.getId()).isEmpty()) {
        throw new IllegalArgumentException("Doctor not found.");
    }
    if (doctor.getDepartmentId() == null || doctor.getDepartmentId().isBlank()) {
        throw new IllegalArgumentException("Doctor must be assigned to a department.");
    }
    if (departmentRepo.findById(doctor.getDepartmentId().trim()).isEmpty()) {
        throw new IllegalArgumentException("Department not found.");
    }
    userRepo.save(doctor);
}

    public void deactivateDoctor(String doctorId) {
    if (doctorId == null || doctorId.isBlank()) {
        throw new IllegalArgumentException("Doctor ID cannot be null or empty.");
    }
    Optional<User> existing = userRepo.findById(doctorId);
    if (existing.isEmpty() || !(existing.get() instanceof Doctor)) {
        throw new IllegalArgumentException("Doctor not found.");
    }
    Doctor doctor = (Doctor) existing.get();
    doctor.deactivate();
    userRepo.save(doctor);
}

    public void configureWorkingSchedule(String doctorId, List<WorkingHours> schedule, int slotDurationMinutes, double fee) {
    if (doctorId == null || doctorId.isBlank()) {
        throw new IllegalArgumentException("Doctor ID cannot be null or empty.");
    }
    Optional<User> existing = userRepo.findById(doctorId);
    if (existing.isEmpty() || !(existing.get() instanceof Doctor)) {
        throw new IllegalArgumentException("Doctor not found.");
    }
    Doctor doctor = (Doctor) existing.get();
    doctor.updateWorkingSchedule(schedule, slotDurationMinutes, fee);
    userRepo.save(doctor);
}

    public List<Doctor> getDoctorsByDepartment(String deptId) {
    if (deptId == null || deptId.isBlank()) {
        throw new IllegalArgumentException("Department ID cannot be null or empty.");
    }
    String trimmedDeptId = deptId.trim();
    if (departmentRepo.findById(trimmedDeptId).isEmpty()) {
        throw new IllegalArgumentException("Department not found.");
    }
    List<Doctor> doctors = new ArrayList<>();
    for (User user : userRepo.findAll()) {
        if (user instanceof Doctor) {
            Doctor doctor = (Doctor) user;
            if (doctor.getDepartmentId() != null && doctor.getDepartmentId().trim().equals(trimmedDeptId)) {
                doctors.add(doctor);
            }
        }
    }
    return doctors;
}

    public List<Doctor> getAllDoctors() {
        List<Doctor> doctors = new ArrayList<>();
        for (User user : userRepo.findAll()) {
            if (user instanceof Doctor) {
            
                doctors.add((Doctor) user);
            }
        }
        return doctors;
    }
}
