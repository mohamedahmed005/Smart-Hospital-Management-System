package com.careflow.model;

import java.io.Serializable;

public class Medication implements Serializable {
    private static final long serialVersionUID = 1L;

    private String medicationId;
    private String name;
    private String category;
    private int stockQuantity;
    private int reorderLevel;
    private double unitPrice;

    public Medication(String medicationId, String name, String category, int stockQuantity, int reorderLevel, double unitPrice) {
        this.medicationId = medicationId;
        this.name = name;
        this.category = category;
        this.stockQuantity = stockQuantity;
        this.reorderLevel = reorderLevel;
        this.unitPrice = unitPrice;
    }

    public String getMedicationId() {
        return medicationId;
    }

    public boolean hasSufficientStock(int qty) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void deductStock(int qty) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void restock(int qty) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public StockStatus getStockStatus() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
