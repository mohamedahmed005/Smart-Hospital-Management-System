
package com.careflow.model;

import java.io.Serializable;

public class InvoiceItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private String description;
    private int quantity;
    private double unitPrice;

    public InvoiceItem(String description, int quantity, double unitPrice) {

        if (description == null || description.isBlank()
                || quantity <= 0 || unitPrice < 0){

            throw new IllegalArgumentException("Invalid invoice item information");
        }
        this.description = description;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }
    public double getLineTotal() {
        return quantity *unitPrice;
    }
}
