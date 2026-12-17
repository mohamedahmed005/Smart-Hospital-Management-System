
package com.careflow.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Payment implements Serializable{

    private static final long serialVersionUID = 1L;

    private String paymentId;
    private String invoiceId;
    private double amount;
    private PaymentMethod method;
    private LocalDateTime paidAt;
    private String recordedBy;

    public Payment(String paymentId, String invoiceId, double amount,
                   PaymentMethod method, LocalDateTime paidAt,
                   String recordedBy) {

        if (paymentId == null || paymentId.isBlank()
                || invoiceId == null || invoiceId.isBlank()
                || amount <= 0
                || method == null
                || paidAt == null
                || recordedBy == null || recordedBy.isBlank()) {

            throw new IllegalArgumentException("Invalid payment information");
        }
        this.paymentId = paymentId;
        this.invoiceId = invoiceId;
        this.amount = amount;
        this.method = method;
        this.paidAt = paidAt;
        this.recordedBy = recordedBy;
    }

    public String getPaymentId(){
        return paymentId;
    }
    public String getInvoiceId(){
        return invoiceId;
    }
    public double getAmount(){
        return amount;
    }
    public PaymentMethod getMethod(){
        return method;
    }
    public LocalDateTime getPaidAt(){
        return paidAt;
    }
    public String getRecordedBy(){
        return recordedBy;
    }
}
