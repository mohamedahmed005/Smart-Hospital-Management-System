package com.careflow.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class DispenseRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String dispenseId;
    private String prescriptionId;
    private String pharmacistId;
    private String medicationId;
    private int quantityDispensed;
    private LocalDateTime dispensedAt;

    public DispenseRecord(String dispenseId, String prescriptionId, String pharmacistId,
                          String medicationId, int quantityDispensed, LocalDateTime dispensedAt) {
        this.dispenseId = dispenseId;
        this.prescriptionId = prescriptionId;
        this.pharmacistId = pharmacistId;
        this.medicationId = medicationId;
        this.quantityDispensed = quantityDispensed;
        this.dispensedAt = dispensedAt;
    }

    public String formatSummary() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
