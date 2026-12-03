package com.careflow.pattern.factory;

import java.time.LocalDateTime;
import java.util.List;

public class DailyOperationsReport implements Report {
    private final int totalVisits;
    private final int completedCount;
    private final int cancelledCount;
    private final double avgWaitMinutes;
    private final LocalDateTime generatedAt;

    public DailyOperationsReport(int totalVisits, int completedCount, int cancelledCount, double avgWaitMinutes) {
        this.totalVisits = totalVisits;
        this.completedCount = completedCount;
        this.cancelledCount = cancelledCount;
        this.avgWaitMinutes = avgWaitMinutes;
        this.generatedAt = LocalDateTime.now();
    }

    @Override
    public String getTitle() {
        return "Daily Operations Report";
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
