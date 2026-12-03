package com.careflow.model;

import java.io.Serializable;

public class PrescriptionItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private Medication medication;
    private String dosage;
    private String frequency;
    private String duration;
    private String instructions;
    private int prescribedQty;
    private int dispensedQty;

    public PrescriptionItem(Medication medication, String dosage, String frequency, String duration,
                            String instructions, int prescribedQty) {
        this.medication = medication;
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
}
