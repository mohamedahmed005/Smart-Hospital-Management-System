package com.careflow.gui;

import static com.careflow.gui.UiTheme.BACKGROUND;
import static com.careflow.gui.UiTheme.INK;
import static com.careflow.gui.UiTheme.MUTED;
import static com.careflow.gui.UiTheme.RED;
import static com.careflow.gui.UiTheme.button;
import static com.careflow.gui.UiTheme.label;
import static com.careflow.gui.UiTheme.money;
import static com.careflow.gui.UiTheme.readOnlyModel;
import static com.careflow.gui.UiTheme.secondaryButton;
import static com.careflow.gui.UiTheme.styleField;
import static com.careflow.gui.UiTheme.styleTable;

import com.careflow.exception.HospitalException;
import com.careflow.exception.ValidationException;
import com.careflow.model.Appointment;
import com.careflow.model.Consultation;
import com.careflow.model.Medication;
import com.careflow.model.Patient;
import com.careflow.model.PrescriptionItem;
import com.careflow.model.TestRequest;
import com.careflow.model.VitalSigns;
import com.careflow.pattern.facade.IHospitalFacade;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class ConsultationPanel extends JPanel {
    private final IHospitalFacade facade;
    private String activeAppointmentId;

    private final List<TestRequest> tests = new ArrayList<>();
    private final List<PrescriptionItem> prescriptionItems = new ArrayList<>();

    private final JTextField appointmentField = UiTheme.textField("", 14, "Appointment ID, e.g. APT-2026-1001");
    private final JLabel patientLabel = label("No appointment loaded", Font.BOLD, 15, INK);
    private final DefaultTableModel historyModel = readOnlyModel("Date", "Diagnosis", "Doctor", "Prescription");
    private final JTextField bloodPressure = new JTextField("120/80");
    private final JTextField heartRate = new JTextField("72");
    private final JTextField temperature = new JTextField("37.0");
    private final JTextField oxygen = new JTextField("98");
    private final JTextArea symptoms = new JTextArea(3, 24);
    private final JTextArea diagnosis = new JTextArea(2, 24);
    private final JTextArea notes = new JTextArea(2, 24);
    private final DefaultTableModel testModel = readOnlyModel("Test", "Fee", "Notes");
    private final DefaultTableModel prescriptionModel = readOnlyModel("Medication", "Dosage", "Frequency", "Duration", "Qty");
    private final JLabel statusLabel = label(" ", Font.PLAIN, 12, MUTED);

    public ConsultationPanel(IHospitalFacade facade) {
        this.facade = facade;
        buildLayout();
    }

    public void loadPatientWorkspace(String appointmentId) {
        runAction(() -> {
            if (appointmentId == null || appointmentId.isBlank()) {
                throw new ValidationException("appointmentId", "Enter an appointment ID.");
            }
            Appointment appointment = facade.getAppointmentsByDate(LocalDate.now()).stream()
                    .filter(candidate -> appointmentId.trim().equals(candidate.getAppointmentId()))
                    .findFirst()
                    .orElseThrow(() -> new ValidationException("appointmentId",
                            "Appointment not found among today's appointments: " + appointmentId));
            loadFor(appointment);
        });
    }

    public void renderPatientSummaryAndHistory(Patient patient, List<Consultation> history) {
        patientLabel.setText(patient.getFullName() + "  |  " + patient.getAge() + " yrs  |  " + patient.getPhone()
                + (patient.getAllergies().isEmpty() ? "" : "  |  Allergies: " + String.join(", ", patient.getAllergies())));
        historyModel.setRowCount(0);
        for (Consultation consultation : history) {
            historyModel.addRow(new Object[]{
                    consultation.getCompletedAt() == null ? "" : consultation.getCompletedAt().toLocalDate(),
                    consultation.getDiagnosis(), consultation.getDoctorId(),
                    consultation.hasPrescription() ? consultation.getPrescriptionId() : "-"});
        }
    }

    public void onStartConsultation(String appointmentId) {
        runAction(() -> {
            if (appointmentId == null || appointmentId.isBlank()) {
                throw new ValidationException("appointmentId", "Enter an appointment ID.");
            }
            Appointment appointment = facade.startConsultation(appointmentId.trim());
            loadFor(appointment);
            statusLabel.setForeground(MUTED);
            statusLabel.setText("Consultation started for " + appointment.getAppointmentId());
        });
    }

    public void onAddTestRequest() {
        JTextField name = new JTextField();
        JTextField fee = new JTextField("0.00");
        JTextField testNotes = new JTextField();
        if (!confirm(form("Test name", name, "Fee", fee, "Notes", testNotes), "Add Test Request")) {
            return;
        }
        runAction(() -> {
            TestRequest test = new TestRequest(String.format("TST-%03d", tests.size() + 1), name.getText().trim(),
                    parseDouble(fee.getText(), "Fee"), testNotes.getText().trim());
            test.validate();
            tests.add(test);
            testModel.addRow(new Object[]{test.getTestName(), money(test.getFee()), test.getNotes()});
        });
    }

    public void onAddPrescriptionItem() {
        runAction(() -> {
            List<Medication> medications = facade.getAllMedications();
            if (medications.isEmpty()) {
                throw new ValidationException("medication", "The pharmacy has no medications yet.");
            }
            JComboBox<String> medicationCombo = new JComboBox<>();
            for (Medication medication : medications) {
                medicationCombo.addItem(medication.getMedicationId() + " - " + medication.getName());
            }
            UiTheme.styleComboBox(medicationCombo, 260);
            JTextField dosage = new JTextField("1 unit");
            JTextField frequency = new JTextField("Every 8 hours");
            JTextField duration = new JTextField("5 days");
            JTextField instructions = new JTextField();
            JTextField quantity = new JTextField("1");
            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
            form.add(new JLabel("Medication"));
            form.add(medicationCombo);
            addRows(form, "Dosage", dosage, "Frequency", frequency, "Duration", duration,
                    "Instructions", instructions, "Quantity", quantity);
            if (!confirm(form, "Add Prescription Item")) {
                return;
            }
            Medication medication = medications.get(medicationCombo.getSelectedIndex());
            PrescriptionItem item = new PrescriptionItem(medication.getMedicationId(), dosage.getText().trim(),
                    frequency.getText().trim(), duration.getText().trim(), instructions.getText().trim(),
                    parseInt(quantity.getText(), "Quantity"));
            prescriptionItems.add(item);
            prescriptionModel.addRow(new Object[]{medication.getName(), item.getDosage(), item.getFrequency(),
                    item.getDuration(), item.getPrescribedQty()});
        });
    }

    public void onCompleteVisit() {
        runAction(() -> {
            if (activeAppointmentId == null) {
                throw new ValidationException("appointmentId", "Start a consultation first.");
            }
            VitalSigns vitals = new VitalSigns(bloodPressure.getText().trim(),
                    parseInt(heartRate.getText(), "Heart rate"),
                    parseDouble(temperature.getText(), "Temperature"),
                    parseInt(oxygen.getText(), "Oxygen saturation"));
            Consultation consultation = facade.completeConsultation(activeAppointmentId, vitals,
                    symptoms.getText(), diagnosis.getText(), notes.getText(),
                    new ArrayList<>(tests), new ArrayList<>(prescriptionItems));
            statusLabel.setForeground(MUTED);
            statusLabel.setText("Consultation " + consultation.getConsultationId() + " completed");
            resetForm();
        });
    }

    public void showValidationError(String message) {
        statusLabel.setForeground(RED);
        statusLabel.setText(message);
        JOptionPane.showMessageDialog(this, message, "Consultation", JOptionPane.ERROR_MESSAGE);
    }

    private void loadFor(Appointment appointment) {
        activeAppointmentId = appointment.getAppointmentId();
        appointmentField.setText(activeAppointmentId);
        Patient patient = facade.getPatientById(appointment.getPatientId());
        renderPatientSummaryAndHistory(patient, facade.getPatientConsultations(patient.getId()));
    }

    private void buildLayout() {
        setLayout(new BorderLayout(16, 16));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(24, 26, 16, 26));

        styleField(appointmentField);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(appointmentField);
        actions.add(secondaryButton("Load", () -> loadPatientWorkspace(appointmentField.getText())));
        actions.add(button("Start Consultation", () -> onStartConsultation(appointmentField.getText())));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(label("Consultation", Font.BOLD, 28, INK), BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JTable historyTable = new JTable(historyModel);
        styleTable(historyTable);
        JPanel historyCard = UiTheme.tableCard(patientLabel, historyTable);

        JPanel vitals = new JPanel(new GridLayout(0, 4, 8, 8));
        vitals.setOpaque(false);
        addRows(vitals, "Blood pressure", bloodPressure, "Heart rate", heartRate,
                "Temperature", temperature, "Oxygen %", oxygen);

        JPanel texts = new JPanel(new GridLayout(0, 1, 0, 6));
        texts.setOpaque(false);
        texts.add(areaRow("Symptoms", symptoms));
        texts.add(areaRow("Diagnosis", diagnosis));
        texts.add(areaRow("Clinical notes", notes));

        JTable testTable = new JTable(testModel);
        JTable prescriptionTable = new JTable(prescriptionModel);
        styleTable(testTable);
        styleTable(prescriptionTable);
        JPanel testCard = UiTheme.tableCard(label("Test requests", Font.BOLD, 14, INK), testTable);
        testCard.add(secondaryButton("+ Add Test", this::onAddTestRequest), BorderLayout.SOUTH);
        JPanel rxCard = UiTheme.tableCard(label("Prescription", Font.BOLD, 14, INK), prescriptionTable);
        rxCard.add(secondaryButton("+ Add Medication", this::onAddPrescriptionItem), BorderLayout.SOUTH);
        JPanel lists = new JPanel(new GridLayout(1, 2, 12, 0));
        lists.setOpaque(false);
        lists.add(testCard);
        lists.add(rxCard);

        JPanel formTop = new JPanel(new BorderLayout(0, 8));
        formTop.setOpaque(false);
        formTop.add(vitals, BorderLayout.NORTH);
        formTop.add(texts, BorderLayout.CENTER);

        JPanel formCard = new UiTheme.Card(null);
        formCard.add(formTop, BorderLayout.NORTH);
        formCard.add(lists, BorderLayout.CENTER);
        formCard.add(button("Complete Visit", this::onCompleteVisit), BorderLayout.SOUTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 16, 0));
        center.setOpaque(false);
        center.add(historyCard);
        center.add(formCard);
        add(center, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    private JPanel areaRow(String title, JTextArea area) {
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(UiTheme.font(Font.PLAIN, 13));
        area.setBorder(UiTheme.inputBorder(UiTheme.BORDER));
        JPanel row = new JPanel(new BorderLayout(0, 2));
        row.setOpaque(false);
        row.add(label(title, Font.BOLD, 12, MUTED), BorderLayout.NORTH);
        row.add(new JScrollPane(area), BorderLayout.CENTER);
        return row;
    }

    private void resetForm() {
        activeAppointmentId = null;
        tests.clear();
        prescriptionItems.clear();
        testModel.setRowCount(0);
        prescriptionModel.setRowCount(0);
        symptoms.setText("");
        diagnosis.setText("");
        notes.setText("");
        patientLabel.setText("No appointment loaded");
        historyModel.setRowCount(0);
        appointmentField.setText("");
    }

    private static void addRows(JPanel panel, Object... labelsAndFields) {
        for (int i = 0; i < labelsAndFields.length; i += 2) {
            panel.add(new JLabel((String) labelsAndFields[i]));
            JTextField field = (JTextField) labelsAndFields[i + 1];
            styleField(field);
            panel.add(field);
        }
    }

    private static JPanel form(Object... labelsAndFields) {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        addRows(form, labelsAndFields);
        return form;
    }

    private boolean confirm(JPanel form, String title) {
        return JOptionPane.showConfirmDialog(this, form, title, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private static int parseInt(String text, String fieldName) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName, fieldName + " must be a whole number.");
        }
    }

    private static double parseDouble(String text, String fieldName) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName, fieldName + " must be a number.");
        }
    }

    private void runAction(Runnable action) {
        try {
            action.run();
        } catch (HospitalException | IllegalArgumentException e) {
            showValidationError(e.getMessage());
        } catch (RuntimeException e) {
            showValidationError("Unexpected error: " + e.getMessage());
        }
    }
}