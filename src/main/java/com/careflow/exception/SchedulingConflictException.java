package com.careflow.exception;

import java.time.LocalDateTime;

public class SchedulingConflictException extends HospitalException {
    private final String doctorId;
    private final LocalDateTime requestedTime;

    public SchedulingConflictException(String doctorId, LocalDateTime requestedTime, String message) {
        super("SCHEDULING_CONFLICT", message);
        this.doctorId = doctorId;
        this.requestedTime = requestedTime;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public LocalDateTime getRequestedTime() {
        return requestedTime;
    }
}
