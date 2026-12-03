package com.careflow.repository;

import com.careflow.model.Invoice;
import com.careflow.model.InvoiceStatus;
import java.nio.file.Path;
import java.util.List;

public class InvoiceRepository extends FileRepository<Invoice, String> {
    public InvoiceRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String extractId(Invoice entity) {
        return entity.getInvoiceId();
    }

    public List<Invoice> findByPatientId(String patientId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Invoice> findByStatus(InvoiceStatus status) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
