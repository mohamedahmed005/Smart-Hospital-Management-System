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

    public DispenseRecord(String dispenseId, String prescriptionId,
                          String pharmacistId, String medicationId,
                          int quantityDispensed){

        if (dispenseId == null || dispenseId.isBlank()
                || prescriptionId == null || prescriptionId.isBlank()
                || pharmacistId == null || pharmacistId.isBlank()
                || medicationId == null || medicationId.isBlank()
                || quantityDispensed <= 0){

            throw new IllegalArgumentException("Invalid dispense record information");
        }
        this.dispenseId = dispenseId;
        this.prescriptionId = prescriptionId;
        this.pharmacistId = pharmacistId;
        this.medicationId = medicationId;
        this.quantityDispensed = quantityDispensed;
        this.dispensedAt = LocalDateTime.now();
    }

    public String formatSummary(){
        return "Dispense ID: " + dispenseId
                + ", Prescription ID: " + prescriptionId
                + ", Pharmacist ID: " + pharmacistId
                + ", Medication ID: " + medicationId
                + ", Quantity: " + quantityDispensed
                + ", Dispensed At: " + dispensedAt;
    }
}