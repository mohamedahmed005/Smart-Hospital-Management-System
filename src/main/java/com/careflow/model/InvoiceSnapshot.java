
package com.careflow.model;

import java.util.ArrayList;
import java.util.List;

public class InvoiceSnapshot {

    private final double paidAmount;
    private final InvoiceStatus status;
    private final List<Payment> paymentsCopy;

    public InvoiceSnapshot(double paidAmount, InvoiceStatus status,
                           List<Payment> paymentsCopy) {

        if (paidAmount < 0 || status == null || paymentsCopy == null) {
            throw new IllegalArgumentException("Invalid invoice snapshot information");
        }

        this.paidAmount = paidAmount;
        this.status = status;
        this.paymentsCopy = new ArrayList<>(paymentsCopy);
    }

    public double getPaidAmount(){
        return paidAmount;
    }

    public InvoiceStatus getStatus(){
        return status;
    }

    public List<Payment> getPaymentsCopy() {
        return new ArrayList<>(paymentsCopy);
    }
}
