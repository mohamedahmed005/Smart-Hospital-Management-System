package com.careflow.gui;

import com.careflow.model.Consultation;
import com.careflow.model.Patient;
import com.careflow.pattern.facade.IHospitalFacade;
import java.util.List;
import javax.swing.JPanel;

public class ConsultationPanel extends JPanel {
    private final IHospitalFacade facade;
    private String activeAppointmentId;

    public ConsultationPanel(IHospitalFacade facade) {
        this.facade = facade;
    }

    public void loadPatientWorkspace(String appointmentId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void renderPatientSummaryAndHistory(Patient patient, List<Consultation> history) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onStartConsultation(String appointmentId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onAddTestRequest() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onAddPrescriptionItem() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onCompleteVisit() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void showValidationError(String message) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
