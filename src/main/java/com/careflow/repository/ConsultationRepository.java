package com.careflow.repository;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.careflow.model.Consultation;

public class ConsultationRepository extends FileRepository<Consultation, String> {
    public ConsultationRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String extractId(Consultation entity) {
        return entity.getConsultationId();
    }

    public List<Consultation> findByPatientId(String patientId) {
        List<Consultation> result = new ArrayList<>();
        if (patientId == null || patientId.isBlank()) {
            return result;
        }
        for (Consultation c : findAll()) {
            if (c != null && patientId.equals(c.getPatientId())) {
                result.add(c);
            }
        }
        return result;
    }

    public Optional<Consultation> findByAppointmentId(String aptId) {
        if (aptId == null || aptId.isBlank()) {
            return Optional.empty();
        }
        for (Consultation c : findAll()) {
            if (c != null && aptId.equals(c.getAppointmentId())) {
                return Optional.of(c);
            }
        }
        return Optional.empty();
    }
}