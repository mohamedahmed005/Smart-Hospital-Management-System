package com.careflow.model;

import java.io.*;

public class PrescriptionItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private String medicationId;
    private String dosage;
    private String frequency;
    private String duration;
    private String instructions;
    private int prescribedQty;
    private int dispensedQty;

    public PrescriptionItem(String medicationId, String dosage, String frequency, String duration,
                            String instructions, int prescribedQty) {
        this.medicationId = medicationId;
        this.dosage = dosage;
        this.frequency = frequency;
        this.duration = duration;
        this.instructions = instructions;
        this.prescribedQty = prescribedQty;
        this.dispensedQty = 0;
    }

    public int getRemainingQty() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void recordDispensed(int qty) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public double getDispensedCost() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public String getMedicationId() {
        return medicationId;
    }
}
