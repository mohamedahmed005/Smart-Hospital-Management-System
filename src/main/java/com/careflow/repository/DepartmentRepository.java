package com.careflow.repository;

import com.careflow.model.Department;


import java.nio.file.Path;
import java.util.Optional;

public class DepartmentRepository extends FileRepository<Department, String> {
    public DepartmentRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String extractId(Department entity) {
        return entity.getDepartmentId();
    }

    public Optional<Department> findByName(String name) {
        if (name == null || name.isBlank()) {
            return Optional.empty();
        }
        String trimmedName = name.trim();
        for (Department department : findAll()) {
            if (department.getName() != null && department.getName().equalsIgnoreCase(trimmedName)) {
                return Optional.of(department);
            }
        }
        return Optional.empty();
    }
}

     