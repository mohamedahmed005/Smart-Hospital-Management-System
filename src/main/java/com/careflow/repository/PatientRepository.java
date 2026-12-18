package com.careflow.repository;

import com.careflow.model.Patient;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PatientRepository extends FileRepository<Patient, String> {
    public PatientRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String extractId(Patient entity) {
        return entity.getId();
    }

public Optional<Patient> findByPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return Optional.empty();
        }
        String cleanedPhone = phone.trim().replaceAll("[\\s-]", "");
        for (Patient patient : findAll()) {
            if (patient.getPhone() != null && patient.getPhone().equals(cleanedPhone)) {
                return Optional.of(patient);
            }
        }
        return Optional.empty();
    }
       
    

    public List<Patient> searchByKeyword(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        List<Patient> result = new ArrayList<>();
        for (Patient patient : findAll()) {
             if (patient.matchesSearch(query)) {
                 result.add(patient);
        }
        }
        return result;
    }
}