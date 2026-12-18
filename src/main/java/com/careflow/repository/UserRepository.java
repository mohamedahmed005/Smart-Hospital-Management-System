package com.careflow.repository;


import com.careflow.model.Doctor;
import com.careflow.model.User;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

public class UserRepository extends FileRepository<User, String> {
    public UserRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String extractId(User entity) {
        return entity.getId();
    }

    public Optional<User> findByUsername(String username) {
        if (username == null || username.isBlank()) {
            return Optional.empty();
        }
        String trimmedUsername = username.trim();
        for (User user : findAll()) {
            if (user.getUsername() != null && user.getUsername().equalsIgnoreCase(trimmedUsername)) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    public List<Doctor> findDoctorsByDepartment(String deptId) {
        if (deptId == null || deptId.isBlank()) {
            return List.of();
        }
        String trimmedDeptId = deptId.trim();
        List<Doctor> result = new ArrayList<>();
        for (Doctor doctor : findAllDoctors()) {
            if (doctor.getDepartmentId() != null && doctor.getDepartmentId().equals(trimmedDeptId)) {
                result.add(doctor);
            }
        }
        return result;
    }

    public List<Doctor> findAllDoctors() {
    List<Doctor> doctors = new ArrayList<>();
    for (User user : findAll()) {
        if (user instanceof Doctor doctor) {
            doctors.add(doctor);
        }
    }
    return doctors;
    }
    }

