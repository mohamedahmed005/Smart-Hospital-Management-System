package com.careflow.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import com.careflow.model.Appointment;
import com.careflow.model.Doctor;
import com.careflow.model.Patient;
import com.careflow.model.QueueEntry;
import com.careflow.model.QueuePriority;
import com.careflow.model.User;
import com.careflow.model.WorkingHours;
import com.careflow.pattern.observer.EventType;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventPublisher;
import com.careflow.pattern.state.BookedState;
import com.careflow.repository.Repository;

public class AppointmentService {
    private final Repository<Appointment, String> appointmentRepo;
    private final Repository<Patient, String> patientRepo;
    private final Repository<User, String> userRepo;
    private final QueueService queueService;
    private final HospitalEventPublisher eventPublisher;

    public AppointmentService(Repository<Appointment, String> appointmentRepo, Repository<Patient, String> patientRepo,
                              Repository<User, String> userRepo, QueueService queueService,
                              HospitalEventPublisher eventPublisher) {
        this.appointmentRepo = appointmentRepo;
        this.patientRepo = patientRepo;
        this.userRepo = userRepo;
        this.queueService = queueService;
        this.eventPublisher = eventPublisher;
    }

    public Appointment bookAppointment(String patientId, String doctorId, LocalDateTime dateTime) {
        validateBookingRules(patientId, doctorId, dateTime);
        Doctor doctor = requireDoctor(doctorId);

        String appointmentId = "APT-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Appointment appointment = new Appointment(
                appointmentId,
                patientId,
                doctorId,
                doctor.getDepartmentId(),
                dateTime,
                doctor.getSlotDurationMinutes(),
                new BookedState()
        );
        appointmentRepo.save(appointment);
        publish(EventType.APPOINTMENT_BOOKED, "Booked appointment " + appointmentId, appointment);
        return appointment;
    }

    public Appointment rescheduleAppointment(String appointmentId, LocalDateTime newDateTime) {
        Appointment appointment = requireAppointment(appointmentId);
        validateBookingRulesForReschedule(appointment, newDateTime);

        appointment.reschedule(newDateTime);
        appointmentRepo.save(appointment);
        publish(EventType.APPOINTMENT_BOOKED, "Rescheduled appointment " + appointmentId + " to " + newDateTime, appointment);
        return appointment;
    }

    public void cancelAppointment(String appointmentId) {
        Appointment appointment = requireAppointment(appointmentId);
        appointment.cancel();
        appointmentRepo.save(appointment);
        if (queueService != null) {
            queueService.removeFromQueue(appointmentId);
        }
        publish(EventType.APPOINTMENT_CANCELLED, "Cancelled appointment " + appointmentId, appointment);
    }

    public QueueEntry checkInPatient(String appointmentId, QueuePriority priority) {
        Appointment appointment = requireAppointment(appointmentId);
        appointment.checkIn();
        appointmentRepo.save(appointment);

        QueueEntry entry = queueService.enqueuePatient(appointment, priority);
        publish(EventType.PATIENT_CHECKED_IN, "Checked in appointment " + appointmentId, entry);
        return entry;
    }

    public void markNoShow(String appointmentId) {
        Appointment appointment = requireAppointment(appointmentId);
        appointment.markNoShow();
        appointmentRepo.save(appointment);
        if (queueService != null) {
            queueService.removeFromQueue(appointmentId);
        }
        publish(EventType.APPOINTMENT_CANCELLED, "Marked appointment " + appointmentId + " as no-show", appointment);
    }

    public List<LocalTime> getAvailableSlots(String doctorId, LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date must not be null.");
        }
        Doctor doctor = requireDoctor(doctorId);
        int slotMinutes = doctor.getSlotDurationMinutes();
        List<Appointment> existing = getDoctorSchedule(doctorId, date, date);
        List<LocalTime> available = new ArrayList<>();

        List<WorkingHours> schedule = doctor.getWorkingSchedule();
        if (schedule == null || schedule.isEmpty()) {
            return available;
        }

        for (WorkingHours wh : schedule) {
            if (wh == null || wh.getDayOfWeek() != date.getDayOfWeek()) {
                continue;
            }
            LocalTime cursor = wh.getStartTime();
            while (cursor != null && wh.contains(cursor, slotMinutes)) {
                LocalDateTime candidate = LocalDateTime.of(date, cursor);
                boolean conflict = false;
                for (Appointment apt : existing) {
                    if (apt.conflictsWith(candidate, slotMinutes)) {
                        conflict = true;
                        break;
                    }
                }
                if (!conflict) {
                    available.add(cursor);
                }
                LocalTime next = cursor.plusMinutes(slotMinutes);
                if (!next.isAfter(cursor)) {
                    break;
                }
                cursor = next;
            }
        }
        available.sort(Comparator.naturalOrder());
        return available;
    }

    public List<Appointment> getDoctorSchedule(String doctorId, LocalDate startDate, LocalDate endDate) {
        if (doctorId == null || doctorId.isBlank() || startDate == null || endDate == null) {
            return new ArrayList<>();
        }
        List<Appointment> result = new ArrayList<>();
        for (Appointment apt : appointmentRepo.findAll()) {
            if (apt == null || apt.getDateTime() == null || !doctorId.equals(apt.getDoctorId())) {
                continue;
            }
            LocalDate d = apt.getDateTime().toLocalDate();
            if (!d.isBefore(startDate) && !d.isAfter(endDate)) {
                result.add(apt);
            }
        }
        result.sort(Comparator.comparing(Appointment::getDateTime));
        return result;
    }

    public List<Appointment> getAppointmentsByDate(LocalDate date) {
        List<Appointment> result = new ArrayList<>();
        if (date == null) {
            return result;
        }
        for (Appointment apt : appointmentRepo.findAll()) {
            if (apt != null && apt.getDateTime() != null && date.equals(apt.getDateTime().toLocalDate())) {
                result.add(apt);
            }
        }
        result.sort(Comparator.comparing(Appointment::getDateTime));
        return result;
    }

    public List<Appointment> getAppointmentsByPatient(String patientId) {
        List<Appointment> result = new ArrayList<>();
        if (patientId == null || patientId.isBlank()) {
            return result;
        }
        for (Appointment apt : appointmentRepo.findAll()) {
            if (apt != null && patientId.equals(apt.getPatientId())) {
                result.add(apt);
            }
        }
        result.sort(Comparator.comparing(Appointment::getDateTime));
        return result;
    }

    private void validateBookingRules(String patientId, String doctorId, LocalDateTime dateTime) {
        if (patientId == null || patientId.isBlank()) {
            throw new IllegalArgumentException("Patient ID must not be empty.");
        }
        if (doctorId == null || doctorId.isBlank()) {
            throw new IllegalArgumentException("Doctor ID must not be empty.");
        }
        if (dateTime == null) {
            throw new IllegalArgumentException("Appointment date and time must not be null.");
        }
        if (dateTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot book an appointment in the past.");
        }

        Patient patient = patientRepo.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found: " + patientId));
        if (!patient.isActive()) {
            throw new IllegalStateException("Patient is inactive: " + patientId);
        }

        Doctor doctor = requireDoctor(doctorId);
        if (!doctor.isAvailableAt(dateTime)) {
            throw new IllegalArgumentException("Doctor is not available at " + dateTime);
        }

        int duration = doctor.getSlotDurationMinutes();
        for (Appointment existing : appointmentRepo.findAll()) {
            if (existing == null) continue;
            if (doctorId.equals(existing.getDoctorId()) && existing.conflictsWith(dateTime, duration)) {
                throw new IllegalStateException("Doctor already has a conflicting appointment at " + dateTime);
            }
            if (patientId.equals(existing.getPatientId()) && existing.conflictsWith(dateTime, duration)) {
                throw new IllegalStateException("Patient already has a conflicting appointment at " + dateTime);
            }
        }
    }

    private void validateBookingRulesForReschedule(Appointment target, LocalDateTime newDateTime) {
        if (newDateTime == null) {
            throw new IllegalArgumentException("New date and time must not be null.");
        }
        if (newDateTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot reschedule to a past date and time.");
        }
        Doctor doctor = requireDoctor(target.getDoctorId());
        if (!doctor.isAvailableAt(newDateTime)) {
            throw new IllegalArgumentException("Doctor is not available at " + newDateTime);
        }
        int duration = target.getDurationMinutes();
        for (Appointment existing : appointmentRepo.findAll()) {
            if (existing == null || target.getAppointmentId().equals(existing.getAppointmentId())) {
                continue;
            }
            if (target.getDoctorId().equals(existing.getDoctorId()) && existing.conflictsWith(newDateTime, duration)) {
                throw new IllegalStateException("Doctor already has a conflicting appointment at " + newDateTime);
            }
            if (target.getPatientId().equals(existing.getPatientId()) && existing.conflictsWith(newDateTime, duration)) {
                throw new IllegalStateException("Patient already has a conflicting appointment at " + newDateTime);
            }
        }
    }

    private Appointment requireAppointment(String appointmentId) {
        if (appointmentId == null || appointmentId.isBlank()) {
            throw new IllegalArgumentException("Appointment ID must not be empty.");
        }
        return appointmentRepo.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found: " + appointmentId));
    }

    private Doctor requireDoctor(String doctorId) {
        User user = userRepo.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found: " + doctorId));
        if (!(user instanceof Doctor doctor)) {
            throw new IllegalArgumentException("User is not a doctor: " + doctorId);
        }
        return doctor;
    }

    private void publish(EventType type, String message, Object payload) {
    if (eventPublisher != null) {
        eventPublisher.notifyListeners(new HospitalEvent(type, message, payload));
    }
}
}