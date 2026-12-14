package com.careflow.pattern.factory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RevenueReport implements Report {
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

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
        double collectionRate = totalBilled > 0 ? (totalCollected / totalBilled) * 100.0 : 0.0;
        return String.format(Locale.US,
                "%s%nGenerated At: %s%n----------------------------------------%n"
                        + "Total Billed:    EGP %,.2f%n"
                        + "Total Collected: EGP %,.2f%n"
                        + "Unpaid Balance:  EGP %,.2f%n"
                        + "Collection Rate: %.1f%%%n",
                getTitle(),
                generatedAt.format(TS_FMT),
                totalBilled,
                totalCollected,
                unpaidBalance,
                collectionRate);
    }

    @Override
    public List<String[]> exportSummaryRows() {
        double collectionRate = totalBilled > 0 ? (totalCollected / totalBilled) * 100.0 : 0.0;
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Metric", "Value"});
        rows.add(new String[]{"Total Billed", String.format(Locale.US, "EGP %,.2f", totalBilled)});
        rows.add(new String[]{"Total Collected", String.format(Locale.US, "EGP %,.2f", totalCollected)});
        rows.add(new String[]{"Unpaid Balance", String.format(Locale.US, "EGP %,.2f", unpaidBalance)});
        rows.add(new String[]{"Collection Rate", String.format(Locale.US, "%.1f%%", collectionRate)});
        return rows;
    }

    public double getTotalBilled() {
        return totalBilled;
    }

    public double getTotalCollected() {
        return totalCollected;
    }

    public double getUnpaidBalance() {
        return unpaidBalance;
    }
}