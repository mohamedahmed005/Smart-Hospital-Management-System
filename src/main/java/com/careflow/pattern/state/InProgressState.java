package com.careflow.pattern.state;

import java.time.LocalDateTime;

import com.careflow.model.Appointment;
import com.careflow.model.AppointmentStatus;

public class InProgressState implements AppointmentState {
    private static final long serialVersionUID = 1L;

    @Override
    public void checkIn(Appointment appointment) {
        throw new IllegalStateException("Appointment is already in progress.");
    }

    @Override
    public void start(Appointment appointment) {
        throw new IllegalStateException("Consultation is already in progress.");
    }

    @Override
    public void complete(Appointment appointment) {
        appointment.setState(new CompletedState());
    }

    @Override
    public void cancel(Appointment appointment) {
        throw new IllegalStateException("Cannot cancel an appointment that is in progress.");
    }

    @Override
    public void markNoShow(Appointment appointment) {
        throw new IllegalStateException("Cannot mark an in-progress appointment as no-show.");
    }

    @Override
    public void reschedule(Appointment appointment, LocalDateTime newDateTime) {
        throw new IllegalStateException("Cannot reschedule an appointment that is in progress.");
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.IN_PROGRESS;
    }
}