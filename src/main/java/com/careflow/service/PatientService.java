package com.careflow.service;

import com.careflow.model.Patient;
import com.careflow.pattern.observer.HospitalEventPublisher;
import com.careflow.repository.Repository;
import java.util.List;

public class PatientService {
    private final Repository<Patient, String> patientRepo;
    private final HospitalEventPublisher eventPublisher;

    public PatientService(Repository<Patient, String> patientRepo, HospitalEventPublisher eventPublisher) {
        this.patientRepo = patientRepo;
        this.eventPublisher = eventPublisher;
    }

    public Patient registerPatient(Patient patient) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void updatePatient(Patient patient) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public Patient getPatientById(String patientId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Patient> searchPatients(String query) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Patient> getAllPatients() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    private void validateUniquePatient(Patient patient) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
