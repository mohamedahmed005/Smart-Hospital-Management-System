package com.careflow.repository;

import com.careflow.model.Consultation;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
        if (patientId == null) {
            return result;
        }
        for (Consultation consultation : findAll()) {
            if (consultation != null && patientId.equals(consultation.getPatientId())) {
                result.add(consultation);
            }
        }
        return result;
    }

    public Optional<Consultation> findByAppointmentId(String aptId) {
        if (aptId == null) {
            return Optional.empty();
        }
        for (Consultation consultation : findAll()) {
            if (consultation != null && aptId.equals(consultation.getAppointmentId())) {
                return Optional.of(consultation);
            }
        }
        return Optional.empty();
    }
}