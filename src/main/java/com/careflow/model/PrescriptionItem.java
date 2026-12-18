package com.careflow.model;
import java.io.Serializable;

public class PrescriptionItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private String medicationId;
    private String dosage;
    private String frequency;
    private String duration;
    private String instructions;
    private int prescribedQty;
    private int dispensedQty;
    private double unitPrice;

    public PrescriptionItem(String medicationId, String dosage,
                            String frequency, String duration,
                            String instructions, int prescribedQty,
                            double unitPrice) {

        if (medicationId == null || medicationId.isBlank()
                || dosage == null || dosage.isBlank()
                || frequency == null || frequency.isBlank()
                || duration == null || duration.isBlank()
                || prescribedQty <= 0 || unitPrice < 0){

            throw new IllegalArgumentException("Invalid prescription item information");
        }

        this.medicationId = medicationId;
        this.dosage = dosage;
        this.frequency = frequency;
        this.duration = duration;
        this.instructions = instructions;
        this.prescribedQty = prescribedQty;
        this.dispensedQty = 0;
        this.unitPrice = unitPrice;
    }

    public int getRemainingQty(){
        return prescribedQty -dispensedQty;
    }


    public void recordDispensed(int qty){

        if (qty <= 0) {
            throw new IllegalArgumentException("Dispensed quantity must be positive.");
        }
        if (qty > getRemainingQty()){
            throw new IllegalArgumentException("Dispensed quantity exceeds remaining quantity");
        }
        dispensedQty +=qty;
    }

    public double getDispensedCost(){
        return dispensedQty *unitPrice;
    }
}