package com.careflow.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DispenseRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private String dispenseId;
    private String prescriptionId;
    private String pharmacistId;
    private String medicationId;
    private int quantityDispensed;
    private LocalDateTime dispensedAt;

    public DispenseRecord(String dispenseId, String prescriptionId, String pharmacistId,
                          String medicationId, int quantityDispensed, LocalDateTime dispensedAt) {
        if (quantityDispensed <= 0) {
            throw new IllegalArgumentException("Quantity dispensed must be greater than zero.");
        }
        this.dispenseId = dispenseId;
        this.prescriptionId = prescriptionId;
        this.pharmacistId = pharmacistId;
        this.medicationId = medicationId;
        this.quantityDispensed = quantityDispensed;
        this.dispensedAt = dispensedAt != null ? dispensedAt : LocalDateTime.now();
    }

    public String getDispenseId() {
        return dispenseId;
    }

    public String getPrescriptionId() {
        return prescriptionId;
    }

    public String getPharmacistId() {
        return pharmacistId;
    }

    public String getMedicationId() {
        return medicationId;
    }

    public int getQuantityDispensed() {
        return quantityDispensed;
    }

    public LocalDateTime getDispensedAt() {
        return dispensedAt;
    }

    public String formatSummary() {
        String timestamp = dispensedAt != null ? dispensedAt.format(FORMATTER) : "N/A";
        return String.format("[%s] %s | Rx: %s | Med: %s (Qty: %d) | Pharmacist: %s",
                timestamp,
                dispenseId != null ? dispenseId : "N/A",
                prescriptionId != null ? prescriptionId : "N/A",
                medicationId != null ? medicationId : "N/A",
                quantityDispensed,
                pharmacistId != null ? pharmacistId : "N/A");
    }
}