package com.careflow.gui;

import com.careflow.model.User;
import com.careflow.model.UserRole;
import com.careflow.pattern.facade.IHospitalFacade;
import com.careflow.pattern.observer.HospitalEventPublisher;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class MainDashboardFrame extends JFrame {
    private final IHospitalFacade facade;
    private final HospitalEventPublisher eventPublisher;
    private final User currentUser;
    private final Map<String, JPanel> activePanels;

    public MainDashboardFrame(IHospitalFacade facade, HospitalEventPublisher eventPublisher, User currentUser) {
        this.facade = facade;
        this.eventPublisher = eventPublisher;
        this.currentUser = currentUser;
        this.activePanels = new LinkedHashMap<>();
    }

    public void configureRoleBasedNavigation(UserRole role) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void navigateToModule(String moduleKey) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onLogout() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void showNotification(String message) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
