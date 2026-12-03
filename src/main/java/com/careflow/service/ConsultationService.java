package com.careflow.service;

import com.careflow.model.Appointment;
import com.careflow.model.Consultation;
import com.careflow.model.Patient;
import com.careflow.model.Prescription;
import com.careflow.model.PrescriptionItem;
import com.careflow.model.TestRequest;
import com.careflow.model.VitalSigns;
import com.careflow.pattern.observer.HospitalEventPublisher;
import com.careflow.repository.Repository;
import java.util.List;
import java.util.Optional;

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
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public Consultation completeConsultation(String appointmentId, VitalSigns vitals, String symptoms,
                                             String diagnosis, String notes, List<TestRequest> tests,
                                             List<PrescriptionItem> rxItems) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public List<Consultation> getPatientConsultations(String patientId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public Optional<Consultation> getConsultationByAppointment(String appointmentId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
