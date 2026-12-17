
package com.careflow.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Payment implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String paymentId;
    private final String invoiceId;
    private final double amount;
    private final PaymentMethod method;
    private LocalDateTime paidAt;
    private final String recordedBy;
    

    // Constructor
    public Payment(
            String paymentId,
            String invoiceId,
            double amount,
            PaymentMethod method,
            LocalDateTime paidAt,
            String recordedBy) {

        this.paymentId = paymentId;
        this.invoiceId = invoiceId;
        this.amount = amount;
        this.method = method;
        this.paidAt = paidAt;
        this.recordedBy = recordedBy;
    }

    // Getters
    public String getPaymentId() {
        return paymentId;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public String getRecordedBy() {
        return recordedBy;
    }

    // Validate payment before adding it to an invoice
    public void validateAgainst(double remainingBalance) {

        if (amount <= 0 || !Double.isFinite(amount)) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero."
            );
        }

        if (remainingBalance <= 0) {
            throw new IllegalArgumentException(
                    "This invoice has already been fully paid."
            );
        }

        if (amount > remainingBalance) {
            throw new IllegalArgumentException(
                    "Payment amount cannot exceed the remaining balance."
            );
        }
    }

}
