package com.careflow.repository;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.careflow.model.Prescription;
import com.careflow.model.PrescriptionStatus;

public class PrescriptionRepository extends FileRepository<Prescription, String> {
    public PrescriptionRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String extractId(Prescription entity) {
        return entity.getPrescriptionId();
    }

    public List<Prescription> findByStatus(PrescriptionStatus status) {
        List<Prescription> result = new ArrayList<>();
        if (status == null) {
            return result;
        }
        for (Prescription p : findAll()) {
            if (p != null && p.getStatus() == status) {
                result.add(p);
            }
        }
        return result;
    }

    public List<Prescription> findByPatientId(String patientId) {
        List<Prescription> result = new ArrayList<>();
        if (patientId == null || patientId.isBlank()) {
            return result;
        }
        for (Prescription p : findAll()) {
            if (p != null && patientId.equals(p.getPatientId())) {
                result.add(p);
            }
        }
        return result;
    }
}