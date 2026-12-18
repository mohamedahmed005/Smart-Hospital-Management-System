package com.careflow.pattern.state;

import java.time.LocalDateTime;

import com.careflow.model.Appointment;
import com.careflow.model.AppointmentStatus;

public class CheckedInState implements AppointmentState {
    private static final long serialVersionUID = 1L;

    @Override
    public void checkIn(Appointment appointment) {
        throw new IllegalStateException("Appointment is already checked in.");
    }

    @Override
    public void start(Appointment appointment) {
        appointment.setState(new InProgressState());
    }

    @Override
    public void complete(Appointment appointment) {
        throw new IllegalStateException("Cannot complete consultation before it starts.");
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
        throw new IllegalStateException("Cannot reschedule an appointment after check-in.");
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.CHECKED_IN;
    }
}