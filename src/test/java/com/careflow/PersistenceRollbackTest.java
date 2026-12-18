package com.careflow;

import com.careflow.exception.DataPersistenceException;
import com.careflow.model.Patient;
import com.careflow.repository.PatientRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class PersistenceRollbackTest {

    public static void main(String[] args) throws IOException {
        PersistenceRollbackTest test = new PersistenceRollbackTest();
        test.testNormalOperations();
        test.testInvalidOperations();
        test.testBoundaryConditions();
        System.out.println("All PersistenceRollbackTest cases passed!");
    }

    public void testNormalOperations() throws IOException {
        Path tempDir = Files.createTempDirectory("careflow-normal-");
        Path filePath = tempDir.resolve("patients.json");
        PatientRepository repo = new PatientRepository(filePath);

        Patient patient = new Patient(
                "P-001",
                "Ahmed Ali",
                "01000000001",
                "Cairo, Egypt",
                LocalDate.of(1995, 5, 10),
                "01000000099"
        );
        repo.save(patient);

        Optional<Patient> found = repo.findById("P-001");
        assertEquals(true, found.isPresent(), "Patient should be found after save");
        assertEquals("Ahmed Ali", found.get().getFullName(), "Patient full name");

        PatientRepository reloadedRepo = new PatientRepository(filePath);
        Optional<Patient> reloaded = reloadedRepo.findById("P-001");
        assertEquals(true, reloaded.isPresent(), "Patient should persist after reload");
        assertEquals("01000000001", reloaded.get().getPhone(), "Patient phone after reload");

        repo.deleteById("P-001");
        assertEquals(false, repo.findById("P-001").isPresent(), "Patient should be removed after delete");

        PatientRepository afterDeleteRepo = new PatientRepository(filePath);
        assertEquals(true, afterDeleteRepo.findAll().isEmpty(), "Repository should be empty after delete and reload");
    }

    public void testInvalidOperations() throws IOException {
        Path tempDir = Files.createTempDirectory("careflow-invalid-");

        Path corruptedFile = tempDir.resolve("corrupted_patients.json");
        Files.writeString(corruptedFile, "{ invalid json content !!!");
        assertThrows(DataPersistenceException.class,
                () -> new PatientRepository(corruptedFile),
                "Corrupted JSON should throw DataPersistenceException");

        Path validFile = tempDir.resolve("valid_patients.json");
        PatientRepository repo = new PatientRepository(validFile);

        assertThrows(Exception.class,
                () -> repo.save(null),
                "Saving null entity should fail");

        assertEquals(false, repo.findById(null).isPresent(), "findById(null) should return empty");

        Path lockedDir = tempDir.resolve("readonly_dir");
        Files.createDirectories(lockedDir);
        PatientRepository failingRepo = new PatientRepository(lockedDir);

        Patient p = new Patient(
                "P-002",
                "Sara Hassan",
                "01000000002",
                "Giza, Egypt",
                LocalDate.of(1998, 8, 20),
                "01000000088"
        );
        assertThrows(DataPersistenceException.class,
                () -> failingRepo.save(p),
                "Saving to an unwritable path should throw DataPersistenceException");
        assertEquals(false, failingRepo.findById("P-002").isPresent(),
                "Failed save should roll back in-memory cache");
    }

    public void testBoundaryConditions() throws IOException {
        Path tempDir = Files.createTempDirectory("careflow-boundary-");
        Path filePath = tempDir.resolve("boundary_patients.json");
        PatientRepository repo = new PatientRepository(filePath);

        List<Patient> initial = repo.findAll();
        assertEquals(true, initial != null && initial.isEmpty(), "New repository should start empty");

        assertEquals(false, repo.findById("NON-EXISTENT").isPresent(), "Unknown ID should return empty");
        repo.deleteById("NON-EXISTENT");

        Patient original = new Patient(
                "P-100",
                "Mona Adel",
                "01111111111",
                "Alexandria, Egypt",
                LocalDate.of(1990, 1, 15),
                "01111111199"
        );
        repo.save(original);

        Patient updated = new Patient(
                "P-100",
                "Mona Adel Updated",
                "01222222222",
                "Mansoura, Egypt",
                LocalDate.of(1990, 1, 15),
                "01222222299"
        );
        repo.save(updated);

        assertEquals(1, repo.findAll().size(), "Updating existing ID should not create duplicates");
        assertEquals("Mona Adel Updated", repo.findById("P-100").get().getFullName(), "Updated name");
        assertEquals(false, repo.findById("").isPresent(), "Empty ID should return empty");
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
}