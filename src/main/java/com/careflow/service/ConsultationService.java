package com.careflow.service;

import com.careflow.exception.InvalidStateTransitionException;
import com.careflow.exception.ValidationException;
import com.careflow.model.Appointment;
import com.careflow.model.AppointmentStatus;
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
import com.careflow.repository.Repository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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
        Appointment appointment = findAppointment(appointmentId);
        appointment.startConsultation();
        appointmentRepo.save(appointment);
        eventPublisher.notifyListeners(new HospitalEvent(EventType.CONSULTATION_STARTED,
                "Consultation started for appointment " + appointmentId, appointment));
        return appointment;
    }

    public Consultation completeConsultation(String appointmentId, VitalSigns vitals, String symptoms,
                                             String diagnosis, String notes, List<TestRequest> tests,
                                             List<PrescriptionItem> rxItems) {
        Appointment appointment = findAppointment(appointmentId);
        if (appointment.getStatus() != AppointmentStatus.IN_PROGRESS) {
            throw new InvalidStateTransitionException(String.valueOf(appointment.getStatus()),
                    "complete consultation");
        }
        if (getConsultationByAppointment(appointmentId).isPresent()) {
            throw new ValidationException("appointmentId",
                    "A consultation already exists for appointment " + appointmentId + ".");
        }
        Patient patient = patientRepo.findById(appointment.getPatientId())
                .orElseThrow(() -> new ValidationException("patientId",
                        "Patient not found: " + appointment.getPatientId()));

        Prescription prescription = buildPrescription(appointment, rxItems);
        ConsultationBuilder builder = new ConsultationBuilder()
                .forAppointment(appointment)
                .withVitals(vitals)
                .withSymptoms(symptoms)
                .withDiagnosis(diagnosis);
        if (notes != null && !notes.isBlank()) {
            builder.withClinicalNotes(notes);
        }
        if (tests != null) {
            tests.forEach(builder::addTestRequest);
        }
        if (prescription != null) {
            builder.withPrescription(prescription);
        }
        Consultation consultation = builder.build();

        appointment.complete();
        if (prescription != null) {
            prescriptionRepo.save(prescription);
        }
        try {
            consultationRepo.save(consultation);
        } catch (RuntimeException e) {
            if (prescription != null) {
                prescriptionRepo.deleteById(prescription.getPrescriptionId());
            }
            throw e;
        }
        appointmentRepo.save(appointment);
        patient.getMedicalRecord().addConsultation(consultation, prescription);
        patientRepo.save(patient);

        if (prescription != null) {
            eventPublisher.notifyListeners(new HospitalEvent(EventType.PRESCRIPTION_CREATED,
                    "Prescription " + prescription.getPrescriptionId() + " created", prescription));
        }
        eventPublisher.notifyListeners(new HospitalEvent(EventType.CONSULTATION_COMPLETED,
                "Consultation " + consultation.getConsultationId() + " completed", consultation));
        return consultation;
    }

    public List<Consultation> getPatientConsultations(String patientId) {
        if (patientId == null || patientId.isBlank()) {
            return new ArrayList<>();
        }
        return consultationRepo.findAll().stream()
                .filter(consultation -> patientId.equals(consultation.getPatientId()))
                .sorted(Comparator.comparing(Consultation::getCompletedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }

    public Optional<Consultation> getConsultationByAppointment(String appointmentId) {
        return consultationRepo.findAll().stream()
                .filter(consultation -> appointmentId != null && appointmentId.equals(consultation.getAppointmentId()))
                .findFirst();
    }

    private Prescription buildPrescription(Appointment appointment, List<PrescriptionItem> rxItems) {
        if (rxItems == null || rxItems.isEmpty()) {
            return null;
        }
        Prescription prescription = new Prescription(ConsultationBuilder.prescriptionIdFor(appointment),
                ConsultationBuilder.consultationIdFor(appointment), appointment.getPatientId(),
                appointment.getDoctorId());
        for (PrescriptionItem item : rxItems) {
            prescription.addItem(item);
        }
        return prescription;
    }

    private Appointment findAppointment(String appointmentId) {
        return appointmentRepo.findById(appointmentId)
                .orElseThrow(() -> new ValidationException("appointmentId",
                        "Appointment not found: " + appointmentId));
    }
}