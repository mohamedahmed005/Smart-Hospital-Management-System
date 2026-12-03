package com.careflow.gui;

import com.careflow.pattern.facade.IHospitalFacade;
import javax.swing.JPanel;

public class PatientDirectoryPanel extends JPanel {
    private final IHospitalFacade facade;
    private String searchQuery;

    public PatientDirectoryPanel(IHospitalFacade facade) {
        this.facade = facade;
        this.searchQuery = "";
    }

    public void refreshTable() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onSearch(String query) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onAddPatient() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onEditPatient(String patientId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onViewPatientHistory(String patientId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void showFeedback(String message, boolean isError) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
