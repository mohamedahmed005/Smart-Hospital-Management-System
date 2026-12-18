
package com.careflow.repository;

import com.careflow.model.Medication;
import com.careflow.model.StockStatus;

import java.util.List;
import java.util.Optional;

public class MedicationRepository extends FileRepository<Medication, String> {

    @Override
    protected String extractId(Medication entity) {
        return entity.getMedicationId();
    }

    public Optional<Medication> findByName(String name) {
        return findAll().stream()
                .filter(medication ->
                        medication.getName().equalsIgnoreCase(name))
                .findFirst();
    }
    public List<Medication> findLowStock() {
        return findAll().stream()
                .filter(medication ->
                        medication.getStockStatus() == StockStatus.LOW_STOCK
                        || medication.getStockStatus() == StockStatus.OUT_OF_STOCK)
                .toList();
    }
    
    public List<Medication> searchByKeyword(String query) {
        return findAll().stream()
                .filter(medication ->
                        medication.getName().toLowerCase()
                                .contains(query.toLowerCase()))
                .toList();
    }
}

