package com.careflow.model;

import java.io.*;
import java.time.*;
import java.util.*;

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
        this.testRequests = testRequests;
        this.prescriptionId = prescriptionId;
        this.completedAt = completedAt;
    }

    public String getConsultationId() {
        return consultationId;
    }

    public double getTotalTestFees() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public boolean hasPrescription() {
        return prescriptionId != null;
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

    public String getPrescriptionId() {
        return prescriptionId;
    }
}
