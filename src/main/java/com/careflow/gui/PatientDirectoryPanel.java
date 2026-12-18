package com.careflow.gui;

import static com.careflow.gui.UiTheme.BACKGROUND;
import static com.careflow.gui.UiTheme.INK;
import static com.careflow.gui.UiTheme.MUTED;
import static com.careflow.gui.UiTheme.RED;
import static com.careflow.gui.UiTheme.button;
import static com.careflow.gui.UiTheme.label;
import static com.careflow.gui.UiTheme.readOnlyModel;
import static com.careflow.gui.UiTheme.secondaryButton;
import static com.careflow.gui.UiTheme.styleField;
import static com.careflow.gui.UiTheme.styleTable;
import static com.careflow.gui.UiTheme.tableCard;

import com.careflow.exception.HospitalException;
import com.careflow.exception.ValidationException;
import com.careflow.model.Consultation;
import com.careflow.model.Patient;
import com.careflow.pattern.facade.IHospitalFacade;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PatientDirectoryPanel extends JPanel {
    private final IHospitalFacade facade;
    private String searchQuery;

    private final JTextField searchField = UiTheme.textField("", 18, "Search by name, phone or ID");
    private final DefaultTableModel model = readOnlyModel(
            "ID", "Name", "Phone", "Age", "Address", "Allergies", "Status");
    private final JTable table = new JTable(model);
    private final JLabel statusLabel = label(" ", Font.PLAIN, 12, MUTED);

    public PatientDirectoryPanel(IHospitalFacade facade) {
        this.facade = facade;
        this.searchQuery = "";
        buildLayout();
        refreshTable();
    }

    public void refreshTable() {
        try {
            List<Patient> patients = searchQuery.isBlank()
                    ? facade.getAllPatients()
                    : facade.searchPatients(searchQuery);
            model.setRowCount(0);
            for (Patient patient : patients) {
                model.addRow(new Object[]{patient.getId(), patient.getFullName(), patient.getPhone(),
                        patient.getAge(), patient.getAddress(), String.join(", ", patient.getAllergies()),
                        patient.isActive() ? "Active" : "Inactive"});
            }
            showFeedback(patients.size() + " patients shown", false);
        } catch (RuntimeException e) {
            showFeedback("Could not load patients: " + e.getMessage(), true);
        }
    }

    public void onSearch(String query) {
        searchQuery = query == null ? "" : query.trim();
        refreshTable();
    }

    public void onAddPatient() {
        JTextField name = new JTextField();
        JTextField phone = new JTextField();
        JTextField address = new JTextField();
        JTextField birthDate = new JTextField("2000-01-01");
        JTextField emergency = new JTextField();
        JTextField allergies = new JTextField();
        JPanel form = form("Full name", name, "Phone", phone, "Address", address,
                "Date of birth (yyyy-MM-dd)", birthDate, "Emergency contact", emergency,
                "Allergies (comma separated)", allergies);
        if (!confirm(form, "Add Patient")) {
            return;
        }
        runAction(() -> {
            Patient patient = new Patient(nextPatientId(), name.getText().trim(), phone.getText().trim(),
                    address.getText().trim(), parseDate(birthDate.getText()), emergency.getText().trim());
            patient.setAllergies(parseAllergies(allergies.getText()));
            facade.registerPatient(patient);
            refreshTable();
            showFeedback("Registered " + patient.getFullName() + " (" + patient.getId() + ")", false);
        });
    }

    public void onEditPatient(String patientId) {
        if (patientId == null) {
            showFeedback("Select a patient first.", true);
            return;
        }
        Patient patient;
        try {
            patient = facade.getPatientById(patientId);
        } catch (RuntimeException e) {
            showFeedback(e.getMessage(), true);
            return;
        }
        JTextField name = new JTextField(patient.getFullName());
        JTextField phone = new JTextField(patient.getPhone());
        JTextField address = new JTextField(patient.getAddress());
        JTextField emergency = new JTextField(patient.getEmergencyContact());
        JTextField allergies = new JTextField(String.join(", ", patient.getAllergies()));
        JPanel form = form("Full name", name, "Phone", phone, "Address", address,
                "Emergency contact", emergency, "Allergies (comma separated)", allergies);
        if (!confirm(form, "Edit " + patient.getFullName())) {
            return;
        }
        runAction(() -> {
            patient.setFullName(name.getText());
            patient.setPhone(phone.getText());
            patient.setAddress(address.getText());
            patient.setEmergencyContact(emergency.getText());
            patient.setAllergies(parseAllergies(allergies.getText()));
            facade.updatePatient(patient);
            refreshTable();
            showFeedback("Updated " + patient.getFullName(), false);
        });
    }

    public void onViewPatientHistory(String patientId) {
        if (patientId == null) {
            showFeedback("Select a patient first.", true);
            return;
        }
        runAction(() -> {
            List<Consultation> history = facade.getPatientConsultations(patientId);
            StringBuilder text = new StringBuilder();
            for (Consultation consultation : history) {
                text.append(consultation.getCompletedAt() == null ? "" : consultation.getCompletedAt().toLocalDate())
                        .append("  |  ").append(consultation.getDiagnosis())
                        .append("  |  Dr ").append(consultation.getDoctorId())
                        .append(consultation.hasPrescription() ? "  |  Rx " + consultation.getPrescriptionId() : "")
                        .append('\n');
            }
            if (history.isEmpty()) {
                text.append("No consultations recorded.");
            }
            JTextArea area = new JTextArea(text.toString(), 10, 48);
            area.setEditable(false);
            area.setFont(UiTheme.font(Font.PLAIN, 13));
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "History - " + patientId,
                    JOptionPane.PLAIN_MESSAGE);
        });
    }

    public void showFeedback(String message, boolean isError) {
        statusLabel.setForeground(isError ? RED : MUTED);
        statusLabel.setText(message);
    }

    private void buildLayout() {
        setLayout(new BorderLayout(16, 16));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(24, 26, 16, 26));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(searchField);
        actions.add(secondaryButton("Search", () -> onSearch(searchField.getText())));
        actions.add(secondaryButton("Clear", () -> {
            searchField.setText("");
            onSearch("");
        }));
        actions.add(button("+ Add Patient", this::onAddPatient));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(label("Patient Directory", Font.BOLD, 28, INK), BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        styleField(searchField);
        styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        searchField.addActionListener(e -> onSearch(searchField.getText()));

        JPanel card = tableCard(label("Registered patients", Font.BOLD, 15, INK), table);
        JPanel rowButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        rowButtons.setOpaque(false);
        rowButtons.add(secondaryButton("Edit", () -> onEditPatient(selectedId())));
        rowButtons.add(secondaryButton("View History", () -> onViewPatientHistory(selectedId())));
        card.add(rowButtons, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    private String selectedId() {
        int row = table.getSelectedRow();
        return row < 0 ? null : String.valueOf(table.getValueAt(row, 0));
    }

    private String nextPatientId() {
        List<Patient> patients = facade.getAllPatients();
        int next = patients.size() + 1;
        while (true) {
            String candidate = String.format("P-%04d", 1000 + next);
            if (patients.stream().noneMatch(patient -> patient.getId().equals(candidate))) {
                return candidate;
            }
            next++;
        }
    }

    private static JPanel form(Object... labelsAndFields) {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        for (int i = 0; i < labelsAndFields.length; i += 2) {
            form.add(new JLabel((String) labelsAndFields[i]));
            JTextField field = (JTextField) labelsAndFields[i + 1];
            styleField(field);
            form.add(field);
        }
        return form;
    }

    private boolean confirm(JPanel form, String title) {
        return JOptionPane.showConfirmDialog(this, form, title, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new ValidationException("dateOfBirth", "Use the yyyy-MM-dd date format.");
        }
    }

    private static List<String> parseAllergies(String text) {
        List<String> allergies = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return allergies;
        }
        Arrays.stream(text.split(",")).map(String::trim).filter(item -> !item.isEmpty()).forEach(allergies::add);
        return allergies;
    }

    private void runAction(Runnable action) {
        try {
            action.run();
        } catch (HospitalException | IllegalArgumentException e) {
            showFeedback(e.getMessage(), true);
            JOptionPane.showMessageDialog(this, e.getMessage(), "Patients", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException e) {
            showFeedback("Unexpected error: " + e.getMessage(), true);
        }
    }
}