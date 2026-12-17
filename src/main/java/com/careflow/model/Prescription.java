package com.careflow.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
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

    public String getConsultationId() {
        return consultationId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public List<PrescriptionItem> getItems() {
        if (items == null) {
            items = new ArrayList<>();
        }
        return Collections.unmodifiableList(items);
    }

    public PrescriptionStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void addItem(PrescriptionItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Prescription item must not be null.");
        }
        if (status == PrescriptionStatus.REJECTED || status == PrescriptionStatus.DISPENSED) {
            throw new IllegalStateException("Cannot add items to a " + status + " prescription.");
        }
        if (items == null) {
            items = new ArrayList<>();
        }
        items.add(item);
        updateFulfillmentStatus();
    }

    public boolean isFullyDispensed() {
        if (items == null || items.isEmpty()) {
            return false;
        }
        for (PrescriptionItem item : items) {
            if (item != null && item.getRemainingQty() > 0) {
                return false;
            }
        }
        return true;
    }

    public boolean hasPendingItems() {
        if (items == null || items.isEmpty()) {
            return false;
        }
        for (PrescriptionItem item : items) {
            if (item != null && item.getRemainingQty() > 0) {
                return true;
            }
        }
        return false;
    }

    public void updateFulfillmentStatus() {
        if (status == PrescriptionStatus.REJECTED) {
            return;
        }
        if (items == null || items.isEmpty()) {
            this.status = PrescriptionStatus.PENDING;
            return;
        }

        if (isFullyDispensed()) {
            this.status = PrescriptionStatus.DISPENSED;
            return;
        }

        boolean anyDispensed = false;
        for (PrescriptionItem item : items) {
            if (item != null && item.getDispensedQty() > 0) {
                anyDispensed = true;
                break;
            }
        }

        this.status = anyDispensed
                ? PrescriptionStatus.PARTIALLY_DISPENSED
                : PrescriptionStatus.PENDING;
    }

    public void reject(String reason) {
        if (status == PrescriptionStatus.DISPENSED) {
            throw new IllegalStateException("Cannot reject an already dispensed prescription.");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Rejection reason must not be empty.");
        }
        this.status = PrescriptionStatus.REJECTED;
        this.rejectionReason = reason.trim();
    }
}