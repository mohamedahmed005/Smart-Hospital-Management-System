package com.careflow.repository;

import com.careflow.model.Patient;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class PatientRepository extends FileRepository<Patient, String> {
    public PatientRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String extractId(Patient entity) {
        return entity.getId();
    }

    public Optional<Patient> findByPhone(String phone) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Patient> searchByKeyword(String query) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
