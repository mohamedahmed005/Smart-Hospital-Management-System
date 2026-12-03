package com.careflow.pattern.factory;

import com.careflow.model.Medication;
import com.careflow.repository.Repository;

public class InventoryReportGenerator extends ReportGenerator {
    private final Repository<Medication, String> medicationRepo;

    public InventoryReportGenerator(Repository<Medication, String> medicationRepo) {
        this.medicationRepo = medicationRepo;
    }

    @Override
    protected Report createReport() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
