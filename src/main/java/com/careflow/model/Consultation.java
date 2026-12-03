package com.careflow.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

public class Consultation implements Serializable {
    private static final long serialVersionUID = 1L;

    private String consultationId;
    private Appointment appointment;
    private Doctor doctor;
    private Patient patient;
    private VitalSigns vitalSigns;
    private String symptoms;
    private String diagnosis;
    private String clinicalNotes;
    private List<TestRequest> testRequests;
    private Prescription prescription;
    private LocalDateTime completedAt;

    public Consultation(String consultationId, Appointment appointment, Doctor doctor, Patient patient,
                        VitalSigns vitalSigns, String symptoms, String diagnosis, String clinicalNotes,
                        List<TestRequest> testRequests, Prescription prescription, LocalDateTime completedAt) {
        this.consultationId = consultationId;
        this.appointment = appointment;
        this.doctor = doctor;
        this.patient = patient;
        this.vitalSigns = vitalSigns;
        this.symptoms = symptoms;
        this.diagnosis = diagnosis;
        this.clinicalNotes = clinicalNotes;
        this.testRequests = testRequests;
        this.prescription = prescription;
        this.completedAt = completedAt;
    }

    public String getConsultationId() {
        return consultationId;
    }

    public double getTotalTestFees() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public boolean hasPrescription() {
        return prescription != null;
    }
}
