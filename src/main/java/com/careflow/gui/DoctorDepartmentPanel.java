package com.careflow.gui;

import com.careflow.pattern.facade.IHospitalFacade;
import javax.swing.JPanel;

public class DoctorDepartmentPanel extends JPanel {
    private final IHospitalFacade facade;
    private String selectedDepartmentId;

    public DoctorDepartmentPanel(IHospitalFacade facade) {
        this.facade = facade;
    }

    public void refreshDepartmentsAndDoctors() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onAddDepartment() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onUpdateDepartment(String deptId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onAddDoctor() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onEditDoctor(String doctorId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onDeactivateDoctor(String doctorId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onConfigureWorkingSchedule(String doctorId) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onManageUsersAndPermissions() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
