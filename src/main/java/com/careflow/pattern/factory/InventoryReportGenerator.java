package com.careflow.pattern.factory;

import java.util.ArrayList;
import java.util.List;

import com.careflow.model.Medication;
import com.careflow.model.StockStatus;
import com.careflow.repository.Repository;

public class InventoryReportGenerator extends ReportGenerator {
    private final Repository<Medication, String> medicationRepo;

    public InventoryReportGenerator(Repository<Medication, String> medicationRepo) {
        if (medicationRepo == null) {
            throw new IllegalArgumentException("Medication repository cannot be null.");
        }
        this.medicationRepo = medicationRepo;
    }

    @Override
    protected Report createReport() {
        List<Medication> lowStockItems = new ArrayList<>();
        List<Medication> outOfStockItems = new ArrayList<>();

        List<Medication> medications = medicationRepo.findAll();
        if (medications != null) {
            for (Medication med : medications) {
                if (med == null) continue;
                StockStatus status = med.getStockStatus();
                if (status == StockStatus.OUT_OF_STOCK) {
                    outOfStockItems.add(med);
                } else if (status == StockStatus.LOW_STOCK) {
                    lowStockItems.add(med);
                }
            }
        }

        return new InventoryReport(lowStockItems, outOfStockItems);
    }
}