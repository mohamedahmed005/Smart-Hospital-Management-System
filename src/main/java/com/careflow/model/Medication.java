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

    public Medication(String medicationId, String name,
                      String category, int stockQuantity,
                      int reorderLevel, double unitPrice){

        if (medicationId == null || medicationId.isBlank()
                || name == null || name.isBlank()
                || category == null || category.isBlank()
                || stockQuantity < 0
                || reorderLevel < 0
                || unitPrice < 0) {

            throw new IllegalArgumentException("Invalid medication information");
        }

        this.medicationId = medicationId;
        this.name = name;
        this.category = category;
        this.stockQuantity = stockQuantity;
        this.reorderLevel = reorderLevel;
        this.unitPrice = unitPrice;
    }

    public boolean hasSufficientStock(int qty) {

        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        return stockQuantity >=qty;
    }

    public void deductStock(int qty){

        if (qty <= 0){
            throw new IllegalArgumentException("Quantity must be positive");
        }

        if (!hasSufficientStock(qty)){
            throw new IllegalStateException("Insufficient medication stock");
        }
        stockQuantity -=qty;
    }

    public void restock(int qty) {

        if (qty <= 0){
            throw new IllegalArgumentException("Restock quantity must be positive");
        }
        stockQuantity +=qty;
    }


    public StockStatus getStockStatus(){

        if (stockQuantity == 0) {
            return StockStatus.OUT_OF_STOCK;
        }
        if (stockQuantity <= reorderLevel) {
            return StockStatus.LOW_STOCK;
        }
        return StockStatus.IN_STOCK;
    }
}