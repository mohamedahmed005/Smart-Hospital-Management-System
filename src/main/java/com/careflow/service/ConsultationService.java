package com.careflow.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.careflow.model.Appointment;
import com.careflow.model.Consultation;
import com.careflow.model.Patient;
import com.careflow.model.Prescription;
import com.careflow.model.PrescriptionItem;
import com.careflow.model.TestRequest;
import com.careflow.model.VitalSigns;
import com.careflow.pattern.builder.ConsultationBuilder;
import com.careflow.pattern.observer.EventType;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventPublisher;
import com.careflow.repository.ConsultationRepository;
import com.careflow.repository.Repository;

public class ConsultationService {
    private final Repository<Consultation, String> consultationRepo;
    private final Repository<Appointment, String> appointmentRepo;
    private final Repository<Patient, String> patientRepo;
    private final Repository<Prescription, String> prescriptionRepo;
    private final HospitalEventPublisher eventPublisher;

    public ConsultationService(Repository<Consultation, String> consultationRepo,
                               Repository<Appointment, String> appointmentRepo,
                               Repository<Patient, String> patientRepo,
                               Repository<Prescription, String> prescriptionRepo,
                               HospitalEventPublisher eventPublisher) {
        this.consultationRepo = consultationRepo;
        this.appointmentRepo = appointmentRepo;
        this.patientRepo = patientRepo;
        this.prescriptionRepo = prescriptionRepo;
        this.eventPublisher = eventPublisher;
    }

    public Appointment startConsultation(String appointmentId) {
        if (appointmentId == null || appointmentId.isBlank()) {
            throw new IllegalArgumentException("Appointment ID must not be empty.");
        }
        Appointment appointment = appointmentRepo.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found: " + appointmentId));

        appointment.startConsultation();
        appointmentRepo.save(appointment);
        return appointment;
    }

    public Consultation completeConsultation(String appointmentId, VitalSigns vitals, String symptoms,
                                             String diagnosis, String notes, List<TestRequest> tests,
                                             List<PrescriptionItem> rxItems) {
        if (appointmentId == null || appointmentId.isBlank()) {
            throw new IllegalArgumentException("Appointment ID must not be empty.");
        }
        Appointment appointment = appointmentRepo.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found: " + appointmentId));

        Patient patient = patientRepo.findById(appointment.getPatientId())
                .orElseThrow(() -> new IllegalArgumentException("Patient not found: " + appointment.getPatientId()));

        ConsultationBuilder builder = new ConsultationBuilder()
                .forAppointment(appointment)
                .withVitals(vitals)
                .withSymptoms(symptoms)
                .withDiagnosis(diagnosis)
                .withClinicalNotes(notes);

        if (tests != null) {
            for (TestRequest test : tests) {
                if (test != null) {
                    builder.addTestRequest(test);
                }
            }
        }

        Prescription prescription = null;
        if (rxItems != null && !rxItems.isEmpty()) {
            String rxId = "RX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            prescription = new Prescription(rxId, null, appointment.getPatientId(), appointment.getDoctorId());
            for (PrescriptionItem item : rxItems) {
                if (item != null) {
                    prescription.addItem(item);
                }
            }
            builder.withPrescription(prescription);
        }

        Consultation consultation = builder.build();   // validates vitals, diagnosis, tests

        // Change the state FIRST: if the appointment is not IN_PROGRESS this throws
        // and nothing has been saved yet (no half-saved consultation).
        appointment.complete();

        consultationRepo.save(consultation);

        if (prescription != null) {
            prescriptionRepo.save(prescription);
        }

        if (patient.getMedicalRecord() != null) {
            patient.getMedicalRecord().addConsultation(consultation);
            patientRepo.save(patient);
        }

        appointmentRepo.save(appointment);

        if (eventPublisher != null) {
            eventPublisher.notifyListeners(new HospitalEvent(
                    EventType.CONSULTATION_COMPLETED,
                    "Completed consultation " + consultation.getConsultationId(),
                    consultation
            ));
        }

        return consultation;
    }

    public List<Consultation> getPatientConsultations(String patientId) {
        if (consultationRepo instanceof ConsultationRepository repo) {
            return repo.findByPatientId(patientId);
        }
        List<Consultation> result = new ArrayList<>();
        if (patientId == null || patientId.isBlank()) {
            return result;
        }
        for (Consultation c : consultationRepo.findAll()) {
            if (c != null && patientId.equals(c.getPatientId())) {
                result.add(c);
            }
        }
        return result;
    }

    public Optional<Consultation> getConsultationByAppointment(String appointmentId) {
        if (consultationRepo instanceof ConsultationRepository repo) {
            return repo.findByAppointmentId(appointmentId);
        }
        if (appointmentId == null || appointmentId.isBlank()) {
            return Optional.empty();
        }
        for (Consultation c : consultationRepo.findAll()) {
            if (c != null && appointmentId.equals(c.getAppointmentId())) {
                return Optional.of(c);
            }
        }
        return Optional.empty();
    }
}