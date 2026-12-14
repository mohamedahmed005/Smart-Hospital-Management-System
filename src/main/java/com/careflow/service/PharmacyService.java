package com.careflow.service;

import java.util.ArrayList;
import java.util.List;

import com.careflow.model.DispenseRecord;
import com.careflow.model.Medication;
import com.careflow.model.Prescription;
import com.careflow.model.StockStatus;
import com.careflow.pattern.observer.HospitalEventPublisher;
import com.careflow.repository.Repository;

public class PharmacyService {
    private final Repository<Medication, String> medicationRepo;
    private final Repository<Prescription, String> prescriptionRepo;
    private final List<DispenseRecord> dispenseRecords;
    private final HospitalEventPublisher eventPublisher;

    public PharmacyService(Repository<Medication, String> medicationRepo,
                           Repository<Prescription, String> prescriptionRepo,
                           HospitalEventPublisher eventPublisher) {
        this.medicationRepo = medicationRepo;
        this.prescriptionRepo = prescriptionRepo;
        this.dispenseRecords = new ArrayList<>();
        this.eventPublisher = eventPublisher;
    }

    public Medication addMedication(Medication med) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public synchronized void restockMedication(String medicationId, int qty) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Medication> getAllMedications() {
        return medicationRepo.findAll();
    }

    public List<Medication> searchMedications(String query) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Medication> getLowStockMedications() {
        List<Medication> result = new ArrayList<>();
        List<Medication> all = medicationRepo.findAll();
        if (all != null) {
            for (Medication med : all) {
                if (med != null && med.getStockStatus() != StockStatus.IN_STOCK) {
                    result.add(med);
                }
            }
        }
        return result;
    }

    public List<Prescription> getPendingPrescriptions() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public synchronized List<DispenseRecord> dispensePrescription(String prescriptionId, String pharmacistId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public synchronized List<DispenseRecord> dispenseRemaining(String prescriptionId, String pharmacistId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void rejectPrescription(String prescriptionId, String reason) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<DispenseRecord> getDispenseHistory() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
