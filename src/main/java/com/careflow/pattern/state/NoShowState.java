package com.careflow.pattern.state;

import java.time.LocalDateTime;

import com.careflow.model.Appointment;
import com.careflow.model.AppointmentStatus;

public class NoShowState implements AppointmentState {
    private static final long serialVersionUID = 1L;

    @Override
    public void checkIn(Appointment appointment) {
        throw new IllegalStateException("Cannot check in a no-show appointment.");
    }

    @Override
    public void start(Appointment appointment) {
        throw new IllegalStateException("Cannot start a no-show appointment.");
    }

    @Override
    public void complete(Appointment appointment) {
        throw new IllegalStateException("Cannot complete a no-show appointment.");
    }

    @Override
    public void cancel(Appointment appointment) {
        throw new IllegalStateException("Cannot cancel a no-show appointment.");
    }

    @Override
    public void markNoShow(Appointment appointment) {
        throw new IllegalStateException("Appointment is already marked as no-show.");
    }

    @Override
    public void reschedule(Appointment appointment, LocalDateTime newDateTime) {
        throw new IllegalStateException("Cannot reschedule a no-show appointment.");
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.NO_SHOW;
    }
}