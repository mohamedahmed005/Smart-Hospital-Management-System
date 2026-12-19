package com.careflow.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import com.careflow.model.Appointment;
import com.careflow.model.Consultation;
import com.careflow.model.Patient;
import com.careflow.model.PrescriptionItem;
import com.careflow.model.TestRequest;
import com.careflow.model.VitalSigns;
import com.careflow.pattern.facade.IHospitalFacade;

public class ConsultationPanel extends JPanel {
    private final IHospitalFacade facade;
    private String activeAppointmentId;

    private final JTextField appointmentIdField;
    private final JTextArea patientHistoryArea;

    private final JTextField bpField;
    private final JTextField hrField;
    private final JTextField tempField;
    private final JTextField spo2Field;
    private final JTextField symptomsField;
    private final JTextField diagnosisField;
    private final JTextArea notesArea;

    private final List<TestRequest> pendingTests = new ArrayList<>();
    private final DefaultListModel<String> testsListModel = new DefaultListModel<>();

    private final List<PrescriptionItem> pendingRxItems = new ArrayList<>();
    private final DefaultListModel<String> rxListModel = new DefaultListModel<>();

    public ConsultationPanel(IHospitalFacade facade) {
        this.facade = facade;

        setLayout(new BorderLayout(14, 14));
        setBackground(UiTheme.BACKGROUND);
        setBorder(new EmptyBorder(18, 18, 18, 18));

        // Top bar card
        JPanel topCard = new UiTheme.Card(UiTheme.BLUE);
        JPanel topControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        topControls.setOpaque(false);
        appointmentIdField = UiTheme.textField("", 18, "Enter Appointment ID");

        topControls.add(UiTheme.label("Consultation Workspace", Font.BOLD, 16, UiTheme.INK));
        topControls.add(UiTheme.label("Appointment ID:", Font.PLAIN, 13, UiTheme.MUTED));
        topControls.add(appointmentIdField);
        topControls.add(UiTheme.button("Start Consultation", () -> onStartConsultation(appointmentIdField.getText().trim())));
        topControls.add(UiTheme.secondaryButton("Load Workspace", () -> loadPatientWorkspace(appointmentIdField.getText().trim())));
        topCard.add(topControls, BorderLayout.CENTER);
        add(topCard, BorderLayout.NORTH);

        // Left: Patient Summary & History card
        JPanel leftCard = new UiTheme.Card(null);
        leftCard.add(UiTheme.label("Patient Summary & History", Font.BOLD, 14, UiTheme.INK), BorderLayout.NORTH);
        patientHistoryArea = new JTextArea();
        patientHistoryArea.setEditable(false);
        patientHistoryArea.setLineWrap(true);
        patientHistoryArea.setWrapStyleWord(true);
        patientHistoryArea.setFont(UiTheme.font(Font.PLAIN, 13));
        patientHistoryArea.setForeground(UiTheme.INK);
        JScrollPane leftScroll = new JScrollPane(patientHistoryArea);
        leftScroll.setBorder(null);
        leftCard.add(leftScroll, BorderLayout.CENTER);

        // Right: Active Consultation Form card
        JPanel rightCard = new UiTheme.Card(null);
        rightCard.add(UiTheme.label("Clinical Assessment", Font.BOLD, 14, UiTheme.INK), BorderLayout.NORTH);

        JPanel fieldsGrid = new JPanel(new GridLayout(0, 2, 8, 8));
        fieldsGrid.setOpaque(false);
        bpField = UiTheme.textField("120/80", 12, "Systolic/Diastolic");
        hrField = UiTheme.textField("75", 12, "Beats per minute");
        tempField = UiTheme.textField("37.0", 12, "Celsius");
        spo2Field = UiTheme.textField("98", 12, "Oxygen saturation %");
        symptomsField = UiTheme.textField("", 20, "Patient symptoms");
        diagnosisField = UiTheme.textField("", 20, "Primary diagnosis");

        fieldsGrid.add(UiTheme.label("Blood Pressure:", Font.BOLD, 12, UiTheme.MUTED));
        fieldsGrid.add(bpField);
        fieldsGrid.add(UiTheme.label("Heart Rate (bpm):", Font.BOLD, 12, UiTheme.MUTED));
        fieldsGrid.add(hrField);
        fieldsGrid.add(UiTheme.label("Temperature (°C):", Font.BOLD, 12, UiTheme.MUTED));
        fieldsGrid.add(tempField);
        fieldsGrid.add(UiTheme.label("SpO2 (%):", Font.BOLD, 12, UiTheme.MUTED));
        fieldsGrid.add(spo2Field);
        fieldsGrid.add(UiTheme.label("Symptoms:", Font.BOLD, 12, UiTheme.MUTED));
        fieldsGrid.add(symptomsField);
        fieldsGrid.add(UiTheme.label("Diagnosis:", Font.BOLD, 12, UiTheme.MUTED));
        fieldsGrid.add(diagnosisField);

        notesArea = new JTextArea(3, 20);
        notesArea.setFont(UiTheme.font(Font.PLAIN, 13));
        notesArea.setForeground(UiTheme.INK);
        notesArea.setBorder(UiTheme.inputBorder(UiTheme.BORDER));

        JPanel notesPanel = new JPanel(new BorderLayout(0, 4));
        notesPanel.setOpaque(false);
        notesPanel.add(UiTheme.label("Clinical Notes:", Font.BOLD, 12, UiTheme.MUTED), BorderLayout.NORTH);
        notesPanel.add(new JScrollPane(notesArea), BorderLayout.CENTER);

        JPanel listsRow = new JPanel(new GridLayout(1, 2, 10, 0));
        listsRow.setOpaque(false);
        JList<String> testsList = new JList<>(testsListModel);
        testsList.setFont(UiTheme.font(Font.PLAIN, 12));
        JPanel testsBox = new JPanel(new BorderLayout(0, 4));
        testsBox.setOpaque(false);
        testsBox.add(UiTheme.label("Test Requests", Font.BOLD, 12, UiTheme.MUTED), BorderLayout.NORTH);
        testsBox.add(new JScrollPane(testsList), BorderLayout.CENTER);

        JList<String> rxList = new JList<>(rxListModel);
        rxList.setFont(UiTheme.font(Font.PLAIN, 12));
        JPanel rxBox = new JPanel(new BorderLayout(0, 4));
        rxBox.setOpaque(false);
        rxBox.add(UiTheme.label("Prescription Items", Font.BOLD, 12, UiTheme.MUTED), BorderLayout.NORTH);
        rxBox.add(new JScrollPane(rxList), BorderLayout.CENTER);

        listsRow.add(testsBox);
        listsRow.add(rxBox);

        JPanel centerBody = new JPanel(new BorderLayout(0, 10));
        centerBody.setOpaque(false);
        centerBody.add(fieldsGrid, BorderLayout.NORTH);
        centerBody.add(notesPanel, BorderLayout.CENTER);
        centerBody.add(listsRow, BorderLayout.SOUTH);
        rightCard.add(centerBody, BorderLayout.CENTER);

        JPanel footerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footerActions.setOpaque(false);
        footerActions.add(UiTheme.secondaryButton("+ Add Test", this::onAddTestRequest));
        footerActions.add(UiTheme.secondaryButton("+ Add Prescription", this::onAddPrescriptionItem));
        footerActions.add(UiTheme.button("Complete Visit", this::onCompleteVisit));
        rightCard.add(footerActions, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftCard, rightCard);
        split.setDividerLocation(360);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);
    }

    public void loadPatientWorkspace(String appointmentId) {
        if (appointmentId == null || appointmentId.isBlank()) {
            showValidationError("Please enter an appointment ID.");
            return;
        }
        try {
            this.activeAppointmentId = appointmentId;
            this.appointmentIdField.setText(appointmentId);

            Appointment target = null;
            List<Appointment> today = facade.getAppointmentsByDate(LocalDate.now());
            if (today != null) {
                for (Appointment a : today) {
                    if (a != null && appointmentId.equals(a.getAppointmentId())) {
                        target = a;
                        break;
                    }
                }
            }
            if (target == null) {
                patientHistoryArea.setText("Active Appointment: " + appointmentId
                        + "\n(Start consultation or select a today's appointment to view history.)");
                return;
            }
            Patient patient = facade.getPatientById(target.getPatientId());
            List<Consultation> history = facade.getPatientConsultations(patient.getId());
            renderPatientSummaryAndHistory(patient, history);
        } catch (Exception ex) {
            showValidationError("Failed to load workspace: " + ex.getMessage());
        }
    }

    public void renderPatientSummaryAndHistory(Patient patient, List<Consultation> history) {
        StringBuilder sb = new StringBuilder();
        if (patient != null) {
            sb.append("Patient: ").append(patient.getFullName()).append(" (").append(patient.getId()).append(")\n");
            sb.append("Phone: ").append(patient.getPhone()).append(" | Age: ").append(patient.getAge()).append("\n");
        }
        sb.append("----------------------------------------\n");
        if (history == null || history.isEmpty()) {
            sb.append("No past consultations recorded.");
        } else {
            for (Consultation c : history) {
                sb.append("• ").append(c.getConsultationId())
                        .append(" (").append(c.getCompletedAt()).append(")\n")
                        .append("  Diagnosis: ").append(c.getDiagnosis()).append("\n")
                        .append("  Symptoms: ").append(c.getSymptoms()).append("\n\n");
            }
        }
        patientHistoryArea.setText(sb.toString());
    }

    public void onStartConsultation(String appointmentId) {
        if (appointmentId == null || appointmentId.isBlank()) {
            showValidationError("Appointment ID is required.");
            return;
        }
        try {
            Appointment started = facade.startConsultation(appointmentId);
            this.activeAppointmentId = started.getAppointmentId();
            Patient patient = facade.getPatientById(started.getPatientId());
            List<Consultation> history = facade.getPatientConsultations(patient.getId());
            renderPatientSummaryAndHistory(patient, history);
            JOptionPane.showMessageDialog(this, "Consultation started for " + appointmentId);
        } catch (RuntimeException ex) {
            // IllegalArgumentException (not found) / IllegalStateException (not checked in yet) / HospitalException
            showValidationError("Could not start consultation: " + ex.getMessage());
        }
    }

    public void onAddTestRequest() {
        JTextField nameField = UiTheme.textField("", 18, "Test name");
        JTextField feeField = UiTheme.textField("150.0", 18, "Fee in EGP");
        JTextField notesField = UiTheme.textField("", 18, "Optional notes");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(UiTheme.label("Test Name:", Font.BOLD, 12, UiTheme.INK));
        form.add(nameField);
        form.add(UiTheme.label("Fee (EGP):", Font.BOLD, 12, UiTheme.INK));
        form.add(feeField);
        form.add(UiTheme.label("Notes:", Font.BOLD, 12, UiTheme.INK));
        form.add(notesField);

        int res = JOptionPane.showConfirmDialog(
                this, form, "Add Test Request", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String testId = "TST-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            double fee = Double.parseDouble(feeField.getText().trim());
            TestRequest test = new TestRequest(testId, nameField.getText().trim(), fee, notesField.getText().trim());
            test.validate();
            pendingTests.add(test);
            testsListModel.addElement(test.getTestName() + " — " + UiTheme.money(test.getFee()));
        } catch (NumberFormatException ex) {
            showValidationError("Fee must be a valid number (e.g. 150.0).");
        } catch (IllegalArgumentException ex) {
            showValidationError("Invalid test request: " + ex.getMessage());
        }
    }

    public void onAddPrescriptionItem() {
        JTextField medIdField = UiTheme.textField("", 16, "e.g. MED-001");
        JTextField dosageField = UiTheme.textField("500mg", 16, "Dosage");
        JTextField freqField = UiTheme.textField("2x daily", 16, "Frequency");
        JTextField durationField = UiTheme.textField("5 days", 16, "Duration");
        JTextField qtyField = UiTheme.textField("10", 16, "Quantity");
        JTextField instrField = UiTheme.textField("After meals", 16, "Instructions");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(UiTheme.label("Medication ID:", Font.BOLD, 12, UiTheme.INK));
        form.add(medIdField);
        form.add(UiTheme.label("Dosage:", Font.BOLD, 12, UiTheme.INK));
        form.add(dosageField);
        form.add(UiTheme.label("Frequency:", Font.BOLD, 12, UiTheme.INK));
        form.add(freqField);
        form.add(UiTheme.label("Duration:", Font.BOLD, 12, UiTheme.INK));
        form.add(durationField);
        form.add(UiTheme.label("Quantity:", Font.BOLD, 12, UiTheme.INK));
        form.add(qtyField);
        form.add(UiTheme.label("Instructions:", Font.BOLD, 12, UiTheme.INK));
        form.add(instrField);

        int res = JOptionPane.showConfirmDialog(
                this, form, "Add Prescription Item", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            int qty = Integer.parseInt(qtyField.getText().trim());
            PrescriptionItem item = new PrescriptionItem(
                    medIdField.getText().trim(),
                    dosageField.getText().trim(),
                    freqField.getText().trim(),
                    durationField.getText().trim(),
                    instrField.getText().trim(),
                    qty
            );
            pendingRxItems.add(item);
            rxListModel.addElement(item.getMedicationId() + " (" + item.getDosage() + ") x" + item.getPrescribedQty());
        } catch (NumberFormatException ex) {
            showValidationError("Quantity must be a whole number (e.g. 10).");
        } catch (IllegalArgumentException ex) {
            showValidationError("Invalid prescription item: " + ex.getMessage());
        }
    }

    public void onCompleteVisit() {
        String aptId = (activeAppointmentId != null && !activeAppointmentId.isBlank())
                ? activeAppointmentId
                : appointmentIdField.getText().trim();
        if (aptId.isBlank()) {
            showValidationError("Please load or start an appointment first.");
            return;
        }
        if (symptomsField.getText().isBlank()) {
            showValidationError("Symptoms are required.");
            return;
        }
        if (diagnosisField.getText().isBlank()) {
            showValidationError("Diagnosis is required.");
            return;
        }
        try {
            VitalSigns vitals = new VitalSigns(
                    bpField.getText().trim(),
                    Integer.parseInt(hrField.getText().trim()),
                    Double.parseDouble(tempField.getText().trim()),
                    Integer.parseInt(spo2Field.getText().trim())
            );
            vitals.validate();

            Consultation completed = facade.completeConsultation(
                    aptId,
                    vitals,
                    symptomsField.getText().trim(),
                    diagnosisField.getText().trim(),
                    notesArea.getText().trim(),
                    new ArrayList<>(pendingTests),
                    new ArrayList<>(pendingRxItems)
            );

            pendingTests.clear();
            testsListModel.clear();
            pendingRxItems.clear();
            rxListModel.clear();
            symptomsField.setText("");
            diagnosisField.setText("");
            notesArea.setText("");
            activeAppointmentId = null;

            JOptionPane.showMessageDialog(this, "Consultation completed: " + completed.getConsultationId());
        } catch (NumberFormatException ex) {
            showValidationError("Heart rate and SpO2 must be whole numbers, and temperature must be a number.");
        } catch (RuntimeException ex) {
            // vitals.validate() / builder / appointment state errors
            showValidationError("Could not complete visit: " + ex.getMessage());
        }
    }

    public void showValidationError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }
}