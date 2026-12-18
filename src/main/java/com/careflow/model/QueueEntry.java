package com.careflow.model;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;

public class QueueEntry implements Serializable {
    private static final long serialVersionUID = 1L;

    private String tokenNumber;
    private String appointmentId;
    private String patientId;
    private String doctorId;
    private QueuePriority priority;
    private LocalDateTime checkInTime;
    private QueueStatus status;
    private int callAttempts;

    public QueueEntry(String tokenNumber, String appointmentId, String patientId, String doctorId, QueuePriority priority) {
        this.tokenNumber = tokenNumber;
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.priority = priority != null ? priority : QueuePriority.NORMAL;
        this.checkInTime = LocalDateTime.now();
        this.status = QueueStatus.WAITING;
        this.callAttempts = 0;
    }

    public String getTokenNumber() {
        return tokenNumber;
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

    public QueuePriority getPriority() {
        return priority;
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public QueueStatus getStatus() {
        return status;
    }

    public int getCallAttempts() {
        return callAttempts;
    }

    public void markCalled() {
        if (status == QueueStatus.COMPLETED || status == QueueStatus.IN_CONSULTATION) {
            throw new IllegalStateException("Cannot call a queue entry in status: " + status);
        }
        this.callAttempts++;
        this.status = QueueStatus.CALLED;
    }

    public void markInConsultation() {
        if (status != QueueStatus.CALLED && status != QueueStatus.WAITING) {
            throw new IllegalStateException("Cannot start consultation from queue status: " + status);
        }
        this.status = QueueStatus.IN_CONSULTATION;
    }

    public void markNoResponse() {
        if (status != QueueStatus.CALLED) {
            throw new IllegalStateException("Only a called entry can be marked as no response.");
        }
        this.status = QueueStatus.NO_RESPONSE;
    }

    public void markCompleted() {
        this.status = QueueStatus.COMPLETED;
    }

    public long getWaitTimeMinutes() {
        if (checkInTime == null) {
            return 0;
        }
        return Math.max(0, Duration.between(checkInTime, LocalDateTime.now()).toMinutes());
    }
}