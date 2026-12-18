package com.careflow.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.lang.reflect.InvocationTargetException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import com.careflow.model.User;
import com.careflow.model.UserRole;
import com.careflow.pattern.facade.IHospitalFacade;
import com.careflow.pattern.observer.HospitalEventListener;
import com.careflow.pattern.observer.HospitalEventPublisher;

public class MainDashboardFrame extends JFrame {
    private final IHospitalFacade facade;
    private final HospitalEventPublisher eventPublisher;
    private final User currentUser;
    private final Map<String, JPanel> activePanels;
    private final Map<String, JButton> navButtons;

    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    private final JPanel navListPanel;
    private final JLabel notificationLabel;
    private String currentModuleKey;

    public MainDashboardFrame(IHospitalFacade facade, HospitalEventPublisher eventPublisher, User currentUser) {
        this.facade = facade;
        this.eventPublisher = eventPublisher;
        this.currentUser = currentUser;
        this.activePanels = new LinkedHashMap<>();
        this.navButtons = new LinkedHashMap<>();
        this.cardLayout = new CardLayout();
        this.contentPanel = new JPanel(cardLayout);
        this.navListPanel = new JPanel();
        this.notificationLabel = UiTheme.label("Ready", Font.PLAIN, 12, UiTheme.MUTED);

        setTitle("CareFlow Hospital Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1420, 840);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        contentPanel.setBackground(UiTheme.BACKGROUND);

        add(buildSidebar(), BorderLayout.WEST);

        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(UiTheme.BACKGROUND);
        mainArea.add(buildTopBar(), BorderLayout.NORTH);
        mainArea.add(contentPanel, BorderLayout.CENTER);
        add(mainArea, BorderLayout.CENTER);

        UserRole role = currentUser != null ? currentUser.getRole() : null;
        SwingUtilities.invokeLater(() -> configureRoleBasedNavigation(role));
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 16));
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, UiTheme.BORDER),
                new EmptyBorder(20, 14, 20, 14)));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel brand = UiTheme.label("CareFlow", Font.BOLD, 22, UiTheme.TEAL);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subtitle = UiTheme.label("Hospital System", Font.PLAIN, 12, UiTheme.MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(brand);
        header.add(Box.createVerticalStrut(2));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(14));

        String userName = currentUser != null ? currentUser.getFullName() : "Guest";
        String userRole = (currentUser != null && currentUser.getRole() != null)
                ? currentUser.getRole().name()
                : "STAFF";

        JPanel userBadge = new JPanel();
        userBadge.setLayout(new BoxLayout(userBadge, BoxLayout.Y_AXIS));
        userBadge.setBackground(UiTheme.BACKGROUND);
        userBadge.setAlignmentX(Component.LEFT_ALIGNMENT);
        userBadge.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        userBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER, 1, true),
                new EmptyBorder(8, 10, 8, 10)));
        userBadge.add(UiTheme.label(userName, Font.BOLD, 13, UiTheme.INK));
        userBadge.add(UiTheme.label(userRole, Font.PLAIN, 11, UiTheme.MUTED));
        header.add(userBadge);

        navListPanel.setLayout(new BoxLayout(navListPanel, BoxLayout.Y_AXIS));
        navListPanel.setOpaque(false);

        JButton logoutBtn = UiTheme.secondaryButton("Logout", this::onLogout);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        sidebar.add(header, BorderLayout.NORTH);
        sidebar.add(navListPanel, BorderLayout.CENTER);
        sidebar.add(logoutBtn, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                new EmptyBorder(10, 18, 10, 18)));
        topBar.add(notificationLabel, BorderLayout.WEST);
        return topBar;
    }

    public void configureRoleBasedNavigation(UserRole role) {
        unsubscribeAllPanels();
        activePanels.clear();
        navButtons.clear();
        navListPanel.removeAll();
        contentPanel.removeAll();

        String roleName = role != null ? role.name().toUpperCase(Locale.ROOT) : "ADMIN";
        boolean isAdmin = roleName.contains("ADMIN");
        boolean isDoctor = roleName.equals("DOCTOR");
        boolean isReceptionist = roleName.equals("RECEPTIONIST");
        boolean isPharmacist = roleName.equals("PHARMACIST");

        OverviewPanel overviewPanel = new OverviewPanel(facade);
        overviewPanel.setSidebarVisible(false);
        registerModule("OVERVIEW", "Overview", overviewPanel);

        if (isAdmin || isDoctor || isReceptionist) {
            registerModule("PATIENTS", "Patients Directory", new PatientDirectoryPanel(facade));
        }

        if (isAdmin || isReceptionist) {
            registerOptionalModule("DOCTORS_DEPARTMENTS", "Doctors & Depts", "com.careflow.gui.DoctorDepartmentPanel");
        }

        if (isAdmin) {
            registerModule("USER_MANAGEMENT", "Users & Permissions", new UserManagementPanel(facade));
        }

        if (isAdmin || isDoctor || isReceptionist) {
            registerModule("APPOINTMENTS", "Appointments", new AppointmentSchedulePanel(facade));
            registerModule("LIVE_QUEUE", "Live Queue", new LiveQueuePanel(facade));
        }

        if (isAdmin || isDoctor) {
            registerModule("CONSULTATIONS", "Consultations", new ConsultationPanel(facade));
        }

        if (isAdmin || isPharmacist) {
            registerModule("PHARMACY", "Pharmacy & Stock", new PharmacyInventoryPanel(facade));
        }

        if (isAdmin || isReceptionist) {
            registerOptionalModule("BILLING", "Billing", "com.careflow.gui.BillingPanel");
        }

        if (isAdmin || isPharmacist) {
            registerOptionalModule("REPORTS", "Reports", "com.careflow.gui.ReportsPanel");
        }

        navListPanel.add(Box.createVerticalGlue());
        navListPanel.revalidate();
        navListPanel.repaint();
        contentPanel.revalidate();
        contentPanel.repaint();

        if (!activePanels.isEmpty()) {
            navigateToModule(activePanels.keySet().iterator().next());
        }
    }

    private void registerOptionalModule(String key, String label, String className) {
        try {
            Class<?> clazz = Class.forName(className);
            JPanel panel;
            try {
                panel = (JPanel) clazz.getConstructor(IHospitalFacade.class).newInstance(facade);
            } catch (NoSuchMethodException e) {
                panel = (JPanel) clazz.getConstructor().newInstance();
            }
            registerModule(key, label, panel);
        } catch (ClassNotFoundException | IllegalAccessException | IllegalArgumentException | InstantiationException | NoSuchMethodException | InvocationTargetException ignored) {
        }
    }

    private void registerModule(String key, String label, JPanel panel) {
        activePanels.put(key, panel);
        contentPanel.add(panel, key);

        if (eventPublisher != null && panel instanceof HospitalEventListener listener) {
            eventPublisher.subscribe(listener);
        }

        JButton btn = new JButton(label);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(200, 40));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setBorder(new EmptyBorder(8, 12, 8, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> navigateToModule(key));

        navButtons.put(key, btn);
        navListPanel.add(btn);
        navListPanel.add(Box.createVerticalStrut(6));
    }

    public void navigateToModule(String moduleKey) {
        if (moduleKey == null || !activePanels.containsKey(moduleKey)) {
            showNotification("Module not available: " + moduleKey);
            return;
        }
        this.currentModuleKey = moduleKey;
        JPanel panel = activePanels.get(moduleKey);
        if (panel instanceof UserManagementPanel userPanel) {
            userPanel.refreshUsers();
        }
        cardLayout.show(contentPanel, moduleKey);
        updateNavSelection();
        showNotification("Viewing: " + navButtons.get(moduleKey).getText());
    }

    private void updateNavSelection() {
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean selected = entry.getKey().equals(currentModuleKey);
            JButton btn = entry.getValue();
            btn.setBackground(selected ? UiTheme.TEAL_TINT : Color.WHITE);
            btn.setForeground(selected ? UiTheme.TEAL : UiTheme.INK);
            btn.setFont(UiTheme.font(selected ? Font.BOLD : Font.PLAIN, 13));
        }
    }

    public void onLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        unsubscribeAllPanels();
        try {
            facade.logout();
        } catch (RuntimeException ignored) {
        }
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(facade, eventPublisher);
            loginFrame.setVisible(true);
            dispose();
        });
    }

    public void showNotification(String message) {
        SwingUtilities.invokeLater(() -> {
            notificationLabel.setText(message != null ? message : " ");
            notificationLabel.setForeground(UiTheme.INK);
        });
    }

    private void unsubscribeAllPanels() {
        if (eventPublisher == null) {
            return;
        }
        for (JPanel panel : activePanels.values()) {
            if (panel instanceof HospitalEventListener listener) {
                eventPublisher.unsubscribe(listener);
            }
        }
    }
}