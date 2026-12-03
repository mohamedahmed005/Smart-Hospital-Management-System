package com.careflow.pattern.factory;

import java.time.LocalDateTime;
import java.util.List;

public class RevenueReport implements Report {
    private final double totalBilled;
    private final double totalCollected;
    private final double unpaidBalance;
    private final LocalDateTime generatedAt;

    public RevenueReport(double totalBilled, double totalCollected, double unpaidBalance) {
        this.totalBilled = totalBilled;
        this.totalCollected = totalCollected;
        this.unpaidBalance = unpaidBalance;
        this.generatedAt = LocalDateTime.now();
    }

    @Override
    public String getTitle() {
        return "Revenue Report";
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
