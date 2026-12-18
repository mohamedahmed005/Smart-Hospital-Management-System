package com.careflow.repository;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.careflow.model.Appointment;

public class AppointmentRepository extends FileRepository<Appointment, String> {
    public AppointmentRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String extractId(Appointment entity) {
        return entity.getAppointmentId();
    }

    public List<Appointment> findByDoctorAndDate(String doctorId, LocalDate date) {
        List<Appointment> result = new ArrayList<>();
        if (doctorId == null || doctorId.isBlank() || date == null) {
            return result;
        }
        for (Appointment apt : findAll()) {
            if (apt != null
                    && doctorId.equals(apt.getDoctorId())
                    && apt.getDateTime() != null
                    && date.equals(apt.getDateTime().toLocalDate())) {
                result.add(apt);
            }
        }
        return result;
    }

    public List<Appointment> findByDate(LocalDate date) {
        List<Appointment> result = new ArrayList<>();
        if (date == null) {
            return result;
        }
        for (Appointment apt : findAll()) {
            if (apt != null && apt.getDateTime() != null && date.equals(apt.getDateTime().toLocalDate())) {
                result.add(apt);
            }
        }
        return result;
    }

    public List<Appointment> findByPatientId(String patientId) {
        List<Appointment> result = new ArrayList<>();
        if (patientId == null || patientId.isBlank()) {
            return result;
        }
        for (Appointment apt : findAll()) {
            if (apt != null && patientId.equals(apt.getPatientId())) {
                result.add(apt);
            }
        }
        return result;
    }
}