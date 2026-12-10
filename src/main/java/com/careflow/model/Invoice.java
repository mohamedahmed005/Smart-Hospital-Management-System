package com.careflow.model;

import java.io.*;
import java.util.*;

public class Invoice implements Serializable {
    private static final long serialVersionUID = 1L;

    private String invoiceId;
    private String patientId;
    private String consultationId;
    private List<InvoiceItem> items;
    private double subtotal;
    private double discountAmount;
    private double totalAmount;
    private double paidAmount;
    private InvoiceStatus status;
    private List<Payment> payments;

    public Invoice(String invoiceId, String patientId, String consultationId, List<InvoiceItem> items,
                   double subtotal, double discountAmount, double totalAmount) {
        this.invoiceId = invoiceId;
        this.patientId = patientId;
        this.consultationId = consultationId;
        this.items = items != null ? items : new ArrayList<>();
        this.subtotal = subtotal;
        this.discountAmount = discountAmount;
        this.totalAmount = totalAmount;
        this.paidAmount = 0.0;
        this.status = InvoiceStatus.UNPAID;
        this.payments = new ArrayList<>();
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public void addPayment(Payment payment) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public double getRemainingBalance() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void updateStatus() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public InvoiceSnapshot captureSnapshot() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void restoreFromSnapshot(InvoiceSnapshot snapshot) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public String getPatientId() {
        return patientId;
    }

    public String getConsultationId() {
        return consultationId;
    }
}
