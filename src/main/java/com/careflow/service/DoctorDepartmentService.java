package com.careflow.service;

import java.util.ArrayList;
import java.util.List;

import com.careflow.model.Department;
import com.careflow.model.Doctor;
import com.careflow.model.User;
import com.careflow.model.WorkingHours;
import com.careflow.repository.Repository;

public class DoctorDepartmentService {
    private final Repository<Department, String> departmentRepo;
    private final Repository<User, String> userRepo;

    public DoctorDepartmentService(Repository<Department, String> departmentRepo, Repository<User, String> userRepo) {
        this.departmentRepo = departmentRepo;
        this.userRepo = userRepo;
    }

    public Department addDepartment(Department dept) {
        if (dept == null || dept.getDepartmentId() == null || dept.getDepartmentId().isBlank()) {
            throw new IllegalArgumentException("Department and department ID are required.");
        }
        if (departmentRepo.findById(dept.getDepartmentId()).isPresent()) {
            throw new IllegalArgumentException("Department already exists: " + dept.getDepartmentId());
        }
        departmentRepo.save(dept);
        return dept;
    }

    public void updateDepartment(Department dept) {
        if (dept == null || dept.getDepartmentId() == null || dept.getDepartmentId().isBlank()) {
            throw new IllegalArgumentException("Department and department ID are required.");
        }
        if (departmentRepo.findById(dept.getDepartmentId()).isEmpty()) {
            throw new IllegalArgumentException("Department not found: " + dept.getDepartmentId());
        }
        departmentRepo.save(dept);
    }

    public List<Department> getAllDepartments() {
        return departmentRepo.findAll();
    }

    public Doctor addDoctor(Doctor doctor) {
        if (doctor == null || doctor.getId() == null || doctor.getId().isBlank()) {
            throw new IllegalArgumentException("Doctor and doctor ID are required.");
        }
        if (userRepo.findById(doctor.getId()).isPresent()) {
            throw new IllegalArgumentException("Doctor already exists: " + doctor.getId());
        }
        userRepo.save(doctor);
        return doctor;
    }

    public void updateDoctor(Doctor doctor) {
        if (doctor == null || doctor.getId() == null || doctor.getId().isBlank()) {
            throw new IllegalArgumentException("Doctor and doctor ID are required.");
        }
        if (userRepo.findById(doctor.getId()).isEmpty()) {
            throw new IllegalArgumentException("Doctor not found: " + doctor.getId());
        }
        userRepo.save(doctor);
    }

    public void deactivateDoctor(String doctorId) {
        Doctor doctor = requireDoctor(doctorId);
        doctor.deactivate();
        userRepo.save(doctor);
    }

    public void configureWorkingSchedule(String doctorId, List<WorkingHours> schedule, int slotMin, double fee) {
        Doctor doctor = requireDoctor(doctorId);
        doctor.updateWorkingSchedule(schedule, slotMin, fee);
        userRepo.save(doctor);
    }

    public List<Doctor> getDoctorsByDepartment(String deptId) {
        List<Doctor> result = new ArrayList<>();
        if (deptId == null || deptId.isBlank()) {
            return result;
        }
        for (User u : userRepo.findAll()) {
            if (u instanceof Doctor d && deptId.equals(d.getDepartmentId())) {
                result.add(d);
            }
        }
        return result;
    }

    public List<Doctor> getAllDoctors() {
        List<Doctor> result = new ArrayList<>();
        for (User u : userRepo.findAll()) {
            if (u instanceof Doctor d) {
                result.add(d);
            }
        }
        return result;
    }

    private Doctor requireDoctor(String doctorId) {
        if (doctorId == null || doctorId.isBlank()) {
            throw new IllegalArgumentException("Doctor ID is required.");
        }
        User user = userRepo.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found: " + doctorId));
        if (!(user instanceof Doctor doctor)) {
            throw new IllegalArgumentException("User is not a doctor: " + doctorId);
        }
        return doctor;
    }
}