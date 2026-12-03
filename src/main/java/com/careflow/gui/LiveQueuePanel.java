package com.careflow.gui;

import com.careflow.pattern.facade.IHospitalFacade;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventListener;
import com.careflow.pattern.strategy.QueueOrderingStrategy;
import javax.swing.JPanel;

public class LiveQueuePanel extends JPanel implements HospitalEventListener {
    private final IHospitalFacade facade;
    private String selectedDoctorId;

    public LiveQueuePanel(IHospitalFacade facade) {
        this.facade = facade;
    }

    public void refreshQueueTable() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void renderQueueMetrics(int waiting, int called, int inConsultation, double avgWait) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onCallNextPatient() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onMarkNoResponse(String tokenNumber) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onChangeQueueStrategy(QueueOrderingStrategy strategy) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void onHospitalEvent(HospitalEvent event) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
