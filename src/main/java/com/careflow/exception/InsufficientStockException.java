
package com.careflow.exception;

public class InsufficientStockException extends HospitalException {

    private String medicationName;
    private int requestedQty;
    private int availableStock;

    public InsufficientStockException(String medicationName,
                                      int requestedQty,
                                      int availableStock){

        super(
            "INSUFFICIENT_STOCK",
            "Insufficient stock for " + medicationName
            + ". Requested: " + requestedQty
            + ", Available: " + availableStock
        );
        this.medicationName = medicationName;
        this.requestedQty = requestedQty;
        this.availableStock = availableStock;
    }

    public String getMedicationName(){
        return medicationName;
    }
    public int getRequestedQty(){
        return requestedQty;
    }
    public int getAvailableStock(){
        return availableStock;
    }
}

