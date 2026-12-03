package com.careflow.gui;

import com.careflow.pattern.facade.IHospitalFacade;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventListener;
import javax.swing.JPanel;

public class PharmacyInventoryPanel extends JPanel implements HospitalEventListener {
    private final IHospitalFacade facade;
    private String searchQuery;

    public PharmacyInventoryPanel(IHospitalFacade facade) {
        this.facade = facade;
        this.searchQuery = "";
    }

    public void refreshInventoryAndPrescriptions() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onSearchMedication(String query) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onAddMedication() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onAddStock(String medicationId, int qty) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onDispensePrescription(String prescriptionId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onDispenseRemaining(String prescriptionId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onRejectPrescription(String prescriptionId, String reason) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void onHospitalEvent(HospitalEvent event) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
