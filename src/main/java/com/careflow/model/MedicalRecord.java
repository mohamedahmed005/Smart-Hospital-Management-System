package com.careflow.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.careflow.exception.ValidationException;

public class MedicalRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String recordId;
    private String patientId;
    private List<String> consultationIds;
    private List<String> diagnoses;
    private List<Prescription> prescriptions;

    public MedicalRecord(String recordId, String patientId) {
        this.recordId = recordId;
        this.patientId = patientId;
        this.consultationIds = new ArrayList<>();
        this.diagnoses = new ArrayList<>();
        this.prescriptions = new ArrayList<>();
    }

    public String getRecordId(){
         return recordId;
         }

    public String getPatientId() {
         return patientId;
         }

    public List<String> getConsultationIds() {
        return consultationIds == null ? new ArrayList<>() : new ArrayList<>(consultationIds);
    }

    public void addConsultation(Consultation consultation) {
        addConsultation(consultation, null);
    }

    public void addConsultation(Consultation consultation, Prescription prescription) {
        if (consultation == null) {
            throw new ValidationException("consultation", "Consultation cannot be null.");
        }
        if (patientId != null && !patientId.equals(consultation.getPatientId())) {
            throw new ValidationException("consultation", "Consultation belongs to a different patient.");
        }
        ensureLists();
        if (consultationIds.contains(consultation.getConsultationId())) {
            return;
        }
        consultationIds.add(consultation.getConsultationId());
        if (consultation.getDiagnosis() != null && !consultation.getDiagnosis().isBlank()) {
            diagnoses.add(consultation.getDiagnosis());
        }
        if (prescription != null) {
            prescriptions.add(prescription);
        }
    }

    public List<String> getPastDiagnoses() {
        return diagnoses == null ? new ArrayList<>() : new ArrayList<>(diagnoses);
    }

    public List<Prescription> getPastPrescriptions() {
        return prescriptions == null ? new ArrayList<>() : new ArrayList<>(prescriptions);
    }

    private void ensureLists() {
        if (consultationIds == null) consultationIds = new ArrayList<>();
        if (diagnoses == null) diagnoses = new ArrayList<>();
        if (prescriptions == null) prescriptions = new ArrayList<>();
    }
}