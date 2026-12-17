package com.careflow.pattern.builder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.careflow.model.Appointment;
import com.careflow.model.Consultation;
import com.careflow.model.Prescription;
import com.careflow.model.TestRequest;
import com.careflow.model.VitalSigns;

public class ConsultationBuilder {
    private Appointment appointment;
    private VitalSigns vitalSigns;
    private String symptoms;
    private String diagnosis;
    private String clinicalNotes;
    private final List<TestRequest> testRequests;
    private Prescription prescription;

    public ConsultationBuilder() {
        this.testRequests = new ArrayList<>();
    }

    public ConsultationBuilder forAppointment(Appointment appointment) {
        this.appointment = appointment;
        return this;
    }

    public ConsultationBuilder withVitals(VitalSigns vitalSigns) {
        this.vitalSigns = vitalSigns;
        return this;
    }

    public ConsultationBuilder withSymptoms(String symptoms) {
        this.symptoms = symptoms;
        return this;
    }

    public ConsultationBuilder withDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
        return this;
    }

    public ConsultationBuilder withClinicalNotes(String clinicalNotes) {
        this.clinicalNotes = clinicalNotes;
        return this;
    }

    public ConsultationBuilder addTestRequest(TestRequest test) {
        if (test != null) {
            this.testRequests.add(test);
        }
        return this;
    }

    public ConsultationBuilder withPrescription(Prescription prescription) {
        this.prescription = prescription;
        return this;
    }

    public Consultation build() {
        if (appointment == null) {
            throw new IllegalStateException("Appointment is required to build a consultation.");
        }
        if (vitalSigns != null) {
            vitalSigns.validate();
        }
        if (diagnosis == null || diagnosis.isBlank()) {
            throw new IllegalArgumentException("Diagnosis must not be empty.");
        }
        for (TestRequest test : testRequests) {
            if (test != null) {
                test.validate();
            }
        }

        String consultationId = "CONS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String prescriptionId = (prescription != null) ? prescription.getPrescriptionId() : null;

        return new Consultation(
                consultationId,
                appointment.getAppointmentId(),
                appointment.getDoctorId(),
                appointment.getPatientId(),
                vitalSigns,
                symptoms != null ? symptoms.trim() : "",
                diagnosis.trim(),
                clinicalNotes != null ? clinicalNotes.trim() : "",
                new ArrayList<>(testRequests),
                prescriptionId,
                LocalDateTime.now()
        );
    }
}