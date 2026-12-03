package com.careflow.gui;

import com.careflow.pattern.facade.IHospitalFacade;
import com.careflow.pattern.factory.Report;
import java.time.LocalDate;
import javax.swing.JPanel;

public class ReportsPanel extends JPanel {
    private final IHospitalFacade facade;
    private LocalDate startDate;
    private LocalDate endDate;

    public ReportsPanel(IHospitalFacade facade) {
        this.facade = facade;
        this.startDate = LocalDate.now().minusDays(7);
        this.endDate = LocalDate.now();
    }

    public void onGenerateDailyOperationsReport(LocalDate date) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onGenerateRevenueReport(LocalDate start, LocalDate end) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onGenerateInventoryReport() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void renderReportOutput(Report report) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onFilterAndSort(String criteria) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
