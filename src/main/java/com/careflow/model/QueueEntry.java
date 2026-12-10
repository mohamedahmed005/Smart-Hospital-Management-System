package com.careflow.model;

import java.io.*;
import java.time.*;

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

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }
}
