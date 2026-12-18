
package com.careflow.service;

import com.careflow.model.Medication;
import com.careflow.model.Prescription;
import com.careflow.model.PrescriptionItem;
import com.careflow.model.DispenseRecord;
import com.careflow.model.PrescriptionStatus;
import com.careflow.model.StockStatus;

import com.careflow.repository.Repository;
import com.careflow.exception.InsufficientStockException;

import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventPublisher;
import com.careflow.pattern.observer.EventType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PharmacyService {

    private Repository<Medication, String> medicationRepo;
    private Repository<Prescription, String> prescriptionRepo;
    private List<DispenseRecord> dispenseRecords;
    private HospitalEventPublisher eventPublisher;

    public PharmacyService(
            Repository<Medication, String> medicationRepo,
            Repository<Prescription, String> prescriptionRepo,
            HospitalEventPublisher eventPublisher) {

        if (medicationRepo == null || prescriptionRepo == null
                || eventPublisher == null) {
            throw new IllegalArgumentException(
                    "Service dependencies cannot be null.");
        }

        this.medicationRepo = medicationRepo;
        this.prescriptionRepo = prescriptionRepo;
        this.eventPublisher = eventPublisher;
        this.dispenseRecords = new ArrayList<>();
    }

    public Medication addMedication(Medication med) {

        if (med == null) {
            throw new IllegalArgumentException(
                    "Medication cannot be null.");
        }

        medicationRepo.save(med);
        publishLowStockAlert(med);

        return med;
    }

    public void restockMedication(String medicationId, int qty) {

        if (medicationId == null || medicationId.isBlank() || qty <= 0) {
            throw new IllegalArgumentException(
                    "Invalid medication ID or quantity.");
        }

        Medication medication = medicationRepo.findById(medicationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Medication not found: " + medicationId));

        medication.restock(qty);
        medicationRepo.save(medication);

        publishLowStockAlert(medication);
    }

    public List<Medication> getAllMedications() {
        return new ArrayList<>(medicationRepo.findAll());
    }

    public List<Medication> searchMedications(String query) {

        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException(
                    "Search query cannot be empty.");
        }

        String keyword = query.trim().toLowerCase();
        List<Medication> result = new ArrayList<>();

        for (Medication med : medicationRepo.findAll()) {
            if (med.getName().toLowerCase().contains(keyword)) {
                result.add(med);
            }
        }

        return result;
    }

    public List<Medication> getLowStockMedications() {

        List<Medication> result = new ArrayList<>();

        for (Medication med : medicationRepo.findAll()) {
            if (med.getStockStatus() == StockStatus.LOW_STOCK
                    || med.getStockStatus() == StockStatus.OUT_OF_STOCK) {
                result.add(med);
            }
        }

        return result;
    }

    public List<Prescription> getPendingPrescriptions() {

        List<Prescription> result = new ArrayList<>();

        for (Prescription prescription : prescriptionRepo.findAll()) {
            if (prescription.getStatus() == PrescriptionStatus.PENDING) {
                result.add(prescription);
            }
        }

        return result;
    }

    public List<DispenseRecord> dispensePrescription(
            String prescriptionId, String pharmacistId) {

        Prescription prescription = findPrescription(prescriptionId);
        validatePharmacistId(pharmacistId);

        if (prescription.getStatus() != PrescriptionStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending prescriptions can be dispensed initially.");
        }

        return dispenseItems(prescription, pharmacistId);
    }

    public List<DispenseRecord> dispenseRemaining(
            String prescriptionId, String pharmacistId) {

        Prescription prescription = findPrescription(prescriptionId);
        validatePharmacistId(pharmacistId);

        if (prescription.getStatus()
                != PrescriptionStatus.PARTIALLY_DISPENSED) {
            throw new IllegalStateException(
                    "Prescription has no remaining partial dispensing.");
        }

        return dispenseItems(prescription, pharmacistId);
    }

    private List<DispenseRecord> dispenseItems(
            Prescription prescription, String pharmacistId) {

        List<PrescriptionItem> pendingItems = new ArrayList<>();

        // Check all required stock before changing anything.
        for (PrescriptionItem item : prescription.getItems()) {

            int remainingQty = item.getRemainingQty();

            if (remainingQty <= 0) {
                continue;
            }

            Medication medication = medicationRepo.findById(
                    item.getMedicationId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Medication not found: " + item.getMedicationId()));

            if (!medication.hasSufficientStock(remainingQty)) {
                throw new InsufficientStockException(
                        medication.getName(),
                        remainingQty,
                        medication.getStockQuantity());
            }

            pendingItems.add(item);
        }

        if (pendingItems.isEmpty()) {
            throw new IllegalStateException(
                    "Prescription has no remaining items to dispense.");
        }

        List<DispenseRecord> newRecords = new ArrayList<>();

        for (PrescriptionItem item : pendingItems) {

            int qty = item.getRemainingQty();

            Medication medication = medicationRepo.findById(
                    item.getMedicationId()).orElseThrow();

            medication.deductStock(qty);
            medicationRepo.save(medication);

            item.recordDispensed(qty);

            DispenseRecord record = new DispenseRecord(
                    UUID.randomUUID().toString(),
                    prescription.getPrescriptionId(),
                    pharmacistId,
                    item.getMedicationId(),
                    qty,
                    LocalDateTime.now()
            );

            newRecords.add(record);
            dispenseRecords.add(record);

            publishLowStockAlert(medication);
        }

        prescription.updateFulfillmentStatus();
        prescriptionRepo.save(prescription);

        EventType eventType =
                prescription.getStatus() == PrescriptionStatus.DISPENSED
                ? EventType.PRESCRIPTION_DISPENSED
                : EventType.PRESCRIPTION_PARTIALLY_DISPENSED;

        publishEvent(
                eventType,
                "Prescription dispensing updated.",
                prescription
        );

        return newRecords;
    }

    public void rejectPrescription(String prescriptionId, String reason) {

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException(
                    "Rejection reason cannot be empty.");
        }

        Prescription prescription = findPrescription(prescriptionId);

        prescription.reject(reason);
        prescriptionRepo.save(prescription);

        publishEvent(
                EventType.PRESCRIPTION_REJECTED,
                "Prescription rejected: " + reason,
                prescription
        );
    }

    public List<DispenseRecord> getDispenseHistory() {
        return new ArrayList<>(dispenseRecords);
    }

    private Prescription findPrescription(String prescriptionId) {

        if (prescriptionId == null || prescriptionId.isBlank()) {
            throw new IllegalArgumentException(
                    "Prescription ID cannot be empty.");
        }

        return prescriptionRepo.findById(prescriptionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Prescription not found: " + prescriptionId));
    }

    private void validatePharmacistId(String pharmacistId) {

        if (pharmacistId == null || pharmacistId.isBlank()) {
            throw new IllegalArgumentException(
                    "Pharmacist ID cannot be empty.");
        }
    }

    private void publishLowStockAlert(Medication medication) {

        if (medication.getStockStatus() == StockStatus.LOW_STOCK
                || medication.getStockStatus() == StockStatus.OUT_OF_STOCK) {

            publishEvent(
                    EventType.LOW_STOCK_ALERT,
                    "Low stock alert: " + medication.getName(),
                    medication
            );
        }
    }

    private void publishEvent(
            EventType type, String message, Object payload) {

        HospitalEvent event = new HospitalEvent(
                type, message, payload, LocalDateTime.now());

        eventPublisher.notifyListeners(event);
    }
}
