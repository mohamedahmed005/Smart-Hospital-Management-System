package com.careflow.model;

import com.careflow.pattern.state.AppointmentState;
import java.io.Serializable;
import java.time.LocalDateTime;

public class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;

    private String appointmentId;
    private Patient patient;
    private Doctor doctor;
    private Department department;
    private LocalDateTime dateTime;
    private int durationMinutes;
    private AppointmentState state;
    private AppointmentStatus status;

    public Appointment(String appointmentId, Patient patient, Doctor doctor, Department department,
                       LocalDateTime dateTime, int durationMinutes, AppointmentState initialState) {
        this.appointmentId = appointmentId;
        this.patient = patient;
        this.doctor = doctor;
        this.department = department;
        this.dateTime = dateTime;
        this.durationMinutes = durationMinutes;
        this.state = initialState;
        this.status = initialState != null ? initialState.getStatus() : AppointmentStatus.BOOKED;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public void checkIn() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void startConsultation() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void complete() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void cancel() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void markNoShow() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void reschedule(LocalDateTime newDateTime) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void setState(AppointmentState state) {
        this.state = state;
        this.status = state.getStatus();
    }

    public boolean conflictsWith(LocalDateTime dateTime, int durationMinutes) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
