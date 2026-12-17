package com.careflow.model;

import java.io.Serializable;
import java.time.LocalDateTime;

import com.careflow.pattern.state.AppointmentState;

public class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String appointmentId;
    private final String patientId;
    private final String doctorId;
    private final String departmentId;
    private LocalDateTime dateTime;
    private final int durationMinutes;
    private AppointmentState state;
    private AppointmentStatus status;

    public Appointment(String appointmentId, String patientId, String doctorId, String departmentId,
                    LocalDateTime dateTime, int durationMinutes, AppointmentState initialState) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.departmentId = departmentId;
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

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }



public LocalDateTime getDateTime() {
    return dateTime;
}

public int getDurationMinutes() {
    return durationMinutes;
}

public AppointmentState getState() {
    return state;
}

public AppointmentStatus getStatus() {
    return status;
}

}