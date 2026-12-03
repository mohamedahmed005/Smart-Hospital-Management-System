package com.careflow.pattern.state;

import com.careflow.model.Appointment;
import com.careflow.model.AppointmentStatus;
import java.io.Serializable;
import java.time.LocalDateTime;

public interface AppointmentState extends Serializable {
    void checkIn(Appointment appointment);
    void start(Appointment appointment);
    void complete(Appointment appointment);
    void cancel(Appointment appointment);
    void markNoShow(Appointment appointment);
    void reschedule(Appointment appointment, LocalDateTime newDateTime);
    AppointmentStatus getStatus();
}
