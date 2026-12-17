package com.careflow.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MedicalRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String recordId;
    private String patientId;
    private List<String> consultationIds;

    public MedicalRecord(String recordId, String patientId) {
        this.recordId = recordId;
        this.patientId = patientId;
        this.consultationIds = new ArrayList<>();
    }

    public String getRecordId() {
        return recordId;
    }

    public String getPatientId() {
        return patientId;
    }

    public List<String> getConsultationIds() {
        if (consultationIds == null) {
            consultationIds = new ArrayList<>();
        }
        return Collections.unmodifiableList(consultationIds);
    }

    public void addConsultation(Consultation consultation) {
        if (consultation == null || consultation.getConsultationId() == null || consultation.getConsultationId().isBlank()) {
            throw new IllegalArgumentException("Consultation and its ID must not be null or blank.");
        }
        if (consultationIds == null) {
            consultationIds = new ArrayList<>();
        }
        if (!consultationIds.contains(consultation.getConsultationId())) {
            consultationIds.add(consultation.getConsultationId());
        }
    }

    public List<String> getPastDiagnoses() {
        // Consultations are stored by ID only; resolve diagnoses via ConsultationService.
        return Collections.emptyList();
    }

    public List<Prescription> getPastPrescriptions() {
        // Prescriptions are stored by ID only; resolve prescriptions via ConsultationService / PrescriptionRepository.
        return Collections.emptyList();
    }
}