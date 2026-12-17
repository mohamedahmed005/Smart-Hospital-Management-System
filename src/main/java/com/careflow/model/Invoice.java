
package com.careflow.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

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

    public Invoice(String invoiceId, String patientId,
                   String consultationId, List<InvoiceItem> items,
                   double discountAmount) {

        if (invoiceId == null || invoiceId.isBlank()
                || patientId == null || patientId.isBlank()
                || consultationId == null || consultationId.isBlank()
                || items == null || items.isEmpty()
                || discountAmount < 0) {

            throw new IllegalArgumentException(
                    "Invalid invoice information."
            );
        }

        this.invoiceId = invoiceId;
        this.patientId = patientId;
        this.consultationId = consultationId;
        this.items = new ArrayList<>(items);
        this.payments = new ArrayList<>();

        this.subtotal = 0;

        for (InvoiceItem item : this.items) {

            if (item == null) {
                throw new IllegalArgumentException(
                        "Invoice item cannot be null."
                );
            }

            subtotal += item.getLineTotal();
        }

        if (discountAmount > subtotal) {
            throw new IllegalArgumentException(
                    "Discount cannot exceed subtotal."
            );
        }

        this.discountAmount = discountAmount;
        this.totalAmount = subtotal - discountAmount;
        this.paidAmount = 0;
        this.status = InvoiceStatus.UNPAID;
    }

    public void addPayment(Payment payment){

        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null");
        }
        if (!invoiceId.equals(payment.getInvoiceId())) {
            throw new IllegalArgumentException("Payment belongs to another invoice");
        }
        if (payment.getAmount() > getRemainingBalance()) {
            throw new InvalidPaymentException(
                    payment.getAmount(),
                    getRemainingBalance(),
                    "Payment exceeds remaining balance");
        }

        payments.add(payment);
        paidAmount += payment.getAmount();

        updateStatus();
    }

    public double getRemainingBalance(){
        return totalAmount -paidAmount;
    }

    public void updateStatus() {

        if (paidAmount == 0) {
            status = InvoiceStatus.UNPAID;
        }
        else if (paidAmount < totalAmount) {
            status = InvoiceStatus.PARTIALLY_PAID;
        }
        else {
            status = InvoiceStatus.PAID;
        }
    }

    public InvoiceSnapshot captureSnapshot() {

        return new InvoiceSnapshot(
                paidAmount,
                status,
                new ArrayList<>(payments)
        );
    }

    public void restoreFromSnapshot(InvoiceSnapshot snapshot) {

        if (snapshot == null) {
            throw new IllegalArgumentException(
                    "Snapshot cannot be null."
            );
        }

        this.paidAmount = snapshot.getPaidAmount();
        this.status = snapshot.getStatus();
        this.payments = new ArrayList<>(
                snapshot.getPaymentsCopy()
        );
    }
}
