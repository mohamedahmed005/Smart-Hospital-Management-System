package com.careflow.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.careflow.exception.DataPersistenceException;
import com.careflow.exception.ValidationException;
import com.careflow.model.Consultation;
import com.careflow.model.Invoice;
import com.careflow.model.InvoiceItem;
import com.careflow.model.InvoiceSnapshot;
import com.careflow.model.InvoiceStatus;
import com.careflow.model.Payment;
import com.careflow.model.PaymentMethod;
import com.careflow.pattern.decorator.BaseConsultationCharge;
import com.careflow.pattern.decorator.BillableCharge;
import com.careflow.pattern.decorator.DiscountChargeDecorator;
import com.careflow.pattern.decorator.TestChargeDecorator;
import com.careflow.pattern.observer.EventType;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventPublisher;
import com.careflow.repository.Repository;

public class BillingService {
    private static final double DEFAULT_CONSULTATION_FEE = 400.0;

    private final Repository<Invoice, String> invoiceRepo;
    private final Repository<Consultation, String> consultationRepo;
    private final HospitalEventPublisher eventPublisher;

    public BillingService(Repository<Invoice, String> invoiceRepo,
                          Repository<Consultation, String> consultationRepo,
                          HospitalEventPublisher eventPublisher) {
        if (invoiceRepo == null) {
            throw new IllegalArgumentException("Invoice repository cannot be null.");
        }
        if (consultationRepo == null) {
            throw new IllegalArgumentException("Consultation repository cannot be null.");
        }
        this.invoiceRepo = invoiceRepo;
        this.consultationRepo = consultationRepo;
        this.eventPublisher = eventPublisher;
    }

    public Invoice generateInvoice(String consultationId, double discountAmount) {
        if (consultationId == null || consultationId.isBlank()) {
            throw new ValidationException("consultationId", "Consultation ID cannot be empty.");
        }
        if (!Double.isFinite(discountAmount) || discountAmount < 0) {
            throw new ValidationException("discountAmount", "Discount amount cannot be negative.");
        }

        String trimmedId = consultationId.trim();
        Consultation consultation = consultationRepo.findById(trimmedId)
                .orElseThrow(() -> new ValidationException("consultationId",
                        "Consultation not found: " + trimmedId));

        BillableCharge baseChain = buildChargeChain(consultation, 0.0);
        double subtotal = baseChain.calculateCost();
        if (discountAmount > subtotal) {
            throw new ValidationException("discountAmount",
                    "Discount cannot exceed subtotal (" + subtotal + ").");
        }

        BillableCharge finalChain = buildChargeChain(consultation, discountAmount);
        List<InvoiceItem> items = finalChain.getLineItems();
        double totalAmount = finalChain.calculateCost();

        String invoiceId = "INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Invoice invoice = new Invoice(
                invoiceId,
                consultation.getPatientId(),
                trimmedId,
                items,
                subtotal,
                discountAmount,
                totalAmount
        );

        invoiceRepo.save(invoice);

        if (eventPublisher != null) {
            eventPublisher.notifyListeners(new HospitalEvent(
                    EventType.INVOICE_GENERATED,
                    "Generated invoice " + invoiceId + " for consultation " + trimmedId,
                    invoice
            ));
        }
        return invoice;
    }

    public Invoice recordPayment(String invoiceId, double amount, PaymentMethod method, String recordedBy) {
        if (invoiceId == null || invoiceId.isBlank()) {
            throw new ValidationException("invoiceId", "Invoice ID cannot be empty.");
        }
        if (method == null) {
            throw new ValidationException("method", "Payment method is required.");
        }

        String trimmedId = invoiceId.trim();
        Invoice invoice = invoiceRepo.findById(trimmedId)
                .orElseThrow(() -> new ValidationException("invoiceId",
                        "Invoice not found: " + trimmedId));

        String paymentId = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String actor = (recordedBy == null || recordedBy.isBlank()) ? "SYSTEM" : recordedBy;
        Payment payment = new Payment(paymentId, invoice.getInvoiceId(), amount, method, LocalDateTime.now(), actor);
        payment.validateAgainst(invoice.getRemainingBalance());

        InvoiceSnapshot snapshot = invoice.captureSnapshot();
        invoice.addPayment(payment);
        try {
            invoiceRepo.save(invoice);
        } catch (DataPersistenceException ex) {
            invoice.restoreFromSnapshot(snapshot);
            throw ex;
        }

        if (eventPublisher != null) {
            eventPublisher.notifyListeners(new HospitalEvent(
                    EventType.PAYMENT_RECORDED,
                    String.format("Recorded payment of EGP %.2f (%s) for invoice %s", amount, method, trimmedId),
                    invoice
            ));
        }
        return invoice;
    }

    public List<Invoice> getInvoicesByPatient(String patientId) {
        List<Invoice> result = new ArrayList<>();
        if (patientId == null || patientId.isBlank()) {
            return result;
        }
        for (Invoice inv : invoiceRepo.findAll()) {
            if (inv != null && patientId.equals(inv.getPatientId())) {
                result.add(inv);
            }
        }
        return result;
    }

    public List<Invoice> getUnpaidInvoices() {
        List<Invoice> result = new ArrayList<>();
        for (Invoice inv : invoiceRepo.findAll()) {
            if (inv != null && inv.getStatus() != InvoiceStatus.PAID) {
                result.add(inv);
            }
        }
        return result;
    }

    private BillableCharge buildChargeChain(Consultation consultation, double discountAmount) {
        BillableCharge charge = new BaseConsultationCharge(
                consultation.getDoctorId(),
                DEFAULT_CONSULTATION_FEE
        );
        if (consultation.getTestRequests() != null && !consultation.getTestRequests().isEmpty()) {
            charge = new TestChargeDecorator(charge, consultation.getTestRequests());
        }
        if (discountAmount > 0) {
            charge = new DiscountChargeDecorator(charge, discountAmount, "Discount");
        }
        return charge;
    }

    public List<Invoice> getAllInvoices() {
        return invoiceRepo.findAll();
    }

    public double calculateDailyRevenue(LocalDate date) {
        LocalDate targetDate = date != null ? date : LocalDate.now();
        double total = 0.0;
        List<Invoice> invoices = invoiceRepo.findAll();
        if (invoices != null) {
            for (Invoice invoice : invoices) {
                if (invoice == null) continue;
                for (Payment payment : invoice.getPayments()) {
                    if (payment != null && payment.getPaidAt() != null
                            && targetDate.equals(payment.getPaidAt().toLocalDate())) {
                        total += payment.getAmount();
                    }
                }
            }
        }
        return total;
    }
}