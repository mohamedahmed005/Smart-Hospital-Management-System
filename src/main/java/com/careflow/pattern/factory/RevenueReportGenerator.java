package com.careflow.pattern.factory;

import com.careflow.model.Invoice;
import com.careflow.repository.Repository;
import java.time.LocalDate;

public class RevenueReportGenerator extends ReportGenerator {
    private final Repository<Invoice, String> invoiceRepo;
    private final LocalDate startDate;
    private final LocalDate endDate;

    public RevenueReportGenerator(Repository<Invoice, String> invoiceRepo, LocalDate startDate, LocalDate endDate) {
        this.invoiceRepo = invoiceRepo;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    @Override
    protected Report createReport() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
