package com.careflow.pattern.factory;

import com.careflow.model.Medication;
import java.time.LocalDateTime;
import java.util.List;

public class InventoryReport implements Report {
    private final List<Medication> lowStockItems;
    private final List<Medication> outOfStockItems;
    private final LocalDateTime generatedAt;

    public InventoryReport(List<Medication> lowStockItems, List<Medication> outOfStockItems) {
        this.lowStockItems = lowStockItems;
        this.outOfStockItems = outOfStockItems;
        this.generatedAt = LocalDateTime.now();
    }

    @Override
    public String getTitle() {
        return "Pharmacy Inventory Report";
    }

    @Override
    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    @Override
    public String generateContent() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public List<String[]> exportSummaryRows() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
