package com.careflow.service;

import com.careflow.model.Consultation;
import com.careflow.model.Invoice;
import com.careflow.model.PaymentMethod;
import com.careflow.pattern.decorator.BillableCharge;
import com.careflow.pattern.observer.HospitalEventPublisher;
import com.careflow.repository.Repository;
import java.time.LocalDate;
import java.util.List;

public class BillingService {
    private final Repository<Invoice, String> invoiceRepo;
    private final Repository<Consultation, String> consultationRepo;
    private final HospitalEventPublisher eventPublisher;

    public BillingService(Repository<Invoice, String> invoiceRepo,
                          Repository<Consultation, String> consultationRepo,
                          HospitalEventPublisher eventPublisher) {
        this.invoiceRepo = invoiceRepo;
        this.consultationRepo = consultationRepo;
        this.eventPublisher = eventPublisher;
    }

    public Invoice generateInvoice(String consultationId, double discountAmount) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public Invoice recordPayment(String invoiceId, double amount, PaymentMethod method, String recordedBy) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Invoice> getInvoicesByPatient(String patientId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Invoice> getUnpaidInvoices() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Invoice> getAllInvoices() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public double calculateDailyRevenue(LocalDate date) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    private BillableCharge buildChargeChain(Consultation consultation, double discountAmount) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
