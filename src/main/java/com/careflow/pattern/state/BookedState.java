package com.careflow.pattern.state;

import java.time.LocalDateTime;

import com.careflow.model.Appointment;
import com.careflow.model.AppointmentStatus;

public class BookedState implements AppointmentState {
    private static final long serialVersionUID = 1L;

    @Override
    public void checkIn(Appointment appointment) {
        appointment.setState(new CheckedInState());
    }

    @Override
    public void start(Appointment appointment) {
        throw new IllegalStateException("Cannot start consultation before patient checks in.");
    }

    @Override
    public void complete(Appointment appointment) {
        throw new IllegalStateException("Cannot complete a booked appointment that has not started.");
    }

    @Override
    public void cancel(Appointment appointment) {
        appointment.setState(new CancelledState());
    }

    @Override
    public void markNoShow(Appointment appointment) {
        appointment.setState(new NoShowState());
    }

    @Override
    public void reschedule(Appointment appointment, LocalDateTime newDateTime) {
        if (newDateTime == null) {
            throw new IllegalArgumentException("New appointment date and time must not be null.");
        }
        appointment.setDateTime(newDateTime);
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.BOOKED;
    }
}