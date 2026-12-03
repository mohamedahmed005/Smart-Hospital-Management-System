package com.careflow.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class QueueEntry implements Serializable {
    private static final long serialVersionUID = 1L;

    private String tokenNumber;
    private Appointment appointment;
    private Patient patient;
    private Doctor doctor;
    private QueuePriority priority;
    private LocalDateTime checkInTime;
    private QueueStatus status;
    private int callAttempts;

    public QueueEntry(String tokenNumber, Appointment appointment, Patient patient, Doctor doctor, QueuePriority priority) {
        this.tokenNumber = tokenNumber;
        this.appointment = appointment;
        this.patient = patient;
        this.doctor = doctor;
        this.priority = priority;
        this.checkInTime = LocalDateTime.now();
        this.status = QueueStatus.WAITING;
        this.callAttempts = 0;
    }

    public String getTokenNumber() {
        return tokenNumber;
    }

    public void markCalled() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void markInConsultation() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void markNoResponse() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void markCompleted() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public long getWaitTimeMinutes() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
