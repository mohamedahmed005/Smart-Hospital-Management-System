package com.careflow;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.careflow.model.DispenseRecord;
import com.careflow.model.Medication;
import com.careflow.model.Prescription;
import com.careflow.model.PrescriptionItem;
import com.careflow.model.PrescriptionStatus;
import com.careflow.pattern.observer.DefaultEventPublisher;
import com.careflow.repository.Repository;
import com.careflow.service.PharmacyService;

public class PharmacyStockTest {

    public static void main(String[] args) {
        PharmacyStockTest test = new PharmacyStockTest();
        test.testNormalOperations();
        test.testInvalidOperations();
        test.testBoundaryConditions();
        System.out.println("All PharmacyStockTest cases passed!");
    }

    public void testNormalOperations() {
        InMemoryRepo<Medication> medRepo = new InMemoryRepo<>(Medication::getMedicationId);
        InMemoryRepo<Prescription> rxRepo = new InMemoryRepo<>(Prescription::getPrescriptionId);
        PharmacyService service = new PharmacyService(medRepo, rxRepo, new DefaultEventPublisher());

        Medication med = new Medication("MED-101", "Paracetamol 500mg", "Analgesic", 50, 10, 15.0);
        service.addMedication(med);
        service.restockMedication("MED-101", 20);
        assertEquals(70, medRepo.findById("MED-101").orElseThrow().getStockQuantity(), "Stock after restock");

        Prescription rx = new Prescription("RX-101", "CONS-101", "P-101", "D-101");
        rx.addItem(new PrescriptionItem("MED-101", "500mg", "3x daily", "5 days", "After meals", 15));
        rxRepo.save(rx);

        List<DispenseRecord> records = service.dispensePrescription("RX-101", "PHARM-01");
        assertEquals(1, records.size(), "Dispense records count");
        assertEquals(55, medRepo.findById("MED-101").orElseThrow().getStockQuantity(), "Stock after dispense");
        assertEquals(PrescriptionStatus.DISPENSED, rxRepo.findById("RX-101").orElseThrow().getStatus(), "Prescription status");
        assertEquals(1, service.getDispenseHistory().size(), "Dispense history size");
    }

    public void testInvalidOperations() {
        InMemoryRepo<Medication> medRepo = new InMemoryRepo<>(Medication::getMedicationId);
        InMemoryRepo<Prescription> rxRepo = new InMemoryRepo<>(Prescription::getPrescriptionId);
        PharmacyService service = new PharmacyService(medRepo, rxRepo, new DefaultEventPublisher());

        Medication med = new Medication("MED-201", "Amoxicillin 500mg", "Antibiotic", 30, 5, 45.0);
        service.addMedication(med);

        // 1. Duplicate medication ID
        assertThrows(IllegalArgumentException.class, () -> service.addMedication(med), "Duplicate medication");

        // 2. Negative restock quantity
        assertThrows(IllegalArgumentException.class, () -> service.restockMedication("MED-201", -5), "Negative restock");

        // 3. Dispensing a rejected prescription
        Prescription rx = new Prescription("RX-201", "CONS-201", "P-201", "D-201");
        rx.addItem(new PrescriptionItem("MED-201", "500mg", "2x daily", "7 days", "", 14));
        rxRepo.save(rx);

        service.rejectPrescription("RX-201", "Patient allergic to penicillin");
        assertEquals(PrescriptionStatus.REJECTED, rxRepo.findById("RX-201").orElseThrow().getStatus(), "Rejected status");
        assertThrows(IllegalStateException.class, () -> service.dispensePrescription("RX-201", "PHARM-01"), "Dispense rejected Rx");
    }

    public void testBoundaryConditions() {
        InMemoryRepo<Medication> medRepo = new InMemoryRepo<>(Medication::getMedicationId);
        InMemoryRepo<Prescription> rxRepo = new InMemoryRepo<>(Prescription::getPrescriptionId);
        PharmacyService service = new PharmacyService(medRepo, rxRepo, new DefaultEventPublisher());

        // Stock (6) is less than prescribed quantity (10) -> partial dispense
        Medication med = new Medication("MED-301", "Ibuprofen 400mg", "NSAID", 6, 5, 20.0);
        service.addMedication(med);

        Prescription rx = new Prescription("RX-301", "CONS-301", "P-301", "D-301");
        rx.addItem(new PrescriptionItem("MED-301", "400mg", "2x daily", "5 days", "", 10));
        rxRepo.save(rx);

        List<DispenseRecord> firstBatch = service.dispensePrescription("RX-301", "PHARM-01");
        assertEquals(1, firstBatch.size(), "First partial dispense record");
        assertEquals(6, firstBatch.get(0).getQuantityDispensed(), "First batch qty");
        assertEquals(0, medRepo.findById("MED-301").orElseThrow().getStockQuantity(), "Stock hits zero");
        assertEquals(PrescriptionStatus.PARTIALLY_DISPENSED, rxRepo.findById("RX-301").orElseThrow().getStatus(), "Partially dispensed status");
        assertEquals(1, service.getLowStockMedications().size(), "Low/out-of-stock alert count");

        // Restock exact remaining quantity (4) and dispense remaining
        service.restockMedication("MED-301", 4);
        List<DispenseRecord> secondBatch = service.dispenseRemaining("RX-301", "PHARM-01");
        assertEquals(1, secondBatch.size(), "Second dispense record");
        assertEquals(4, secondBatch.get(0).getQuantityDispensed(), "Remaining qty dispensed");
        assertEquals(PrescriptionStatus.DISPENSED, rxRepo.findById("RX-301").orElseThrow().getStatus(), "Fully dispensed status");
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " -> expected: " + expected + ", actual: " + actual);
        }
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) {
                return;
            }
            throw new AssertionError(message + " -> expected " + expectedType.getSimpleName() + " but got " + t);
        }
        throw new AssertionError(message + " -> expected " + expectedType.getSimpleName() + " to be thrown");
    }

    private static class InMemoryRepo<T> implements Repository<T, String> {
        private final Map<String, T> store = new LinkedHashMap<>();
        private final java.util.function.Function<T, String> idExtractor;

        InMemoryRepo(java.util.function.Function<T, String> idExtractor) {
            this.idExtractor = idExtractor;
        }

        @Override
        public void save(T entity) {
            store.put(idExtractor.apply(entity), entity);
        }

        @Override
        public Optional<T> findById(String id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public List<T> findAll() {
            return new ArrayList<>(store.values());
        }

        @Override
        public void deleteById(String id) {
            store.remove(id);
        }

        @Override
        public boolean existsById(String id) {
            return store.containsKey(id);
        }
    }
}