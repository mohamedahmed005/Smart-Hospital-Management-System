package com.careflow.gui;

import com.careflow.pattern.facade.IHospitalFacade;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventListener;
import java.time.LocalDate;
import javax.swing.JPanel;

public class AppointmentSchedulePanel extends JPanel implements HospitalEventListener {
    private final IHospitalFacade facade;
    private String viewMode;
    private LocalDate selectedDate;
    private String selectedDoctorId;

    public AppointmentSchedulePanel(IHospitalFacade facade) {
        this.facade = facade;
        this.viewMode = "WEEK";
        this.selectedDate = LocalDate.now();
    }

    public void refreshSchedule() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void switchViewMode(String mode) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onBookAppointment() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onRescheduleAppointment(String appointmentId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onCancelAppointment(String appointmentId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onCheckInPatient(String appointmentId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void onHospitalEvent(HospitalEvent event) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
