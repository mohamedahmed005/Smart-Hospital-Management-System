package com.careflow.service;

import com.careflow.exception.ValidationException;
import com.careflow.model.Patient;
import com.careflow.pattern.observer.EventType;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventPublisher;
import com.careflow.repository.Repository;
import java.util.List;
import java.util.stream.Collectors;

public class PatientService {
    private final Repository<Patient, String> patientRepo;
    private final HospitalEventPublisher eventPublisher;

    public PatientService(Repository<Patient, String> patientRepo, HospitalEventPublisher eventPublisher) {
        this.patientRepo = patientRepo;
        this.eventPublisher = eventPublisher;
    }

    public Patient registerPatient(Patient patient) {
        if (patient == null) {
            throw new ValidationException("patient", "Patient is required.");
        }
        patient.validateContactInfo();
        if (patientRepo.existsById(patient.getId())) {
            throw new ValidationException("id", "Patient ID already exists: " + patient.getId());
        }
        validateUniquePatient(patient);
        patientRepo.save(patient);
        eventPublisher.notifyListeners(new HospitalEvent(EventType.PATIENT_REGISTERED,
                "Registered patient " + patient.getFullName() + " (" + patient.getId() + ")", patient));
        return patient;
    }

    public void updatePatient(Patient patient) {
        if (patient == null) {
            throw new ValidationException("patient", "Patient is required.");
        }
        if (!patientRepo.existsById(patient.getId())) {
            throw new ValidationException("patientId", "Patient not found: " + patient.getId());
        }
        patient.validateContactInfo();
        validateUniquePatient(patient);
        patientRepo.save(patient);
    }

    public Patient getPatientById(String patientId) {
        return patientRepo.findById(patientId)
                .orElseThrow(() -> new ValidationException("patientId", "Patient not found: " + patientId));
    }

    public List<Patient> searchPatients(String query) {
        if (query == null || query.isBlank()) {
            return patientRepo.findAll();
        }
        return patientRepo.findAll().stream()
                .filter(patient -> patient.matchesSearch(query))
                .collect(Collectors.toList());
    }

    public List<Patient> getAllPatients() {
        return patientRepo.findAll();
    }

    private void validateUniquePatient(Patient patient) {
        for (Patient existing : patientRepo.findAll()) {
            if (existing.getId().equals(patient.getId())) {
                continue;
            }
            if (existing.getPhone().equals(patient.getPhone())) {
                throw new ValidationException("phone", "A patient with this phone number already exists.");
            }
        }
    }
}
