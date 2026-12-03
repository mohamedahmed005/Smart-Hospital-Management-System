package com.careflow.gui;

import com.careflow.model.User;
import com.careflow.pattern.facade.IHospitalFacade;
import com.careflow.pattern.observer.HospitalEventPublisher;
import javax.swing.JFrame;

public class LoginFrame extends JFrame {
    private final IHospitalFacade facade;
    private final HospitalEventPublisher eventPublisher;

    public LoginFrame(IHospitalFacade facade, HospitalEventPublisher eventPublisher) {
        this.facade = facade;
        this.eventPublisher = eventPublisher;
    }

    public void display() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void onLoginSubmit(String username, String password) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void showLoginError(String message) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public void openMainDashboard(User user) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
