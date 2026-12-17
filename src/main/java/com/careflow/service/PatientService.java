package com.careflow.service;

import java.util.ArrayList;
import java.util.List;

import com.careflow.model.Patient;
import com.careflow.pattern.observer.EventType;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventPublisher;
import com.careflow.repository.Repository;

public class PatientService {
    private final Repository<Patient, String> patientRepo;
    private final HospitalEventPublisher eventPublisher;

    public PatientService(Repository<Patient, String> patientRepo, HospitalEventPublisher eventPublisher) {
        this.patientRepo = patientRepo;
        this.eventPublisher = eventPublisher;
    }

    public Patient registerPatient(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient must not be null.");
        }
        patient.validateContactInfo();
        validateUniquePatient(patient);
        patientRepo.save(patient);

        if (eventPublisher != null) {
            eventPublisher.notifyListeners(new HospitalEvent(
                    EventType.PATIENT_REGISTERED,
                    "Registered patient " + patient.getId(),
                    patient
            ));
        }
        return patient;
    }

    public void updatePatient(Patient patient) {
        if (patient == null || patient.getId() == null || patient.getId().isBlank()) {
            throw new IllegalArgumentException("Patient and patient ID must not be null or blank.");
        }
        if (patientRepo.findById(patient.getId()).isEmpty()) {
            throw new IllegalArgumentException("Patient not found: " + patient.getId());
        }
        patient.validateContactInfo();
        validateUniquePatient(patient);
        patientRepo.save(patient);
    }

    public Patient getPatientById(String patientId) {
        if (patientId == null || patientId.isBlank()) {
            throw new IllegalArgumentException("Patient ID must not be empty.");
        }
        return patientRepo.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found: " + patientId));
    }

    public List<Patient> searchPatients(String query) {
        List<Patient> all = patientRepo.findAll();
        if (query == null || query.isBlank()) {
            return new ArrayList<>(all);
        }
        List<Patient> matches = new ArrayList<>();
        for (Patient p : all) {
            if (p != null && p.matchesSearch(query)) {
                matches.add(p);
            }
        }
        return matches;
    }

    public List<Patient> getAllPatients() {
        return patientRepo.findAll();
    }

    private void validateUniquePatient(Patient patient) {
        String phone = patient.getPhone();

        for (Patient existing : patientRepo.findAll()) {
            if (existing == null || existing.getId() == null) {
                continue;
            }
            if (existing.getId().equals(patient.getId())) {
                continue;
            }
            if (phone != null && !phone.isBlank() && phone.equalsIgnoreCase(existing.getPhone())) {
                throw new IllegalArgumentException("A patient with phone '" + phone + "' already exists.");
            }
        }
    }
}