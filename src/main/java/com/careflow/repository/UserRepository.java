package com.careflow.repository;

import com.careflow.model.Doctor;
import com.careflow.model.User;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class UserRepository extends FileRepository<User, String> {
    public UserRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String extractId(User entity) {
        return entity.getId();
    }

    public Optional<User> findByUsername(String username) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Doctor> findDoctorsByDepartment(String deptId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Doctor> findAllDoctors() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
