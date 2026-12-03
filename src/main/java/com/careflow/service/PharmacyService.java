package com.careflow.service;

import com.careflow.model.DispenseRecord;
import com.careflow.model.Medication;
import com.careflow.model.Prescription;
import com.careflow.pattern.observer.HospitalEventPublisher;
import com.careflow.repository.Repository;
import java.util.ArrayList;
import java.util.List;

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
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Medication> searchMedications(String query) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Medication> getLowStockMedications() {
        throw new UnsupportedOperationException("Not implemented yet.");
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
