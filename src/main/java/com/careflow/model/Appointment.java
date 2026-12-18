package com.careflow.model;

import java.io.Serializable;
import java.time.LocalDateTime;

import com.careflow.pattern.state.AppointmentState;
import com.careflow.pattern.state.BookedState;
import com.careflow.pattern.state.CancelledState;
import com.careflow.pattern.state.CheckedInState;
import com.careflow.pattern.state.CompletedState;
import com.careflow.pattern.state.InProgressState;
import com.careflow.pattern.state.NoShowState;

public class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String appointmentId;
    private final String patientId;
    private final String doctorId;
    private final String departmentId;
    private LocalDateTime dateTime;
    private final int durationMinutes;
    private transient AppointmentState state;
    private AppointmentStatus status;

    public Appointment(String appointmentId, String patientId, String doctorId, String departmentId,
                       LocalDateTime dateTime, int durationMinutes, AppointmentState initialState) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.departmentId = departmentId;
        this.dateTime = dateTime;
        this.durationMinutes = durationMinutes;
        this.state = initialState != null ? initialState : new BookedState();
        this.status = this.state.getStatus();
    }

    private AppointmentState resolveState() {
        if (state != null) {
            return state;
        }
        AppointmentStatus current = status != null ? status : AppointmentStatus.BOOKED;
        state = switch (current) {
            case BOOKED -> new BookedState();
            case CHECKED_IN -> new CheckedInState();
            case IN_PROGRESS -> new InProgressState();
            case COMPLETED -> new CompletedState();
            case CANCELLED -> new CancelledState();
            case NO_SHOW -> new NoShowState();
        };
        return state;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            throw new IllegalArgumentException("Appointment date and time must not be null.");
        }
        this.dateTime = dateTime;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public AppointmentState getState() {
        return resolveState();
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setState(AppointmentState state) {
        if (state == null) {
            throw new IllegalArgumentException("Appointment state must not be null.");
        }
        this.state = state;
        this.status = state.getStatus();
    }

    public void checkIn() {
        resolveState().checkIn(this);
    }

    public void startConsultation() {
        resolveState().start(this);
    }

    public void complete() {
        resolveState().complete(this);
    }

    public void cancel() {
        resolveState().cancel(this);
    }

    public void markNoShow() {
        resolveState().markNoShow(this);
    }

    public void reschedule(LocalDateTime newDateTime) {
        resolveState().reschedule(this, newDateTime);
    }

    public boolean conflictsWith(LocalDateTime otherDateTime, int otherDurationMinutes) {
        if (status == AppointmentStatus.CANCELLED || status == AppointmentStatus.NO_SHOW) {
            return false;
        }
        if (this.dateTime == null || otherDateTime == null || this.durationMinutes <= 0 || otherDurationMinutes <= 0) {
            return false;
        }
        LocalDateTime thisEnd = this.dateTime.plusMinutes(this.durationMinutes);
        LocalDateTime otherEnd = otherDateTime.plusMinutes(otherDurationMinutes);
        return this.dateTime.isBefore(otherEnd) && otherDateTime.isBefore(thisEnd);
    }
}