package com.careflow.service;

import com.careflow.model.DispenseRecord;
import com.careflow.model.Medication;
import com.careflow.model.Prescription;
import com.careflow.model.PrescriptionItem;
import com.careflow.model.PrescriptionStatus;
import com.careflow.model.StockStatus;
import com.careflow.pattern.observer.EventType;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventPublisher;
import com.careflow.repository.Repository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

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
        if (med == null || med.getMedicationId() == null || med.getMedicationId().isBlank()) {
            throw new IllegalArgumentException("Medication and its ID must not be null or blank.");
        }
        if (medicationRepo.findById(med.getMedicationId()).isPresent()) {
            throw new IllegalArgumentException("Medication already exists: " + med.getMedicationId());
        }
        medicationRepo.save(med);
        return med;
    }

    public synchronized void restockMedication(String medicationId, int qty) {
        if (medicationId == null || medicationId.isBlank()) {
            throw new IllegalArgumentException("Medication ID must not be empty.");
        }
        Medication med = medicationRepo.findById(medicationId)
                .orElseThrow(() -> new IllegalArgumentException("Medication not found: " + medicationId));
        med.restock(qty);
        medicationRepo.save(med);
    }

    public List<Medication> getAllMedications() {
        return medicationRepo.findAll();
    }

    public List<Medication> searchMedications(String query) {
        List<Medication> all = medicationRepo.findAll();
        if (query == null || query.isBlank()) {
            return new ArrayList<>(all);
        }
        String needle = query.trim().toLowerCase(Locale.ROOT);
        List<Medication> matches = new ArrayList<>();
        for (Medication med : all) {
            if (med == null) continue;
            boolean matchId = med.getMedicationId() != null && med.getMedicationId().toLowerCase(Locale.ROOT).contains(needle);
            boolean matchName = med.getName() != null && med.getName().toLowerCase(Locale.ROOT).contains(needle);
            if (matchId || matchName) {
                matches.add(med);
            }
        }
        return matches;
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
        List<Prescription> pending = new ArrayList<>();
        for (Prescription rx : prescriptionRepo.findAll()) {
            if (rx != null && (rx.getStatus() == PrescriptionStatus.PENDING
                    || rx.getStatus() == PrescriptionStatus.PARTIALLY_DISPENSED)) {
                pending.add(rx);
            }
        }
        return pending;
    }

    public synchronized List<DispenseRecord> dispensePrescription(String prescriptionId, String pharmacistId) {
        return dispenseInternal(prescriptionId, pharmacistId);
    }

    public synchronized List<DispenseRecord> dispenseRemaining(String prescriptionId, String pharmacistId) {
        return dispenseInternal(prescriptionId, pharmacistId);
    }

    private List<DispenseRecord> dispenseInternal(String prescriptionId, String pharmacistId) {
        if (prescriptionId == null || prescriptionId.isBlank()) {
            throw new IllegalArgumentException("Prescription ID must not be empty.");
        }
        Prescription rx = prescriptionRepo.findById(prescriptionId)
                .orElseThrow(() -> new IllegalArgumentException("Prescription not found: " + prescriptionId));

        if (rx.getStatus() == PrescriptionStatus.REJECTED) {
            throw new IllegalStateException("Cannot dispense a rejected prescription.");
        }
        if (rx.isFullyDispensed()) {
            throw new IllegalStateException("Prescription is already fully dispensed.");
        }

        List<DispenseRecord> createdRecords = new ArrayList<>();
        for (PrescriptionItem item : rx.getItems()) {
            if (item == null || item.getRemainingQty() <= 0) {
                continue;
            }
            Medication med = medicationRepo.findById(item.getMedicationId())
                    .orElseThrow(() -> new IllegalArgumentException("Medication not found: " + item.getMedicationId()));

            int available = med.getStockQuantity();
            int toDispense = Math.min(item.getRemainingQty(), available);
            if (toDispense <= 0) {
                continue;
            }

            med.deductStock(toDispense);
            medicationRepo.save(med);
            item.recordDispensed(toDispense);

            String dispenseId = "DSP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            DispenseRecord record = new DispenseRecord(
                    dispenseId,
                    rx.getPrescriptionId(),
                    pharmacistId,
                    med.getMedicationId(),
                    toDispense,
                    LocalDateTime.now()
            );
            dispenseRecords.add(record);
            createdRecords.add(record);

            if (eventPublisher != null && med.getStockStatus() != StockStatus.IN_STOCK) {
                eventPublisher.notifyListeners(new HospitalEvent(
                        EventType.LOW_STOCK_ALERT,
                        "Low stock for " + med.getName() + " (" + med.getStockQuantity() + " left)",
                        med
                ));
            }
        }

        rx.updateFulfillmentStatus();
        prescriptionRepo.save(rx);

        if (eventPublisher != null && !createdRecords.isEmpty()) {
            eventPublisher.notifyListeners(new HospitalEvent(
                    EventType.PRESCRIPTION_DISPENSED,
                    "Dispensed " + createdRecords.size() + " item(s) for " + rx.getPrescriptionId(),
                    rx
            ));
        }

        return createdRecords;
    }

    public void rejectPrescription(String prescriptionId, String reason) {
        if (prescriptionId == null || prescriptionId.isBlank()) {
            throw new IllegalArgumentException("Prescription ID must not be empty.");
        }
        Prescription rx = prescriptionRepo.findById(prescriptionId)
                .orElseThrow(() -> new IllegalArgumentException("Prescription not found: " + prescriptionId));
        rx.reject(reason);
        prescriptionRepo.save(rx);
    }

    public List<DispenseRecord> getDispenseHistory() {
        return Collections.unmodifiableList(new ArrayList<>(dispenseRecords));
    }
}