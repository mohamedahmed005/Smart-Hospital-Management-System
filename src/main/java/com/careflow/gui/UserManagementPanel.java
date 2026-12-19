package com.careflow.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.careflow.model.Accountant;
import com.careflow.model.Administrator;
import com.careflow.model.Permission;
import com.careflow.model.Pharmacist;
import com.careflow.model.Receptionist;
import com.careflow.model.User;
import com.careflow.model.UserRole;
import com.careflow.pattern.facade.IHospitalFacade;

public class UserManagementPanel extends JPanel {

    private final IHospitalFacade facade;
    private final DefaultTableModel tableModel;
    private final JTable userTable;
    private final JTextField searchField;
    private final JComboBox<String> roleFilter;
    private final JLabel statusLabel;

    private List<User> allUsers = new ArrayList<>();

    public UserManagementPanel(IHospitalFacade facade) {
        this.facade = facade;
        setLayout(new BorderLayout(0, 14));
        setBackground(UiTheme.BACKGROUND);
        setBorder(new EmptyBorder(18, 22, 16, 22));

        JPanel headerPanel = new JPanel(new BorderLayout(16, 0));
        headerPanel.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel titleLabel = UiTheme.label("Users & Permissions", Font.BOLD, 20, UiTheme.INK);
        JLabel subtitleLabel = UiTheme.label("Manage staff accounts, roles, status, and custom permissions.", Font.PLAIN, 12, UiTheme.MUTED);
        titleBox.add(titleLabel);
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(subtitleLabel);

        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        controlsPanel.setOpaque(false);

        controlsPanel.add(UiTheme.label("Search:", Font.PLAIN, 12, UiTheme.MUTED));
        searchField = new JTextField(14);
        searchField.setPreferredSize(new Dimension(160, 32));
        searchField.addActionListener(e -> applyFilters());
        controlsPanel.add(searchField);

        controlsPanel.add(UiTheme.label("Role:", Font.PLAIN, 12, UiTheme.MUTED));
        roleFilter = new JComboBox<>(new String[]{
                "ALL", "ADMINISTRATOR", "RECEPTIONIST", "ACCOUNTANT", "PHARMACIST", "DOCTOR"
        });
        roleFilter.setPreferredSize(new Dimension(145, 32));
        roleFilter.addActionListener(e -> applyFilters());
        controlsPanel.add(roleFilter);

        JButton refreshBtn = UiTheme.secondaryButton("Refresh", this::refreshUsers);
        controlsPanel.add(refreshBtn);

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(controlsPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        JPanel cardPanel = new JPanel(new BorderLayout(0, 12));
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER, 1, true),
                new EmptyBorder(16, 16, 14, 16)));

        JLabel cardTitle = UiTheme.label("System Users", Font.BOLD, 14, UiTheme.INK);
        cardPanel.add(cardTitle, BorderLayout.NORTH);

        String[] columns = {"ID", "Full Name", "Username", "Role", "Phone", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        userTable = new JTable(tableModel);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userTable.setRowHeight(34);
        userTable.setShowVerticalLines(false);
        userTable.setGridColor(new Color(238, 242, 246));
        userTable.setIntercellSpacing(new Dimension(0, 1));
        userTable.setFont(UiTheme.font(Font.PLAIN, 13));
        userTable.getTableHeader().setFont(UiTheme.font(Font.BOLD, 12));
        userTable.getTableHeader().setBackground(new Color(246, 248, 250));
        userTable.getTableHeader().setForeground(UiTheme.MUTED);
        userTable.getTableHeader().setPreferredSize(new Dimension(0, 34));
        userTable.getTableHeader().setReorderingAllowed(false);

        userTable.getColumnModel().getColumn(5).setCellRenderer(new StatusBadgeRenderer());

        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        cardPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionBar.setOpaque(false);

        JButton addUserBtn = UiTheme.secondaryButton("+ Add User", this::onAddUser);
        JButton editUserBtn = UiTheme.secondaryButton("Edit User", this::onEditUser);
        JButton permissionsBtn = UiTheme.secondaryButton("Manage Permissions", this::onManagePermissions);
        JButton activateBtn = UiTheme.secondaryButton("Activate", this::onActivateUser);
        JButton deactivateBtn = UiTheme.secondaryButton("Deactivate", this::onDeactivateUser);

        actionBar.add(addUserBtn);
        actionBar.add(editUserBtn);
        actionBar.add(permissionsBtn);
        actionBar.add(activateBtn);
        actionBar.add(deactivateBtn);
        cardPanel.add(actionBar, BorderLayout.SOUTH);

        add(cardPanel, BorderLayout.CENTER);

        statusLabel = UiTheme.label("Ready", Font.PLAIN, 12, UiTheme.MUTED);
        add(statusLabel, BorderLayout.SOUTH);

        refreshUsers();
    }

    public void refreshUsers() {
        try {
            allUsers = facade.getAllUsers();
            applyFilters();
        } catch (Exception ex) {
            statusLabel.setText("Failed to load users.");
            JOptionPane.showMessageDialog(this,
                    "Failed to load users: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void applyFilters() {
        tableModel.setRowCount(0);
        String keyword = searchField.getText().trim().toLowerCase();
        String selectedRole = (String) roleFilter.getSelectedItem();

        int count = 0;
        for (User u : allUsers) {
            String roleName = u.getRole() != null ? u.getRole().name() : "";
            boolean matchesRole = "ALL".equals(selectedRole) || roleName.equals(selectedRole);
            boolean matchesKeyword = keyword.isEmpty()
                    || safe(u.getId()).toLowerCase().contains(keyword)
                    || safe(u.getFullName()).toLowerCase().contains(keyword)
                    || safe(u.getUsername()).toLowerCase().contains(keyword)
                    || safe(u.getPhone()).toLowerCase().contains(keyword);

            if (matchesRole && matchesKeyword) {
                tableModel.addRow(new Object[]{
                        u.getId(),
                        u.getFullName(),
                        u.getUsername(),
                        roleName,
                        u.getPhone(),
                        u.isActive() ? "Active" : "Inactive"
                });
                count++;
            }
        }
        statusLabel.setText("Loaded " + count + " user(s).");
    }

    private User getSelectedUser() {
        int row = userTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a user first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String id = String.valueOf(tableModel.getValueAt(row, 0));
        return allUsers.stream()
                .filter(u -> id.equals(u.getId()))
                .findFirst()
                .orElse(null);
    }

    private void onAddUser() {
        JComboBox<UserRole> roleBox = new JComboBox<>(new UserRole[]{
                UserRole.RECEPTIONIST, UserRole.ACCOUNTANT, UserRole.PHARMACIST, UserRole.ADMINISTRATOR
        });
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JLabel extraLabel = new JLabel("Assigned Desk:");
        JTextField extraField = new JTextField();

        roleBox.addActionListener(e -> {
            UserRole r = (UserRole) roleBox.getSelectedItem();
            if (r == UserRole.RECEPTIONIST) {
                extraLabel.setText("Assigned Desk:");
            } else if (r == UserRole.ACCOUNTANT) {
                extraLabel.setText("Employee Code:");
            } else if (r == UserRole.PHARMACIST) {
                extraLabel.setText("License Number (digits):");
            } else if (r == UserRole.ADMINISTRATOR) {
                extraLabel.setText("Admin Level (1-5):");
            }
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Role:"));
        form.add(roleBox);
        form.add(new JLabel("User ID:"));
        form.add(idField);
        form.add(new JLabel("Full Name:"));
        form.add(nameField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);
        form.add(extraLabel);
        form.add(extraField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Add New User",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            UserRole role = (UserRole) roleBox.getSelectedItem();
            String id = idField.getText().trim();
            String fullName = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String extra = extraField.getText().trim();

            if (id.isEmpty() || fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
                throw new IllegalArgumentException("ID, Full Name, Username, and Password are required.");
            }

            User newUser;
            switch (role) {
                case RECEPTIONIST -> {
                    String desk = extra.isEmpty() ? "Desk-1" : extra;
                    newUser = new Receptionist(id, fullName, phone, username, password, desk);
                }
                case ACCOUNTANT -> {
                    String code = extra.isEmpty() ? "ACC-" + id : extra;
                    newUser = new Accountant(id, fullName, phone, username, password, code);
                }
                case PHARMACIST -> {
                    if (extra.isEmpty()) {
                        throw new IllegalArgumentException("License number is required and must contain digits only.");
                    }
                    newUser = new Pharmacist(id, fullName, phone, username, password, extra);
                }
                case ADMINISTRATOR -> {
                    int level = extra.isEmpty() ? 1 : Integer.parseInt(extra);
                    newUser = new Administrator(id, fullName, phone, username, password, level);
                }
                default -> throw new IllegalArgumentException("Unsupported role: " + role);
            }

            facade.createUser(newUser);
            JOptionPane.showMessageDialog(this, "User created successfully.");
            refreshUsers();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error creating user: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onEditUser() {
        User selected = getSelectedUser();
        if (selected == null) {
            return;
        }

        JTextField nameField = new JTextField(safe(selected.getFullName()));
        JTextField phoneField = new JTextField(safe(selected.getPhone()));
        JTextField usernameField = new JTextField(safe(selected.getUsername()));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Full Name:"));
        form.add(nameField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Username:"));
        form.add(usernameField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Edit User: " + selected.getId(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            selected.setFullName(nameField.getText().trim());
            selected.setPhone(phoneField.getText().trim());
            selected.setUsername(usernameField.getText().trim());
            facade.updateUser(selected);
            JOptionPane.showMessageDialog(this, "User updated successfully.");
            refreshUsers();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error updating user: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onManagePermissions() {
        User selected = getSelectedUser();
        if (selected == null) {
            return;
        }

        Set<Permission> current = EnumSet.noneOf(Permission.class);
        if (selected.getAllowedPermissions() != null) {
            current.addAll(selected.getAllowedPermissions());
        }
        if (selected.getCustomPermissions() != null) {
            current.addAll(selected.getCustomPermissions());
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 4));
        Map<Permission, JCheckBox> checkBoxes = new EnumMap<>(Permission.class);
        for (Permission p : Permission.values()) {
            JCheckBox cb = new JCheckBox(p.name(), current.contains(p));
            checkBoxes.put(p, cb);
            panel.add(cb);
        }

        int result = JOptionPane.showConfirmDialog(
                this, new JScrollPane(panel),
                "Permissions for " + selected.getFullName(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            Set<Permission> updated = EnumSet.noneOf(Permission.class);
            for (Map.Entry<Permission, JCheckBox> entry : checkBoxes.entrySet()) {
                if (entry.getValue().isSelected()) {
                    updated.add(entry.getKey());
                }
            }
            facade.updateUserPermissions(selected.getId(), updated);
            JOptionPane.showMessageDialog(this, "Permissions updated successfully.");
            refreshUsers();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error updating permissions: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onActivateUser() {
        User selected = getSelectedUser();
        if (selected == null) {
            return;
        }
        if (selected.isActive()) {
            statusLabel.setText("User " + selected.getUsername() + " is already active.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Activate user \"" + selected.getFullName() + "\" (" + selected.getId() + ")?",
                "Confirm Activation",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            facade.activateUser(selected.getId());
            JOptionPane.showMessageDialog(this, "User activated.");
            refreshUsers();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error activating user: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onDeactivateUser() {
        User selected = getSelectedUser();
        if (selected == null) {
            return;
        }
        if (!selected.isActive()) {
            statusLabel.setText("User " + selected.getUsername() + " is already inactive.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Deactivate user \"" + selected.getFullName() + "\" (" + selected.getId() + ")?",
                "Confirm Deactivation",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            facade.deactivateUser(selected.getId());
            JOptionPane.showMessageDialog(this, "User deactivated.");
            refreshUsers();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error deactivating user: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        private final JPanel container = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
        private final JLabel badge = new JLabel();

        StatusBadgeRenderer() {
            badge.setOpaque(true);
            badge.setHorizontalAlignment(SwingConstants.CENTER);
            badge.setFont(UiTheme.font(Font.BOLD, 11));
            badge.setBorder(new EmptyBorder(3, 12, 3, 12));
            container.add(badge);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            String text = value == null ? "" : value.toString();
            boolean active = "Active".equalsIgnoreCase(text);
            badge.setText(text);
            badge.setBackground(active ? new Color(224, 236, 255) : new Color(235, 240, 248));
            badge.setForeground(new Color(44, 82, 160));
            container.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            return container;
        }
    }
}