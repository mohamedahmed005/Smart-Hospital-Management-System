package com.careflow.gui;

import com.careflow.model.Department;
import com.careflow.model.Doctor;
import com.careflow.model.Permission;
import com.careflow.model.User;
import com.careflow.model.WorkingHours;
import com.careflow.pattern.facade.IHospitalFacade;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class DoctorDepartmentPanel extends JPanel {
    private final IHospitalFacade facade;
    private String selectedDepartmentId;

    private final DefaultTableModel deptTableModel;
    private final JTable deptTable;
    private final DefaultTableModel doctorTableModel;
    private final JTable doctorTable;
    private final JLabel feedbackLabel;

    public DoctorDepartmentPanel(IHospitalFacade facade) {
        this.facade = facade;
        setLayout(new BorderLayout(0, 14));
        setBackground(UiTheme.BACKGROUND);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        feedbackLabel = UiTheme.label("Ready", Font.PLAIN, 12, UiTheme.MUTED);

        deptTableModel = UiTheme.readOnlyModel("Dept ID", "Name", "Status");
        deptTable = new JTable(deptTableModel);
        UiTheme.styleTable(deptTable);
        deptTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        deptTable.getColumnModel().getColumn(2).setCellRenderer(new UiTheme.StatusRenderer());

        doctorTableModel = UiTheme.readOnlyModel("ID", "Full Name", "Specialty", "Dept ID", "Fee", "Slot (min)", "Status");
        doctorTable = new JTable(doctorTableModel);
        UiTheme.styleTable(doctorTable);
        doctorTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        doctorTable.getColumnModel().getColumn(6).setCellRenderer(new UiTheme.StatusRenderer());

        deptTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = deptTable.getSelectedRow();
                if (row >= 0) {
                    int modelRow = deptTable.convertRowIndexToModel(row);
                    selectedDepartmentId = String.valueOf(deptTableModel.getValueAt(modelRow, 0));
                    loadDoctorsTable(selectedDepartmentId);
                }
            }
        });

        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        add(feedbackLabel, BorderLayout.SOUTH);

        refreshDepartmentsAndDoctors();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);
        titleBox.add(UiTheme.label("Doctors & Departments", Font.BOLD, 20, UiTheme.INK));
        titleBox.add(UiTheme.label("Manage hospital departments, doctor profiles, working schedules, and user permissions.",
                Font.PLAIN, 12, UiTheme.MUTED));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(UiTheme.secondaryButton("Show All Doctors", () -> {
            selectedDepartmentId = null;
            deptTable.clearSelection();
            loadDoctorsTable(null);
        }));
        actions.add(UiTheme.secondaryButton("Refresh", this::refreshDepartmentsAndDoctors));
        actions.add(UiTheme.button("Manage Users & Permissions", this::onManageUsersAndPermissions));

        header.add(titleBox, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JSplitPane buildContent() {
        JPanel deptCard = UiTheme.tableCard(UiTheme.label("Departments", Font.BOLD, 14, UiTheme.INK), deptTable);
        JPanel deptActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        deptActions.setOpaque(false);
        deptActions.add(UiTheme.button("Add Dept", this::onAddDepartment));
        deptActions.add(UiTheme.secondaryButton("Update Dept", () -> {
            String deptId = getSelectedDepartmentId();
            if (deptId == null) {
                showMessage("Please select a department first.", true);
                return;
            }
            onUpdateDepartment(deptId);
        }));
        deptCard.add(deptActions, BorderLayout.SOUTH);

        JPanel docCard = UiTheme.tableCard(UiTheme.label("Doctors", Font.BOLD, 14, UiTheme.INK), doctorTable);
        JPanel docActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        docActions.setOpaque(false);
        docActions.add(UiTheme.button("Add Doctor", this::onAddDoctor));
        docActions.add(UiTheme.secondaryButton("Edit Doctor", () -> {
            String docId = getSelectedDoctorId();
            if (docId == null) {
                showMessage("Please select a doctor first.", true);
                return;
            }
            onEditDoctor(docId);
        }));
        docActions.add(UiTheme.secondaryButton("Working Schedule", () -> {
            String docId = getSelectedDoctorId();
            if (docId == null) {
                showMessage("Please select a doctor first.", true);
                return;
            }
            onConfigureWorkingSchedule(docId);
        }));
        docActions.add(UiTheme.secondaryButton("Deactivate", () -> {
            String docId = getSelectedDoctorId();
            if (docId == null) {
                showMessage("Please select a doctor first.", true);
                return;
            }
            onDeactivateDoctor(docId);
        }));
        docCard.add(docActions, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, deptCard, docCard);
        split.setResizeWeight(0.35);
        split.setBorder(null);
        split.setOpaque(false);
        split.setDividerSize(10);
        return split;
    }

    public void refreshDepartmentsAndDoctors() {
        try {
            deptTableModel.setRowCount(0);
            List<Department> departments = facade.getAllDepartments();
            for (Department dept : departments) {
                String status = dept.isActive() ? "COMPLETE" : "CANCELLED";
                deptTableModel.addRow(new Object[]{
                        dept.getDepartmentId(),
                        dept.getName(),
                        dept.isActive() ? "ACTIVE" : "INACTIVE"
                });
            }
            loadDoctorsTable(selectedDepartmentId);
            showMessage("Loaded " + departments.size() + " departments.", false);
        } catch (RuntimeException ex) {
            showMessage("Error loading data: " + ex.getMessage(), true);
        }
    }

    private void loadDoctorsTable(String deptId) {
        doctorTableModel.setRowCount(0);
        List<Doctor> doctors;
        if (deptId != null && !deptId.isBlank()) {
            doctors = facade.getDoctorsByDepartment(deptId);
        } else {
            doctors = facade.getAllDoctors();
        }
        for (Doctor doc : doctors) {
            doctorTableModel.addRow(new Object[]{
                    doc.getId(),
                    doc.getFullName(),
                    doc.getSpecialty(),
                    doc.getDepartmentId(),
                    UiTheme.money(doc.getConsultationFee()),
                    doc.getSlotDurationMinutes(),
                    doc.isActive() ? "ACTIVE" : "INACTIVE"
            });
        }
    }

    public void onAddDepartment() {
        JTextField idField = UiTheme.textField("", 16, "Department ID");
        JTextField nameField = UiTheme.textField("", 16, "Department Name (letters only)");

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Department ID:"));
        form.add(idField);
        form.add(new JLabel("Department Name:"));
        form.add(nameField);

        int result = JOptionPane.showConfirmDialog(this, form, "Add Department", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            Department dept = new Department(idField.getText(), nameField.getText());
            facade.addDepartment(dept);
            refreshDepartmentsAndDoctors();
            showMessage("Department added successfully.", false);
        } catch (RuntimeException ex) {
            showMessage(ex.getMessage(), true);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void onUpdateDepartment(String deptId) {
        Department existing = null;
        for (Department d : facade.getAllDepartments()) {
            if (d.getDepartmentId().equals(deptId)) {
                existing = d;
                break;
            }
        }
        if (existing == null) {
            showMessage("Department not found.", true);
            return;
        }

        JTextField nameField = UiTheme.textField(existing.getName(), 16, "Department Name");
        JCheckBox activeBox = new JCheckBox("Active", existing.isActive());

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Department Name:"));
        form.add(nameField);
        form.add(new JLabel("Status:"));
        form.add(activeBox);

        int result = JOptionPane.showConfirmDialog(this, form, "Update Department: " + deptId, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            existing.setName(nameField.getText());
            existing.setActive(activeBox.isSelected());
            facade.updateDepartment(existing);
            refreshDepartmentsAndDoctors();
            showMessage("Department updated successfully.", false);
        } catch (RuntimeException ex) {
            showMessage(ex.getMessage(), true);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void onAddDoctor() {
        List<Department> departments = facade.getAllDepartments();
        if (departments.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please add a department first.", "No Departments", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField idField = UiTheme.textField("", 16, "Doctor ID");
        JTextField nameField = UiTheme.textField("", 16, "Full Name");
        JTextField phoneField = UiTheme.textField("", 16, "Phone");
        JTextField userField = UiTheme.textField("", 16, "Username");
        JPasswordField passField = new JPasswordField(16);
        JTextField specField = UiTheme.textField("", 16, "Specialty (letters only)");
        JComboBox<String> deptCombo = new JComboBox<>();
        for (Department d : departments) {
            deptCombo.addItem(d.getDepartmentId());
        }
        JTextField feeField = UiTheme.textField("200", 16, "Consultation Fee");
        JTextField slotField = UiTheme.textField("30", 16, "Slot Duration (minutes)");

        JPanel form = new JPanel(new GridLayout(9, 2, 8, 6));
        form.add(new JLabel("Doctor ID:"));
        form.add(idField);
        form.add(new JLabel("Full Name:"));
        form.add(nameField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Username:"));
        form.add(userField);
        form.add(new JLabel("Password:"));
        form.add(passField);
        form.add(new JLabel("Specialty:"));
        form.add(specField);
        form.add(new JLabel("Department ID:"));
        form.add(deptCombo);
        form.add(new JLabel("Consultation Fee:"));
        form.add(feeField);
        form.add(new JLabel("Slot Duration (min):"));
        form.add(slotField);

        int result = JOptionPane.showConfirmDialog(this, form, "Add Doctor", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            double fee = Double.parseDouble(feeField.getText().trim());
            int slotMin = Integer.parseInt(slotField.getText().trim());
            String password = new String(passField.getPassword());
            Doctor doctor = new Doctor(
                    idField.getText().trim(),
                    nameField.getText().trim(),
                    phoneField.getText().trim(),
                    userField.getText().trim(),
                    password,
                    specField.getText().trim(),
                    String.valueOf(deptCombo.getSelectedItem()),
                    fee,
                    slotMin
            );
            facade.addDoctor(doctor);
            refreshDepartmentsAndDoctors();
            showMessage("Doctor added successfully.", false);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Fee and Slot Duration must be valid numbers.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ex) {
            showMessage(ex.getMessage(), true);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void onEditDoctor(String doctorId) {
        Doctor existing = findDoctorById(doctorId);
        if (existing == null) {
            showMessage("Doctor not found.", true);
            return;
        }

        JTextField nameField = UiTheme.textField(existing.getFullName(), 16, "Full Name");
        JTextField phoneField = UiTheme.textField(existing.getPhone(), 16, "Phone");
        JTextField specField = UiTheme.textField(existing.getSpecialty(), 16, "Specialty");
        JComboBox<String> deptCombo = new JComboBox<>();
        for (Department d : facade.getAllDepartments()) {
            deptCombo.addItem(d.getDepartmentId());
        }
        deptCombo.setSelectedItem(existing.getDepartmentId());
        JTextField feeField = UiTheme.textField(String.valueOf(existing.getConsultationFee()), 16, "Fee");
        JTextField slotField = UiTheme.textField(String.valueOf(existing.getSlotDurationMinutes()), 16, "Slot (min)");

        JPanel form = new JPanel(new GridLayout(6, 2, 8, 6));
        form.add(new JLabel("Full Name:"));
        form.add(nameField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Specialty:"));
        form.add(specField);
        form.add(new JLabel("Department ID:"));
        form.add(deptCombo);
        form.add(new JLabel("Consultation Fee:"));
        form.add(feeField);
        form.add(new JLabel("Slot Duration (min):"));
        form.add(slotField);

        int result = JOptionPane.showConfirmDialog(this, form, "Edit Doctor: " + doctorId, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            existing.setFullName(nameField.getText().trim());
            existing.setPhone(phoneField.getText().trim());
            existing.setSpecialty(specField.getText().trim());
            existing.setDepartmentId(String.valueOf(deptCombo.getSelectedItem()));
            existing.setConsultationFee(Double.parseDouble(feeField.getText().trim()));
            existing.setSlotDurationMinutes(Integer.parseInt(slotField.getText().trim()));
            facade.updateDoctor(existing);
            refreshDepartmentsAndDoctors();
            showMessage("Doctor updated successfully.", false);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Fee and Slot Duration must be valid numbers.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ex) {
            showMessage(ex.getMessage(), true);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void onDeactivateDoctor(String doctorId) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Deactivate doctor " + doctorId + "?",
                "Confirm Deactivation",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            facade.deactivateDoctor(doctorId);
            refreshDepartmentsAndDoctors();
            showMessage("Doctor deactivated.", false);
        } catch (RuntimeException ex) {
            showMessage(ex.getMessage(), true);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void onConfigureWorkingSchedule(String doctorId) {
        Doctor doctor = findDoctorById(doctorId);
        if (doctor == null) {
            showMessage("Doctor not found.", true);
            return;
        }

        List<WorkingHours> workingList = new ArrayList<>();
        if (doctor.getWorkingSchedule() != null) {
            workingList.addAll(doctor.getWorkingSchedule());
        }

        DefaultTableModel schedModel = UiTheme.readOnlyModel("Day", "Start Time", "End Time");
        JTable schedTable = new JTable(schedModel);
        UiTheme.styleTable(schedTable);
        for (WorkingHours wh : workingList) {
            schedModel.addRow(new Object[]{wh.getDayOfWeek(), wh.getStartTime(), wh.getEndTime()});
        }

        JComboBox<DayOfWeek> dayCombo = new JComboBox<>(DayOfWeek.values());
        JTextField startField = UiTheme.textField("09:00", 6, "HH:mm");
        JTextField endField = UiTheme.textField("17:00", 6, "HH:mm");
        JTextField feeField = UiTheme.textField(String.valueOf(doctor.getConsultationFee()), 8, "Fee");
        JTextField slotField = UiTheme.textField(String.valueOf(doctor.getSlotDurationMinutes()), 6, "Minutes");

        JButton addShiftBtn = new JButton("Add Shift");
        addShiftBtn.addActionListener(e -> {
            try {
                DayOfWeek day = (DayOfWeek) dayCombo.getSelectedItem();
                LocalTime start = LocalTime.parse(startField.getText().trim());
                LocalTime end = LocalTime.parse(endField.getText().trim());
                WorkingHours wh = new WorkingHours(day, start, end);
                for (WorkingHours existing : workingList) {
                    if (existing.overlaps(wh)) {
                        throw new IllegalArgumentException("This shift overlaps with an existing shift.");
                    }
                }
                workingList.add(wh);
                schedModel.addRow(new Object[]{wh.getDayOfWeek(), wh.getStartTime(), wh.getEndTime()});
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, "Invalid shift: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton removeShiftBtn = new JButton("Remove Selected");
        removeShiftBtn.addActionListener(e -> {
            int row = schedTable.getSelectedRow();
            if (row >= 0) {
                int modelRow = schedTable.convertRowIndexToModel(row);
                workingList.remove(modelRow);
                schedModel.removeRow(modelRow);
            }
        });

        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        addRow.add(new JLabel("Day:"));
        addRow.add(dayCombo);
        addRow.add(new JLabel("Start (HH:mm):"));
        addRow.add(startField);
        addRow.add(new JLabel("End (HH:mm):"));
        addRow.add(endField);
        addRow.add(addShiftBtn);
        addRow.add(removeShiftBtn);

        JPanel metaRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        metaRow.add(new JLabel("Consultation Fee:"));
        metaRow.add(feeField);
        metaRow.add(new JLabel("Slot Duration (min):"));
        metaRow.add(slotField);

        JPanel container = new JPanel(new BorderLayout(0, 8));
        container.setPreferredSize(new Dimension(640, 320));
        container.add(metaRow, BorderLayout.NORTH);
        container.add(new JScrollPane(schedTable), BorderLayout.CENTER);
        container.add(addRow, BorderLayout.SOUTH);

        int result = JOptionPane.showConfirmDialog(this, container, "Working Schedule — " + doctor.getFullName(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            double fee = Double.parseDouble(feeField.getText().trim());
            int slotMin = Integer.parseInt(slotField.getText().trim());
            facade.configureWorkingSchedule(doctorId, workingList, slotMin, fee);
            refreshDepartmentsAndDoctors();
            showMessage("Working schedule updated.", false);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Fee and Slot Duration must be valid numbers.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ex) {
            showMessage(ex.getMessage(), true);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void onManageUsersAndPermissions() {
        List<User> users;
        try {
            users = facade.getAllUsers();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (users.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No users found.", "Users", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JComboBox<String> userCombo = new JComboBox<>();
        for (User u : users) {
            userCombo.addItem(u.getId() + " — " + u.getUsername() + " (" + u.getRole() + ")");
        }

        JPanel permsPanel = new JPanel(new GridLayout(0, 2, 8, 4));
        Permission[] allPermissions = Permission.values();
        JCheckBox[] boxes = new JCheckBox[allPermissions.length];
        for (int i = 0; i < allPermissions.length; i++) {
            boxes[i] = new JCheckBox(allPermissions[i].name());
            UiTheme.styleCheckBox(boxes[i]);
            permsPanel.add(boxes[i]);
        }

        Runnable loadSelected = () -> {
            int idx = userCombo.getSelectedIndex();
            if (idx < 0 || idx >= users.size()) {
                return;
            }
            User selected = users.get(idx);
            Set<Permission> custom = selected.getCustomPermissions();
            for (int i = 0; i < allPermissions.length; i++) {
                boxes[i].setSelected(custom != null && custom.contains(allPermissions[i]));
            }
        };
        userCombo.addActionListener(e -> loadSelected.run());
        loadSelected.run();

        JPanel container = new JPanel(new BorderLayout(0, 10));
        container.add(userCombo, BorderLayout.NORTH);
        container.add(new JScrollPane(permsPanel), BorderLayout.CENTER);
        container.setPreferredSize(new Dimension(480, 320));

        int result = JOptionPane.showConfirmDialog(this, container, "Manage User Custom Permissions",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            User selected = users.get(userCombo.getSelectedIndex());
            Set<Permission> updated = new HashSet<>();
            for (int i = 0; i < allPermissions.length; i++) {
                if (boxes[i].isSelected()) {
                    updated.add(allPermissions[i]);
                }
            }
            facade.updateUserPermissions(selected.getId(), updated);
            showMessage("Permissions updated for " + selected.getUsername() + ".", false);
        } catch (RuntimeException ex) {
            showMessage(ex.getMessage(), true);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getSelectedDepartmentId() {
        int row = deptTable.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return String.valueOf(deptTableModel.getValueAt(deptTable.convertRowIndexToModel(row), 0));
    }

    private String getSelectedDoctorId() {
        int row = doctorTable.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return String.valueOf(doctorTableModel.getValueAt(doctorTable.convertRowIndexToModel(row), 0));
    }

    private Doctor findDoctorById(String doctorId) {
        for (Doctor d : facade.getAllDoctors()) {
            if (d.getId().equals(doctorId)) {
                return d;
            }
        }
        return null;
    }

    private void showMessage(String msg, boolean isError) {
        feedbackLabel.setText(msg != null ? msg : " ");
        feedbackLabel.setForeground(isError ? UiTheme.RED : UiTheme.MUTED);
    }
}