
package com.careflow.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Invoice implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String invoiceId;
    private final String patientId;
    private final String consultationId;
    private final List<InvoiceItem> items;
    private final double subtotal;
    private final double discountAmount;
    private final double totalAmount;
    private double paidAmount;
    private InvoiceStatus status;
    private List<Payment> payments;

    private static final double EPSILON = 0.000001;

    public Invoice(
            String invoiceId,
            String patientId,
            String consultationId,
            List<InvoiceItem> items,
            double subtotal,
            double discountAmount,
            double totalAmount) {

        this.invoiceId = invoiceId;
        this.patientId = patientId;
        this.consultationId = consultationId;

        this.items = items != null
                ? new ArrayList<>(items)
                : new ArrayList<>();

        this.subtotal = subtotal;
        this.discountAmount = discountAmount;
        this.totalAmount = totalAmount;

        this.paidAmount = 0.0;
        this.status = InvoiceStatus.UNPAID;
        this.payments = new ArrayList<>();
    }

    // Adds a payment to this invoice.
    public void addPayment(Payment payment) {

        // 1. Check that payment is not null.
        if (payment == null) {
            throw new IllegalArgumentException(
                    "Payment cannot be null."
            );
        }

        // 2. Make sure the payment belongs to this invoice.
        if (!invoiceId.equals(payment.getInvoiceId())) {
            throw new IllegalArgumentException(
                    "Payment does not belong to this invoice."
            );
        }

        // 3. Calculate the remaining balance.
        double remainingBalance = getRemainingBalance();

        // 4. Validate the payment before changing invoice data.
        payment.validateAgainst(remainingBalance);

        // 5. Add payment and update the paid amount.
        payments.add(payment);
        paidAmount += payment.getAmount();

        // 6. Update invoice status.
        updateStatus();
    }

    // Returns the amount that has not been paid yet.
    public double getRemainingBalance() {

        double remainingBalance = totalAmount - paidAmount;

        // Avoid returning a tiny negative value due to double precision.
        if (remainingBalance < 0 &&
                Math.abs(remainingBalance) < EPSILON) {
            return 0.0;
        }

        return remainingBalance;
    }

    // Updates invoice status according to the paid amount.
    public void updateStatus() {
    if (paidAmount + EPSILON >= totalAmount) {
        status = InvoiceStatus.PAID;
    } else if (paidAmount <= EPSILON) {
        status = InvoiceStatus.UNPAID;
    } else {
        status = InvoiceStatus.PARTIALLY_PAID;
    }
}

    // Creates a snapshot of the current payment state.
    public InvoiceSnapshot captureSnapshot() {

        return new InvoiceSnapshot(
                paidAmount,
                status,
                new ArrayList<>(payments)
        );
    }

    // Restores the payment state from a previous snapshot.
    public void restoreFromSnapshot(InvoiceSnapshot snapshot) {

        if (snapshot == null) {
            throw new IllegalArgumentException(
                    "Snapshot cannot be null."
            );
        }

        // Restore paid amount.
        this.paidAmount = snapshot.getPaidAmount();

        // Restore invoice status.
        this.status = snapshot.getStatus();

        // Restore payment history.
        this.payments = new ArrayList<>(
                snapshot.getPaymentsCopy()
        );
    }

    // Getters

    public String getInvoiceId() {
        return invoiceId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getConsultationId() {
        return consultationId;
    }

    public List<InvoiceItem> getItems() {
        return new ArrayList<>(items);
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public double getPaidAmount() {
        return paidAmount;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public List<Payment> getPayments() {
        return new ArrayList<>(payments);
    }
}
