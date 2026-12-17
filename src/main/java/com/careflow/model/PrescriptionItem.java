package com.careflow.model;

import java.io.Serializable;

public class PrescriptionItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private String medicationId;
    private Medication medication; // For deserializing legacy/seed JSON that embeds medication object
    private String dosage;
    private String frequency;
    private String duration;
    private String instructions;
    private int prescribedQty;
    private int dispensedQty;

    public PrescriptionItem(String medicationId, String dosage, String frequency, String duration,
                            String instructions, int prescribedQty) {
        if (medicationId == null || medicationId.isBlank()) {
            throw new IllegalArgumentException("Medication ID must not be empty.");
        }
        if (prescribedQty <= 0) {
            throw new IllegalArgumentException("Prescribed quantity must be greater than zero.");
        }
        this.medicationId = medicationId;
        this.dosage = dosage;
        this.frequency = frequency;
        this.duration = duration;
        this.instructions = instructions;
        this.prescribedQty = prescribedQty;
        this.dispensedQty = 0;
    }

    public String getMedicationId() {
        if (medicationId != null && !medicationId.isBlank()) {
            return medicationId;
        }
        return medication != null ? medication.getMedicationId() : null;
    }

    public String getDosage() {
        return dosage;
    }

    public String getFrequency() {
        return frequency;
    }

    public String getDuration() {
        return duration;
    }

    public String getInstructions() {
        return instructions;
    }

    public int getPrescribedQty() {
        return prescribedQty;
    }

    public int getDispensedQty() {
        return dispensedQty;
    }

    public int getRemainingQty() {
        return Math.max(0, prescribedQty - dispensedQty);
    }

    public void recordDispensed(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Dispensed quantity must be greater than zero.");
        }
        if (qty > getRemainingQty()) {
            throw new IllegalArgumentException(
                    "Cannot dispense " + qty + " units; only " + getRemainingQty() + " remaining.");
        }
        this.dispensedQty += qty;
    }

    public double getDispensedCost() {
        if (medication != null) {
            return dispensedQty * medication.getUnitPrice();
        }
        return 0.0;
    }

    public double getDispensedCost(double unitPrice) {
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative.");
        }
        return dispensedQty * unitPrice;
    }
}