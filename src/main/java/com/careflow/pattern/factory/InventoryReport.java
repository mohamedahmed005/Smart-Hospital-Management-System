package com.careflow.pattern.factory;

import com.careflow.model.Medication;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class InventoryReport implements Report {
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final List<Medication> lowStockItems;
    private final List<Medication> outOfStockItems;
    private final LocalDateTime generatedAt;

    public InventoryReport(List<Medication> lowStockItems, List<Medication> outOfStockItems) {
        this.lowStockItems = lowStockItems != null ? new ArrayList<>(lowStockItems) : new ArrayList<>();
        this.outOfStockItems = outOfStockItems != null ? new ArrayList<>(outOfStockItems) : new ArrayList<>();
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
        StringBuilder sb = new StringBuilder();
        sb.append(getTitle()).append("\n");
        sb.append("Generated At: ").append(generatedAt.format(TS_FMT)).append("\n");
        sb.append("--------------------------------------------------\n");
        sb.append(String.format(Locale.US, "Out of Stock Items: %d%n", outOfStockItems.size()));
        sb.append(String.format(Locale.US, "Low Stock Items:    %d%n", lowStockItems.size()));

        if (!outOfStockItems.isEmpty()) {
            sb.append("\nOut of Stock:\n");
            for (Medication med : outOfStockItems) {
                if (med == null) continue;
                sb.append(String.format(Locale.US, "  - %s (%s) — 0 in stock (min %d)%n",
                        med.getName(), med.getMedicationId(), med.getReorderLevel()));
            }
        }

        if (!lowStockItems.isEmpty()) {
            sb.append("\nLow Stock:\n");
            for (Medication med : lowStockItems) {
                if (med == null) continue;
                sb.append(String.format(Locale.US, "  - %s (%s) — %d in stock (min %d)%n",
                        med.getName(), med.getMedicationId(), med.getStockQuantity(), med.getReorderLevel()));
            }
        }

        if (outOfStockItems.isEmpty() && lowStockItems.isEmpty()) {
            sb.append("\nAll medications are adequately stocked.\n");
        }
        return sb.toString();
    }

    @Override
    public List<String[]> exportSummaryRows() {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Status", "Medication", "ID", "Stock", "Reorder Level"});
        for (Medication med : outOfStockItems) {
            if (med == null) continue;
            rows.add(new String[]{
                    "OUT_OF_STOCK",
                    med.getName(),
                    med.getMedicationId(),
                    String.valueOf(med.getStockQuantity()),
                    String.valueOf(med.getReorderLevel())
            });
        }
        for (Medication med : lowStockItems) {
            if (med == null) continue;
            rows.add(new String[]{
                    "LOW_STOCK",
                    med.getName(),
                    med.getMedicationId(),
                    String.valueOf(med.getStockQuantity()),
                    String.valueOf(med.getReorderLevel())
            });
        }
        return rows;
    }

    public List<Medication> getLowStockItems() {
        return Collections.unmodifiableList(lowStockItems);
    }

    public List<Medication> getOutOfStockItems() {
        return Collections.unmodifiableList(outOfStockItems);
    }
}