
package com.careflow.service;

import com.careflow.model.*;
import com.careflow.repository.Repository;
import com.careflow.pattern.decorator.*;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventPublisher;
import com.careflow.pattern.observer.EventType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BillingService {

    private final Repository<Invoice, String> invoiceRepo;
    private final Repository<Consultation, String> consultationRepo;
    private final HospitalEventPublisher eventPublisher;

    public BillingService(
            Repository<Invoice, String> invoiceRepo,
            Repository<Consultation, String> consultationRepo,
            HospitalEventPublisher eventPublisher) {

        if (invoiceRepo == null || consultationRepo == null || eventPublisher == null) {
            throw new IllegalArgumentException("Dependencies cannot be null");
        }

        this.invoiceRepo = invoiceRepo;
        this.consultationRepo = consultationRepo;
        this.eventPublisher = eventPublisher;
    }

    public Invoice generateInvoice(String consultationId, double discountAmount) {

        if (consultationId == null || consultationId.isBlank()) {
            throw new IllegalArgumentException("Consultation ID cannot be empty");
        }

        if (discountAmount < 0) {
            throw new IllegalArgumentException("Discount cannot be negative");
        }

        Consultation consultation = consultationRepo.findById(consultationId)
                .orElseThrow(() -> new IllegalArgumentException("Consultation not found"));

        BillableCharge charge = buildChargeChain(consultation, discountAmount);

        double subtotal = charge.calculateCost();
        List<InvoiceItem> items = charge.getLineItems();

        Invoice invoice = new Invoice(
                UUID.randomUUID().toString(),
                consultation.getPatientId(),
                consultationId,
                items,
                subtotal,
                discountAmount,
                Math.max(0, subtotal - discountAmount)
        );

        invoiceRepo.save(invoice);

        eventPublisher.notifyListeners(
                new HospitalEvent(
                        EventType.INVOICE_GENERATED,
                        "Invoice generated successfully",
                        invoice,
                        LocalDateTime.now()
                )
        );

        return invoice;
    }

    public Invoice recordPayment(
            String invoiceId,
            double amount,
            PaymentMethod method,
            String recordedBy) {

        if (invoiceId == null || invoiceId.isBlank()) {
            throw new IllegalArgumentException("Invoice ID cannot be empty");
        }

        if (method == null) {
            throw new IllegalArgumentException("Payment method cannot be null");
        }

        if (recordedBy == null || recordedBy.isBlank()) {
            throw new IllegalArgumentException("Recorded by cannot be empty");
        }

        Invoice invoice = invoiceRepo.findById(invoiceId)
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found"));

        Payment payment = new Payment(
                UUID.randomUUID().toString(),
                invoiceId,
                amount,
                method,
                LocalDateTime.now(),
                recordedBy
        );

        payment.validateAgainst(invoice.getRemainingBalance());

        invoice.addPayment(payment);
        invoice.updateStatus();
        invoiceRepo.save(invoice);

        eventPublisher.notifyListeners(
                new HospitalEvent(
                        EventType.PAYMENT_RECORDED,
                        "Payment recorded successfully",
                        payment,
                        LocalDateTime.now()
                )
        );

        if (invoice.getStatus() == InvoiceStatus.PAID) {
            eventPublisher.notifyListeners(
                    new HospitalEvent(
                            EventType.INVOICE_PAID,
                            "Invoice fully paid",
                            invoice,
                            LocalDateTime.now()
                    )
            );
        }

        return invoice;
    }

    public List<Invoice> getInvoicesByPatient(String patientId) {

        if (patientId == null || patientId.isBlank()) {
            throw new IllegalArgumentException("Patient ID cannot be empty");
        }

        List<Invoice> result = new ArrayList<>();

        for (Invoice invoice : invoiceRepo.findAll()) {
            if (patientId.equals(invoice.getPatientId())) {
                result.add(invoice);
            }
        }

        return result;
    }

    public List<Invoice> getUnpaidInvoices() {

        List<Invoice> result = new ArrayList<>();

        for (Invoice invoice : invoiceRepo.findAll()) {
            if (invoice.getStatus() != InvoiceStatus.PAID) {
                result.add(invoice);
            }
        }

        return result;
    }

    public List<Invoice> getAllInvoices() {
        return invoiceRepo.findAll();
    }

    public double calculateDailyRevenue(LocalDate date) {

        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }

        double revenue = 0;

        for (Invoice invoice : invoiceRepo.findAll()) {
            for (Payment payment : invoice.getPayments()) {
                if (payment.getPaidAt().toLocalDate().equals(date)) {
                    revenue += payment.getAmount();
                }
            }
        }

        return revenue;
    }

    private BillableCharge buildChargeChain(
            Consultation consultation,
            double discountAmount) {

        BillableCharge charge = new BaseConsultationCharge(
                consultation.getDoctorName(),
                consultation.getConsultationFee()
        );

        if (consultation.getTestRequests() != null
                && !consultation.getTestRequests().isEmpty()) {
            charge = new TestChargeDecorator(
                    charge,
                    consultation.getTestRequests()
            );
        }

        if (consultation.getPrescriptionItems() != null
                && !consultation.getPrescriptionItems().isEmpty()) {
            charge = new MedicationChargeDecorator(
                    charge,
                    consultation.getPrescriptionItems()
            );
        }

        if (discountAmount > 0) {
            charge = new DiscountChargeDecorator(
                    charge,
                    discountAmount,
                    "Applied discount"
            );
        }

        return charge;
    }
}
