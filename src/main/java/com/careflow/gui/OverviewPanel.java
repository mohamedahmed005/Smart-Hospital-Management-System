package com.careflow.gui;

import com.careflow.model.ActivityLogEntry;
import com.careflow.model.Appointment;
import com.careflow.model.DashboardSummary;
import com.careflow.pattern.facade.IHospitalFacade;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventListener;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JPanel;

public class OverviewPanel extends JPanel implements HospitalEventListener {
    private final IHospitalFacade facade;
    private LocalDate selectedDate;

    public OverviewPanel(IHospitalFacade facade) {
        this.facade = facade;
        this.selectedDate = LocalDate.now();
    }

    public void refreshDashboard() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void renderMetricsCards(DashboardSummary summary) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void renderWeeklyAppointmentsChart(LocalDate startDate) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void renderRecentActivity(List<ActivityLogEntry> entries) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void renderTodaySchedule(List<Appointment> appointments) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void onHospitalEvent(HospitalEvent event) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
