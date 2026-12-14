package com.careflow.repository;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import com.careflow.model.Medication;
import com.careflow.model.StockStatus;

public class MedicationRepository extends FileRepository<Medication, String> {
    public MedicationRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String extractId(Medication entity) {
        return entity.getMedicationId();
    }

    public Optional<Medication> findByName(String name) {
        if (name == null || name.isBlank()) {
            return Optional.empty();
        }
        String target = name.trim().toLowerCase(Locale.ROOT);
        for (Medication med : findAll()) {
            if (med != null && med.getName() != null
                    && med.getName().trim().toLowerCase(Locale.ROOT).equals(target)) {
                return Optional.of(med);
            }
        }
        return Optional.empty();
    }

    public List<Medication> findLowStock() {
        List<Medication> result = new ArrayList<>();
        for (Medication med : findAll()) {
            if (med != null && med.getStockStatus() != StockStatus.IN_STOCK) {
                result.add(med);
            }
        }
        return result;
    }

    public List<Medication> searchByKeyword(String query) {
        List<Medication> result = new ArrayList<>();
        if (query == null || query.isBlank()) {
            return new ArrayList<>(findAll());
        }
        String q = query.trim().toLowerCase(Locale.ROOT);
        for (Medication med : findAll()) {
            if (med == null) {
                continue;
            }
            String name = med.getName() != null ? med.getName().toLowerCase(Locale.ROOT) : "";
            String category = med.getCategory() != null ? med.getCategory().toLowerCase(Locale.ROOT) : "";
            String id = med.getMedicationId() != null ? med.getMedicationId().toLowerCase(Locale.ROOT) : "";
            if (name.contains(q) || category.contains(q) || id.contains(q)) {
                result.add(med);
            }
        }
        return result;
    }
}