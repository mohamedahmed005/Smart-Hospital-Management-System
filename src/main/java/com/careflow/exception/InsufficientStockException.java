package com.careflow.exception;

public class InsufficientStockException extends HospitalException {
    private final String medicationName;
    private final int requestedQty;
    private final int availableStock;

    public InsufficientStockException(String medicationName, int requestedQty, int availableStock) {
        super("INSUFFICIENT_STOCK", "Requested " + requestedQty + " of " + medicationName + " but only " + availableStock + " available.");
        this.medicationName = medicationName;
        this.requestedQty = requestedQty;
        this.availableStock = availableStock;
    }

    public String getMedicationName() {
        return medicationName;
    }

    public int getRequestedQty() {
        return requestedQty;
    }

    public int getAvailableStock() {
        return availableStock;
    }
}
