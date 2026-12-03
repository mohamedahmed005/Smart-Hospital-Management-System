package com.careflow.repository;

import com.careflow.model.Appointment;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class AppointmentRepository extends FileRepository<Appointment, String> {
    public AppointmentRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String extractId(Appointment entity) {
        return entity.getAppointmentId();
    }

    public List<Appointment> findByDoctorAndDate(String doctorId, LocalDate date) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Appointment> findByDate(LocalDate date) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Appointment> findByPatientId(String patientId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
