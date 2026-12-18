package com.careflow.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import com.careflow.model.User;
import com.careflow.model.UserRole;
import com.careflow.pattern.facade.IHospitalFacade;
import com.careflow.pattern.observer.HospitalEventPublisher;

public class LoginFrame extends JFrame {
    private final IHospitalFacade facade;
    private final HospitalEventPublisher eventPublisher;

    private final JComboBox<UserRole> roleCombo;
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JLabel errorLabel;

    public LoginFrame(IHospitalFacade facade, HospitalEventPublisher eventPublisher) {
        this.facade = facade;
        this.eventPublisher = eventPublisher;

        setTitle("CareFlow — Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 440);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(UiTheme.BACKGROUND);
        root.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel card = new UiTheme.Card(UiTheme.TEAL);
        card.setPreferredSize(new Dimension(360, 355));

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.add(UiTheme.label("CareFlow", Font.BOLD, 24, UiTheme.TEAL), BorderLayout.NORTH);
        header.add(UiTheme.label("Sign in to your staff account", Font.PLAIN, 13, UiTheme.MUTED), BorderLayout.SOUTH);

        roleCombo = new JComboBox<>(UserRole.values());
        UiTheme.styleComboBox(roleCombo, 0);

        usernameField = UiTheme.textField("", 20, "Enter username");
        passwordField = new JPasswordField(20);
        passwordField.setFont(UiTheme.font(Font.PLAIN, 13));
        passwordField.setForeground(UiTheme.INK);
        passwordField.setBackground(Color.WHITE);
        passwordField.setBorder(UiTheme.inputBorder(UiTheme.BORDER));

        errorLabel = UiTheme.label(" ", Font.PLAIN, 12, UiTheme.RED);

        Runnable submitAction = () ->
                onLoginSubmit(usernameField.getText(), new String(passwordField.getPassword()));

        JButton loginBtn = UiTheme.button("Sign In", submitAction);
        usernameField.addActionListener(e -> passwordField.requestFocusInWindow());
        passwordField.addActionListener(e -> submitAction.run());

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(UiTheme.label("Role", Font.BOLD, 12, UiTheme.INK), gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        form.add(roleCombo, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(UiTheme.label("Username", Font.BOLD, 12, UiTheme.INK), gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 12, 0);
        form.add(usernameField, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(UiTheme.label("Password", Font.BOLD, 12, UiTheme.INK), gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 8, 0);
        form.add(passwordField, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 10, 0);
        form.add(errorLabel, gbc);

        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(loginBtn, gbc);

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        root.add(card);
        setContentPane(root);
    }

    public void display() {
        SwingUtilities.invokeLater(() -> {
            setVisible(true);
            usernameField.requestFocusInWindow();
        });
    }

    public void onLoginSubmit(String username, String password) {
        errorLabel.setText(" ");
        UserRole selectedRole = (UserRole) roleCombo.getSelectedItem();
        try {
            User user = facade.login(username, password);
            if (selectedRole != null && user.getRole() != selectedRole) {
                facade.logout();
                showLoginError("Selected role does not match this account.");
                return;
            }
            openMainDashboard(user);
        } catch (RuntimeException ex) {
            showLoginError(ex.getMessage());
        }
    }

    public void showLoginError(String message) {
        errorLabel.setText(message != null && !message.isBlank() ? message : "Login failed.");
    }

    public void openMainDashboard(User user) {
        MainDashboardFrame dashboard = new MainDashboardFrame(facade, eventPublisher, user);
        dashboard.setVisible(true);
        dispose();
    }
}