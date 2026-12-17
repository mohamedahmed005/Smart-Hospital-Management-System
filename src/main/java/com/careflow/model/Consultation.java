package com.careflow.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Consultation implements Serializable {
    private static final long serialVersionUID = 1L;

    private String consultationId;
    private String appointmentId;
    private String doctorId;
    private String patientId;
    private VitalSigns vitalSigns;
    private String symptoms;
    private String diagnosis;
    private String clinicalNotes;
    private List<TestRequest> testRequests;
    private String prescriptionId;
    private LocalDateTime completedAt;

    public Consultation(String consultationId, String appointmentId, String doctorId, String patientId,
                        VitalSigns vitalSigns, String symptoms, String diagnosis, String clinicalNotes,
                        List<TestRequest> testRequests, String prescriptionId, LocalDateTime completedAt) {
        this.consultationId = consultationId;
        this.appointmentId = appointmentId;
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.vitalSigns = vitalSigns;
        this.symptoms = symptoms;
        this.diagnosis = diagnosis;
        this.clinicalNotes = clinicalNotes;
        this.testRequests = testRequests != null ? new ArrayList<>(testRequests) : new ArrayList<>();
        this.prescriptionId = prescriptionId;
        this.completedAt = completedAt;
    }

    public String getConsultationId() {
        return consultationId;
    }

    public boolean hasPrescription() {
        return prescriptionId != null && !prescriptionId.isBlank();
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getPatientId() {
        return patientId;
    }

    public VitalSigns getVitalSigns() {
        return vitalSigns;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public String getClinicalNotes() {
        return clinicalNotes;
    }

    public String getPrescriptionId() {
        return prescriptionId;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public List<TestRequest> getTestRequests() {
        return testRequests != null ? Collections.unmodifiableList(testRequests) : Collections.emptyList();
    }

    public double getTotalTestFees() {
        double total = 0.0;
        if (testRequests != null) {
            for (TestRequest test : testRequests) {
                if (test != null) {
                    total += test.getFee();
                }
            }
        }
        return total;
    }
}