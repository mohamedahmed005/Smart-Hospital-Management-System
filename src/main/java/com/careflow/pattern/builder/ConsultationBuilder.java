package com.careflow.pattern.builder;

import com.careflow.model.Appointment;
import com.careflow.model.Consultation;
import com.careflow.model.Prescription;
import com.careflow.model.TestRequest;
import com.careflow.model.VitalSigns;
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

    public Consultation build() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
