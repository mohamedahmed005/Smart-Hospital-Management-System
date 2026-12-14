package com.careflow.model;

import java.io.Serializable;

public class Medication implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String medicationId;
    private String name;
    private String category;
    private int stockQuantity;
    private int reorderLevel;
    private double unitPrice;

    public Medication(String medicationId, String name, String category,
                      int stockQuantity, int reorderLevel, double unitPrice) {
        if (medicationId == null || medicationId.isBlank()) {
            throw new IllegalArgumentException("Medication ID cannot be blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Medication name cannot be blank.");
        }
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }
        if (reorderLevel < 0) {
            throw new IllegalArgumentException("Reorder level cannot be negative.");
        }
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative.");
        }
        this.medicationId = medicationId;
        this.name = name;
        this.category = category == null ? "" : category;
        this.stockQuantity = stockQuantity;
        this.reorderLevel = reorderLevel;
        this.unitPrice = unitPrice;
    }

    public String getMedicationId() {
        return medicationId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Medication name cannot be blank.");
        }
        this.name = name;
    }

    public void setCategory(String category) {
        this.category = category == null ? "" : category;
    }

    public void setReorderLevel(int reorderLevel) {
        if (reorderLevel < 0) {
            throw new IllegalArgumentException("Reorder level cannot be negative.");
        }
        this.reorderLevel = reorderLevel;
    }

    public void setUnitPrice(double unitPrice) {
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative.");
        }
        this.unitPrice = unitPrice;
    }

    public boolean hasSufficientStock(int qty) {
        return qty > 0 && stockQuantity >= qty;
    }

    public void deductStock(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity to deduct must be positive.");
        }
        if (qty > stockQuantity) {
            throw new IllegalStateException(
                    "Insufficient stock for " + name + " (available: " + stockQuantity + ", requested: " + qty + ").");
        }
        stockQuantity -= qty;
    }

    public void restock(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Restock quantity must be positive.");
        }
        stockQuantity += qty;
    }

    public StockStatus getStockStatus() {
        if (stockQuantity <= 0) {
            return StockStatus.OUT_OF_STOCK;
        }
        if (stockQuantity <= reorderLevel) {
            return StockStatus.LOW_STOCK;
        }
        return StockStatus.IN_STOCK;
    }

    @Override
    public String toString() {
        return name + " (" + stockQuantity + " in stock)";
    }
}