package com.careflow.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;

    private String paymentId;
    private String invoiceId;
    private double amount;
    private PaymentMethod method;
    private LocalDateTime paidAt;
    private String recordedBy;

    public Payment(String paymentId, String invoiceId, double amount, PaymentMethod method,
                   LocalDateTime paidAt, String recordedBy) {
        this.paymentId = paymentId;
        this.invoiceId = invoiceId;
        this.amount = amount;
        this.method = method;
        this.paidAt = paidAt;
        this.recordedBy = recordedBy;
    }

    public void validateAgainst(double remainingBalance) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
