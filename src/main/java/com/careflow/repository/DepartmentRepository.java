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
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
