package com.careflow.pattern.builder;

import com.careflow.exception.ValidationException;
import com.careflow.model.Appointment;
import com.careflow.model.Consultation;
import com.careflow.model.Prescription;
import com.careflow.model.TestRequest;
import com.careflow.model.VitalSigns;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
        this.testRequests.add(test);
        return this;
    }

    public ConsultationBuilder withPrescription(Prescription prescription) {
        this.prescription = prescription;
        return this;
    }

    public static String consultationIdFor(Appointment appointment) {
        return "CONS-" + suffixOf(appointment);
    }

    public static String prescriptionIdFor(Appointment appointment) {
        return "RX-" + suffixOf(appointment);
    }

    public Consultation build() {
        if (appointment == null) {
            throw new ValidationException("appointment", "A consultation must be linked to an appointment.");
        }
        if (vitalSigns == null) {
            throw new ValidationException("vitalSigns", "Vital signs are required.");
        }
        vitalSigns.validate();
        if (symptoms == null || symptoms.isBlank()) {
            throw new ValidationException("symptoms", "Symptoms are required.");
        }
        if (diagnosis == null || diagnosis.isBlank()) {
            throw new ValidationException("diagnosis", "Diagnosis is required.");
        }
        for (TestRequest test : testRequests) {
            if (test == null) {
                throw new ValidationException("testRequest", "Test request cannot be null.");
            }
            test.validate();
        }
        return new Consultation(consultationIdFor(appointment), appointment.getAppointmentId(),
                appointment.getDoctorId(), appointment.getPatientId(), vitalSigns, symptoms.trim(),
                diagnosis.trim(), clinicalNotes == null ? "" : clinicalNotes.trim(),
                new ArrayList<>(testRequests), prescription == null ? null : prescription.getPrescriptionId(),
                LocalDateTime.now());
    }

    private static String suffixOf(Appointment appointment) {
        if (appointment == null || appointment.getAppointmentId() == null) {
            throw new ValidationException("appointment", "Appointment is required.");
        }
        return appointment.getAppointmentId().replaceFirst("^APT-", "");
    }
}