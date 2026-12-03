package com.careflow.repository;

import com.careflow.model.Prescription;
import com.careflow.model.PrescriptionStatus;
import java.nio.file.Path;
import java.util.List;

public class PrescriptionRepository extends FileRepository<Prescription, String> {
    public PrescriptionRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String extractId(Prescription entity) {
        return entity.getPrescriptionId();
    }

    public List<Prescription> findByStatus(PrescriptionStatus status) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Prescription> findByPatientId(String patientId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
