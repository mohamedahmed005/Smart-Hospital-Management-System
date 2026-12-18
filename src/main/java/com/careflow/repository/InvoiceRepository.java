
package com.careflow.repository;

import com.careflow.model.Invoice;
import com.careflow.model.InvoiceStatus;

import java.util.List;

public class InvoiceRepository
        extends FileRepository<Invoice, String> {

    @Override
    protected String extractId(Invoice entity) {
        return entity.getInvoiceId();
    }

    public List<Invoice> findByPatientId(String patientId) {
        return findAll().stream()
                .filter(invoice ->
                        invoice.getPatientId().equals(patientId))
                .toList();
    }

    public List<Invoice> findByStatus(InvoiceStatus status) {
        return findAll().stream()
                .filter(invoice -> invoice.getStatus() == status)
                .toList();
    }
}
