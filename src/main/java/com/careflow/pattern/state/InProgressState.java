package com.careflow.pattern.state;

import com.careflow.model.Appointment;
import com.careflow.model.AppointmentStatus;
import java.time.LocalDateTime;

public class InProgressState implements AppointmentState {
    private static final long serialVersionUID = 1L;

    @Override
    public void checkIn(Appointment appointment) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void start(Appointment appointment) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void complete(Appointment appointment) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void cancel(Appointment appointment) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void markNoShow(Appointment appointment) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void reschedule(Appointment appointment, LocalDateTime newDateTime) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.IN_PROGRESS;
    }
}
