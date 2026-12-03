package com.careflow.repository;

import com.careflow.model.Consultation;
import java.nio.file.Path;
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
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public Optional<Consultation> findByAppointmentId(String aptId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
