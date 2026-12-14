package com.careflow.pattern.factory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DailyOperationsReport implements Report {
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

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
        double completionRate = totalVisits > 0 ? (completedCount * 100.0) / totalVisits : 0.0;
        return String.format(Locale.US,
                "%s%nGenerated At: %s%n----------------------------------------%n"
                        + "Total Visits:       %d%n"
                        + "Completed Visits:   %d (%.1f%%)%n"
                        + "Cancelled / NoShow: %d%n"
                        + "Avg Wait Time:      %.1f min%n",
                getTitle(),
                generatedAt.format(TS_FMT),
                totalVisits,
                completedCount,
                completionRate,
                cancelledCount,
                avgWaitMinutes);
    }

    @Override
    public List<String[]> exportSummaryRows() {
        double completionRate = totalVisits > 0 ? (completedCount * 100.0) / totalVisits : 0.0;
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Metric", "Value"});
        rows.add(new String[]{"Total Visits", String.valueOf(totalVisits)});
        rows.add(new String[]{"Completed Visits", String.valueOf(completedCount)});
        rows.add(new String[]{"Cancelled / No-Show", String.valueOf(cancelledCount)});
        rows.add(new String[]{"Completion Rate", String.format(Locale.US, "%.1f%%", completionRate)});
        rows.add(new String[]{"Average Wait Time", String.format(Locale.US, "%.1f min", avgWaitMinutes)});
        return rows;
    }

    public int getTotalVisits() {
        return totalVisits;
    }

    public int getCompletedCount() {
        return completedCount;
    }

    public int getCancelledCount() {
        return cancelledCount;
    }

    public double getAvgWaitMinutes() {
        return avgWaitMinutes;
    }
}