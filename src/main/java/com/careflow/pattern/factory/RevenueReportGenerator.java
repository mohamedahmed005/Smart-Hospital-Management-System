package com.careflow.pattern.factory;

import java.time.LocalDate;
import java.util.List;

import com.careflow.model.Invoice;
import com.careflow.model.Payment;
import com.careflow.repository.Repository;

public class RevenueReportGenerator extends ReportGenerator {
    private final Repository<Invoice, String> invoiceRepo;
    private final LocalDate startDate;
    private final LocalDate endDate;

    public RevenueReportGenerator(Repository<Invoice, String> invoiceRepo, LocalDate startDate, LocalDate endDate) {
        if (invoiceRepo == null) {
            throw new IllegalArgumentException("Invoice repository cannot be null.");
        }
        this.invoiceRepo = invoiceRepo;
        this.startDate = startDate;
        this.endDate = endDate;
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }
    }

    @Override
    protected Report createReport() {
        List<Invoice> invoices = invoiceRepo.findAll();
        double totalBilled = 0.0;
        double totalCollected = 0.0;
        double unpaidBalance = 0.0;

        if (invoices != null) {
            for (Invoice inv : invoices) {
                if (inv == null) continue;
                totalBilled += inv.getTotalAmount();
                unpaidBalance += Math.max(0.0, inv.getRemainingBalance());

                if (startDate == null && endDate == null) {
                    totalCollected += inv.getPaidAmount();
                } else {
                    for (Payment p : inv.getPayments()) {
                        if (p == null || p.getPaidAt() == null) continue;
                        LocalDate paidDate = p.getPaidAt().toLocalDate();
                        boolean afterStart = startDate == null || !paidDate.isBefore(startDate);
                        boolean beforeEnd = endDate == null || !paidDate.isAfter(endDate);
                        if (afterStart && beforeEnd) {
                            totalCollected += p.getAmount();
                        }
                    }
                }
            }
        }

        return new RevenueReport(totalBilled, totalCollected, unpaidBalance);
    }
}