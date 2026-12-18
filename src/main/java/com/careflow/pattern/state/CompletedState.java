package com.careflow.pattern.state;

import java.time.LocalDateTime;

import com.careflow.model.Appointment;
import com.careflow.model.AppointmentStatus;

public class CompletedState implements AppointmentState {
    private static final long serialVersionUID = 1L;

    @Override
    public void checkIn(Appointment appointment) {
        throw new IllegalStateException("Cannot check in a completed appointment.");
    }

    @Override
    public void start(Appointment appointment) {
        throw new IllegalStateException("Cannot start a completed appointment.");
    }

    @Override
    public void complete(Appointment appointment) {
        throw new IllegalStateException("Appointment is already completed.");
    }

    @Override
    public void cancel(Appointment appointment) {
        throw new IllegalStateException("Cannot cancel a completed appointment.");
    }

    @Override
    public void markNoShow(Appointment appointment) {
        throw new IllegalStateException("Cannot mark a completed appointment as no-show.");
    }

    @Override
    public void reschedule(Appointment appointment, LocalDateTime newDateTime) {
        throw new IllegalStateException("Cannot reschedule a completed appointment.");
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.COMPLETED;
    }
}