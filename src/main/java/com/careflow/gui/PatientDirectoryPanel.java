package com.careflow.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.HeadlessException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.careflow.model.Consultation;
import com.careflow.model.Patient;
import com.careflow.pattern.facade.IHospitalFacade;

public class PatientDirectoryPanel extends JPanel {
    private final IHospitalFacade facade;
    private String searchQuery;

    private final JTextField searchField;
    private final DefaultTableModel tableModel;
    private final JTable patientTable;
    private final JLabel feedbackLabel;

    public PatientDirectoryPanel(IHospitalFacade facade) {
        this.facade = facade;
        this.searchQuery = "";

        setLayout(new BorderLayout(14, 14));
        setBackground(UiTheme.BACKGROUND);
        setBorder(new EmptyBorder(18, 18, 18, 18));

        // Top toolbar card
        JPanel toolbar = new UiTheme.Card(UiTheme.TEAL);
        JPanel topRow = new JPanel(new BorderLayout(12, 0));
        topRow.setOpaque(false);

        JPanel searchGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchGroup.setOpaque(false);
        searchField = UiTheme.textField("", 22, "Search by ID, name, or phone");
        JButton searchBtn = UiTheme.button("Search", () -> onSearch(searchField.getText()));
        JButton refreshBtn = UiTheme.secondaryButton("Reset", () -> {
            searchField.setText("");
            this.searchQuery = "";
            refreshTable();
        });
        searchField.addActionListener(e -> onSearch(searchField.getText()));

        searchGroup.add(UiTheme.label("Patients", Font.BOLD, 16, UiTheme.INK));
        searchGroup.add(searchField);
        searchGroup.add(searchBtn);
        searchGroup.add(refreshBtn);

        JPanel actionGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionGroup.setOpaque(false);
        actionGroup.add(UiTheme.button("+ Add Patient", this::onAddPatient));
        actionGroup.add(UiTheme.secondaryButton("Edit Selected", () -> {
            String id = getSelectedPatientId();
            if (id == null) {
                showFeedback("Select a patient first.", true);
                return;
            }
            onEditPatient(id);
        }));
        actionGroup.add(UiTheme.secondaryButton("View History", () -> {
            String id = getSelectedPatientId();
            if (id == null) {
                showFeedback("Select a patient first.", true);
                return;
            }
            onViewPatientHistory(id);
        }));

        topRow.add(searchGroup, BorderLayout.WEST);
        topRow.add(actionGroup, BorderLayout.EAST);
        toolbar.add(topRow, BorderLayout.CENTER);
        add(toolbar, BorderLayout.NORTH);

        // Table card
        tableModel = UiTheme.readOnlyModel("Patient ID", "Full Name", "Phone", "Age");
        patientTable = new JTable(tableModel);
        patientTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(patientTable);
        add(UiTheme.tableCard(UiTheme.label("Patient Directory", Font.BOLD, 14, UiTheme.INK), patientTable),
                BorderLayout.CENTER);

        // Feedback bar
        feedbackLabel = UiTheme.label(" ", Font.PLAIN, 12, UiTheme.MUTED);
        add(feedbackLabel, BorderLayout.SOUTH);

        SwingUtilities.invokeLater(this::refreshTable);
    }

    private String getSelectedPatientId() {
        int viewRow = patientTable.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = patientTable.convertRowIndexToModel(viewRow);
        Object val = tableModel.getValueAt(modelRow, 0);
        return val != null ? val.toString() : null;
    }

    public void refreshTable() {
        try {
            List<Patient> patients = (searchQuery == null || searchQuery.isBlank())
                    ? facade.getAllPatients()
                    : facade.searchPatients(searchQuery);

            tableModel.setRowCount(0);
            if (patients != null) {
                for (Patient p : patients) {
                    if (p == null) continue;
                    tableModel.addRow(new Object[]{
                            p.getId(),
                            p.getFullName(),
                            p.getPhone(),
                            p.getAge()
                    });
                }
            }
            showFeedback("Showing " + tableModel.getRowCount() + " patient(s).", false);
        } catch (RuntimeException ex) {
            showFeedback("Failed to load patients: " + ex.getMessage(), true);
        }
    }

    public void onSearch(String query) {
        this.searchQuery = query != null ? query.trim() : "";
        refreshTable();
    }

