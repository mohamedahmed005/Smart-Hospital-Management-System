package com.careflow.repository;

import com.careflow.model.Medication;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class MedicationRepository extends FileRepository<Medication, String> {
    public MedicationRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String extractId(Medication entity) {
        return entity.getMedicationId();
    }

    public Optional<Medication> findByName(String name) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Medication> findLowStock() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Medication> searchByKeyword(String query) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
