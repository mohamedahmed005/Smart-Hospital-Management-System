package com.careflow.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class MedicalRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String recordId;
    private String patientId;
    private List<Consultation> consultations;

    public MedicalRecord(String recordId, String patientId) {
        this.recordId = recordId;
        this.patientId = patientId;
        this.consultations = new ArrayList<>();
    }

    public void addConsultation(Consultation consultation) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<String> getPastDiagnoses() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Prescription> getPastPrescriptions() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
