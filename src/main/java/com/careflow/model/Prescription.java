package com.careflow.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Prescription implements Serializable {
    private static final long serialVersionUID = 1L;

    private String prescriptionId;
    private String consultationId;
    private String patientId;
    private String doctorId;
    private List<PrescriptionItem> items;
    private PrescriptionStatus status;
    private LocalDateTime createdAt;
    private String rejectionReason;

    public Prescription(String prescriptionId, String consultationId, String patientId, String doctorId) {
        this.prescriptionId = prescriptionId;
        this.consultationId = consultationId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.items = new ArrayList<>();
        this.status = PrescriptionStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public String getPrescriptionId() {
        return prescriptionId;
    }

    public void addItem(PrescriptionItem item) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public boolean isFullyDispensed() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public boolean hasPendingItems() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void updateFulfillmentStatus() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void reject(String reason) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
