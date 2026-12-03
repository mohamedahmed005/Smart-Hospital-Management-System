package com.careflow.service;

import com.careflow.model.Department;
import com.careflow.model.Doctor;
import com.careflow.model.User;
import com.careflow.model.WorkingHours;
import com.careflow.repository.Repository;
import java.util.List;

public class DoctorDepartmentService {
    private final Repository<Department, String> departmentRepo;
    private final Repository<User, String> userRepo;

    public DoctorDepartmentService(Repository<Department, String> departmentRepo, Repository<User, String> userRepo) {
        this.departmentRepo = departmentRepo;
        this.userRepo = userRepo;
    }

    public Department addDepartment(Department dept) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void updateDepartment(Department dept) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Department> getAllDepartments() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public Doctor addDoctor(Doctor doctor) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void updateDoctor(Doctor doctor) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void deactivateDoctor(String doctorId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void configureWorkingSchedule(String doctorId, List<WorkingHours> schedule, int slotMin, double fee) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Doctor> getDoctorsByDepartment(String deptId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Doctor> getAllDoctors() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