    public void onAddPatient() {
        JTextField nameField = UiTheme.textField("", 18, "Full name (letters only)");
        JTextField phoneField = UiTheme.textField("", 18, "e.g. 01012345678");
        JTextField addressField = UiTheme.textField("", 18, "Street, City");
        JTextField dobField = UiTheme.textField("1995-01-01", 18, "YYYY-MM-DD");
        JTextField emergencyField = UiTheme.textField("", 18, "Emergency contact");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(UiTheme.label("Full Name:", Font.BOLD, 12, UiTheme.INK));
        form.add(nameField);
        form.add(UiTheme.label("Phone:", Font.BOLD, 12, UiTheme.INK));
        form.add(phoneField);
        form.add(UiTheme.label("Address:", Font.BOLD, 12, UiTheme.INK));
        form.add(addressField);
        form.add(UiTheme.label("Date of Birth (YYYY-MM-DD):", Font.BOLD, 12, UiTheme.INK));
        form.add(dobField);
        form.add(UiTheme.label("Emergency Contact:", Font.BOLD, 12, UiTheme.INK));
        form.add(emergencyField);

        int res = JOptionPane.showConfirmDialog(
                this, form, "Register New Patient", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String patientId = "P-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            LocalDate dob = LocalDate.parse(dobField.getText().trim());
            Patient patient = new Patient(
                    patientId,
                    nameField.getText().trim(),
                    phoneField.getText().trim(),
                    addressField.getText().trim(),
                    dob,
                    emergencyField.getText().trim()
            );
            facade.registerPatient(patient);
            refreshTable();
            showFeedback("Registered patient " + patientId + ".", false);
        } catch (Exception ex) {
            showFeedback("Registration error: " + ex.getMessage(), true);
        }
    }

    public void onEditPatient(String patientId) {
        try {
            Patient existing = facade.getPatientById(patientId);
            JTextField nameField = UiTheme.textField(existing.getFullName(), 18, "Full name");
            JTextField phoneField = UiTheme.textField(existing.getPhone(), 18, "Phone number");
            JTextField addressField = UiTheme.textField(existing.getAddress(), 18, "Address");
            JTextField emergencyField = UiTheme.textField(existing.getEmergencyContact(), 18, "Emergency contact");

            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
            form.add(UiTheme.label("Patient ID:", Font.BOLD, 12, UiTheme.INK));
            form.add(UiTheme.label(existing.getId(), Font.PLAIN, 13, UiTheme.MUTED));
            form.add(UiTheme.label("Full Name:", Font.BOLD, 12, UiTheme.INK));
            form.add(nameField);
            form.add(UiTheme.label("Phone:", Font.BOLD, 12, UiTheme.INK));
            form.add(phoneField);
            form.add(UiTheme.label("Address:", Font.BOLD, 12, UiTheme.INK));
            form.add(addressField);
            form.add(UiTheme.label("Emergency Contact:", Font.BOLD, 12, UiTheme.INK));
            form.add(emergencyField);

            int res = JOptionPane.showConfirmDialog(
                    this, form, "Edit Patient", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res != JOptionPane.OK_OPTION) {
                return;
            }

            existing.setFullName(nameField.getText().trim());
            existing.setPhone(phoneField.getText().trim());
            existing.setAddress(addressField.getText().trim());
            existing.setEmergencyContact(emergencyField.getText().trim());
            facade.updatePatient(existing);
            refreshTable();
            showFeedback("Updated patient " + patientId + ".", false);
        } catch (HeadlessException ex) {
            showFeedback("Update error: " + ex.getMessage(), true);
        }
    }

    public void onViewPatientHistory(String patientId) {
        try {
            Patient patient = facade.getPatientById(patientId);
            List<Consultation> consultations = facade.getPatientConsultations(patientId);

            StringBuilder sb = new StringBuilder();
            sb.append("Patient: ").append(patient.getFullName()).append(" (").append(patient.getId()).append(")\n");
            sb.append("Phone: ").append(patient.getPhone()).append(" | Age: ").append(patient.getAge()).append("\n");
            sb.append("--------------------------------------------------\n");

            if (consultations == null || consultations.isEmpty()) {
                sb.append("No past consultations found.");
            } else {
                for (Consultation c : consultations) {
                    sb.append("Consultation: ").append(c.getConsultationId())
                            .append(" | Date: ").append(c.getCompletedAt()).append("\n")
                            .append("Diagnosis: ").append(c.getDiagnosis()).append("\n")
                            .append("Symptoms: ").append(c.getSymptoms()).append("\n")
                            .append("Notes: ").append(c.getClinicalNotes()).append("\n")
                            .append("Test Fees: ").append(UiTheme.money(c.getTotalTestFees())).append("\n")
                            .append("--------------------------------------------------\n");
                }
            }

            JTextArea area = new JTextArea(sb.toString(), 16, 48);
            area.setEditable(false);
            area.setFont(UiTheme.font(Font.PLAIN, 13));
            area.setForeground(UiTheme.INK);
            JOptionPane.showMessageDialog(
                    this, new JScrollPane(area), "Medical History — " + patientId, JOptionPane.INFORMATION_MESSAGE);
        } catch (HeadlessException ex) {
            showFeedback("Error loading history: " + ex.getMessage(), true);
        }
    }

    public void showFeedback(String message, boolean isError) {
        feedbackLabel.setText(message != null ? message : " ");
        feedbackLabel.setForeground(isError ? UiTheme.RED : UiTheme.GREEN);
    }
}