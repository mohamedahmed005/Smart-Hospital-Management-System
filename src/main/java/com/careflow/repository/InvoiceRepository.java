package com.careflow.repository;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.careflow.model.Invoice;
import com.careflow.model.InvoiceStatus;

public class InvoiceRepository extends FileRepository<Invoice, String> {
    public InvoiceRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String extractId(Invoice entity) {
        return entity.getInvoiceId();
    }

    public List<Invoice> findByPatientId(String patientId) {
        List<Invoice> result = new ArrayList<>();
        if (patientId == null || patientId.isBlank()) {
            return result;
        }
        for (Invoice invoice : findAll()) {
            if (invoice != null && patientId.equals(invoice.getPatientId())) {
                result.add(invoice);
            }
        }
        return result;
    }

    public List<Invoice> findByStatus(InvoiceStatus status) {
        List<Invoice> result = new ArrayList<>();
        if (status == null) {
            return result;
        }
        for (Invoice invoice : findAll()) {
            if (invoice != null && invoice.getStatus() == status) {
                result.add(invoice);
            }
        }
        return result;
    }
}