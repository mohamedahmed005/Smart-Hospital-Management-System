package com.careflow.pattern.state;

import java.time.LocalDateTime;

import com.careflow.model.Appointment;
import com.careflow.model.AppointmentStatus;

public class CancelledState implements AppointmentState {
    private static final long serialVersionUID = 1L;

    @Override
    public void checkIn(Appointment appointment) {
        throw new IllegalStateException("Cannot check in a cancelled appointment.");
    }

    @Override
    public void start(Appointment appointment) {
        throw new IllegalStateException("Cannot start a cancelled appointment.");
    }

    @Override
    public void complete(Appointment appointment) {
        throw new IllegalStateException("Cannot complete a cancelled appointment.");
    }

    @Override
    public void cancel(Appointment appointment) {
        throw new IllegalStateException("Appointment is already cancelled.");
    }

    @Override
    public void markNoShow(Appointment appointment) {
        throw new IllegalStateException("Cannot mark a cancelled appointment as no-show.");
    }

    @Override
    public void reschedule(Appointment appointment, LocalDateTime newDateTime) {
        throw new IllegalStateException("Cannot reschedule a cancelled appointment.");
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.CANCELLED;
    }
}