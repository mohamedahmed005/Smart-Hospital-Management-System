package com.careflow.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.careflow.model.Doctor;
import com.careflow.model.Patient;
import com.careflow.model.QueueEntry;
import com.careflow.pattern.facade.IHospitalFacade;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventListener;
import com.careflow.pattern.strategy.FifoQueueStrategy;
import com.careflow.pattern.strategy.PriorityFirstQueueStrategy;
import com.careflow.pattern.strategy.QueueOrderingStrategy;
import com.careflow.pattern.strategy.WeightedWaitPriorityStrategy;

public class LiveQueuePanel extends JPanel implements HospitalEventListener {
    private final IHospitalFacade facade;
    private String selectedDoctorId;

    private final JComboBox<String> doctorCombo;
    private final JComboBox<String> strategyCombo;
    private final DefaultTableModel queueModel;
    private final JTable queueTable;

    private final JLabel waitingMetricValue;
    private final JLabel calledMetricValue;
    private final JLabel inConsultMetricValue;
    private final JLabel avgWaitMetricValue;
    private final JLabel statusLabel;

    private final Map<String, String> doctorLabelToId = new HashMap<>();

    public LiveQueuePanel(IHospitalFacade facade) {
        this.facade = facade;
        this.selectedDoctorId = null;

        setLayout(new BorderLayout(14, 14));
        setBackground(UiTheme.BACKGROUND);
        setBorder(new EmptyBorder(18, 18, 18, 18));

        queueModel = UiTheme.readOnlyModel(
                "Token", "Appointment ID", "Patient", "Doctor", "Priority", "Wait (min)", "Calls", "Status");
        queueTable = new JTable(queueModel);
        queueTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(queueTable);
        queueTable.getColumnModel().getColumn(7).setCellRenderer(new UiTheme.StatusRenderer());

        doctorCombo = new JComboBox<>();
        UiTheme.styleComboBox(doctorCombo, 190);
        doctorCombo.addActionListener(e -> {
            Object sel = doctorCombo.getSelectedItem();
            this.selectedDoctorId = sel != null ? doctorLabelToId.get(sel.toString()) : null;
            refreshQueueTable();
        });

        strategyCombo = new JComboBox<>(new String[]{
                "FIFO Arrival Order",
                "Priority First",
                "Weighted Wait & Priority"
        });
        UiTheme.styleComboBox(strategyCombo, 190);
        strategyCombo.addActionListener(e -> {
            Object sel = strategyCombo.getSelectedItem();
            if (sel != null) {
                onChangeQueueStrategy(resolveStrategy(sel.toString()));
            }
        });

        JPanel topCard = new UiTheme.Card(UiTheme.TEAL);
        JPanel topRow = new JPanel(new BorderLayout(12, 0));
        topRow.setOpaque(false);

        JPanel filterGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterGroup.setOpaque(false);
        filterGroup.add(UiTheme.label("Live Queue", Font.BOLD, 16, UiTheme.INK));
        filterGroup.add(UiTheme.label("Doctor:", Font.PLAIN, 12, UiTheme.MUTED));
        filterGroup.add(doctorCombo);
        filterGroup.add(UiTheme.label("Policy:", Font.PLAIN, 12, UiTheme.MUTED));
        filterGroup.add(strategyCombo);

        JPanel actionGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionGroup.setOpaque(false);
        actionGroup.add(UiTheme.button("Call Next", this::onCallNextPatient));
        actionGroup.add(UiTheme.secondaryButton("Mark No Response", () -> {
            String token = getSelectedToken();
            if (token != null) {
                onMarkNoResponse(token);
            }
        }));
        actionGroup.add(UiTheme.secondaryButton("Refresh", this::refreshQueueTable));

        topRow.add(filterGroup, BorderLayout.WEST);
        topRow.add(actionGroup, BorderLayout.EAST);
        topCard.add(topRow, BorderLayout.CENTER);

        waitingMetricValue = UiTheme.label("0", Font.BOLD, 22, UiTheme.BLUE);
        calledMetricValue = UiTheme.label("0", Font.BOLD, 22, UiTheme.AMBER);
        inConsultMetricValue = UiTheme.label("0", Font.BOLD, 22, UiTheme.GREEN);
        avgWaitMetricValue = UiTheme.label("0.0 min", Font.BOLD, 22, UiTheme.TEAL);

        JPanel metricsRow = new JPanel(new GridLayout(1, 4, 12, 0));
        metricsRow.setOpaque(false);
        metricsRow.add(metricCard("Waiting", waitingMetricValue, UiTheme.BLUE));
        metricsRow.add(metricCard("Called", calledMetricValue, UiTheme.AMBER));
        metricsRow.add(metricCard("In Consultation", inConsultMetricValue, UiTheme.GREEN));
        metricsRow.add(metricCard("Average Wait", avgWaitMetricValue, UiTheme.TEAL));

        JPanel northStack = new JPanel(new BorderLayout(0, 12));
        northStack.setOpaque(false);
        northStack.add(topCard, BorderLayout.NORTH);
        northStack.add(metricsRow, BorderLayout.CENTER);
        add(northStack, BorderLayout.NORTH);

        add(UiTheme.tableCard(UiTheme.label("Active Queue", Font.BOLD, 14, UiTheme.INK), queueTable),
                BorderLayout.CENTER);

        statusLabel = UiTheme.label(" ", Font.PLAIN, 12, UiTheme.MUTED);
        add(statusLabel, BorderLayout.SOUTH);

        SwingUtilities.invokeLater(() -> {
            loadDoctorFilterOptions();
            refreshQueueTable();
        });
    }

    private JPanel metricCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new UiTheme.Card(accent);
        card.add(UiTheme.label(title, Font.BOLD, 12, UiTheme.MUTED), BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private QueueOrderingStrategy resolveStrategy(String label) {
        return switch (label) {
            case "Priority First" -> new PriorityFirstQueueStrategy();
            case "Weighted Wait & Priority" -> new WeightedWaitPriorityStrategy(50.0, 20.0, 1.5);
            default -> new FifoQueueStrategy();
        };
    }

    private void loadDoctorFilterOptions() {
        doctorLabelToId.clear();
        doctorCombo.removeAllItems();
        doctorCombo.addItem("All Doctors");
        doctorLabelToId.put("All Doctors", null);
        try {
            List<Doctor> doctors = facade.getAllDoctors();
            if (doctors != null) {
                for (Doctor d : doctors) {
                    if (d == null) continue;
                    String label = d.getFullName() + " (" + d.getId() + ")";
                    doctorLabelToId.put(label, d.getId());
                    doctorCombo.addItem(label);
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private String getSelectedToken() {
        int viewRow = queueTable.getSelectedRow();
        if (viewRow < 0) {
            showStatus("Select a queue entry first.", true);
            return null;
        }
        int modelRow = queueTable.convertRowIndexToModel(viewRow);
        Object val = queueModel.getValueAt(modelRow, 0);
        return val != null ? val.toString() : null;
    }

    public void refreshQueueTable() {
        try {
            List<QueueEntry> entries = (selectedDoctorId == null || selectedDoctorId.isBlank())
                    ? facade.getAllActiveQueueEntries()
                    : facade.getLiveQueue(selectedDoctorId);

            Map<String, String> patientNames = new HashMap<>();
            List<Patient> patients = facade.getAllPatients();
            if (patients != null) {
                for (Patient p : patients) {
                    if (p != null) {
                        patientNames.put(p.getId(), p.getFullName());
                    }
                }
            }

            Map<String, String> doctorNames = new HashMap<>();
            List<Doctor> doctors = facade.getAllDoctors();
            if (doctors != null) {
                for (Doctor d : doctors) {
                    if (d != null) {
                        doctorNames.put(d.getId(), d.getFullName());
                    }
                }
            }

            queueModel.setRowCount(0);
            int waiting = 0;
            int called = 0;
            int inConsult = 0;
            long totalWait = 0;
            int firstWaitingRow = -1;

            if (entries != null) {
                for (int i = 0; i < entries.size(); i++) {
                    QueueEntry q = entries.get(i);
                    if (q == null) continue;

                    long waitMin = q.getWaitTimeMinutes();
                    totalWait += waitMin;
                    if (null != q.getStatus()) switch (q.getStatus()) {
                        case WAITING -> {
                            waiting++;
                            if (firstWaitingRow < 0) {
                                firstWaitingRow = queueModel.getRowCount();
                            }
                        }
                        case CALLED -> called++;
                        case IN_CONSULTATION -> inConsult++;
                        default -> {
                        }
                    }

                    queueModel.addRow(new Object[]{
                            q.getTokenNumber(),
                            q.getAppointmentId(),
                            patientNames.getOrDefault(q.getPatientId(), q.getPatientId()),
                            doctorNames.getOrDefault(q.getDoctorId(), q.getDoctorId()),
                            q.getPriority(),
                            waitMin,
                            q.getCallAttempts(),
                            q.getStatus()
                    });
                }
            }

            queueTable.putClientProperty("next", firstWaitingRow >= 0 ? firstWaitingRow : null);
            int count = queueModel.getRowCount();
            double avgWait = count > 0 ? (double) totalWait / count : 0.0;
            renderQueueMetrics(waiting, called, inConsult, avgWait);
            showStatus("Loaded " + count + " active queue entry(ies).", false);
        } catch (RuntimeException ex) {
            showStatus("Failed to load queue: " + ex.getMessage(), true);
        }
    }

    public void renderQueueMetrics(int waiting, int called, int inConsultation, double avgWait) {
        waitingMetricValue.setText(String.valueOf(waiting));
        calledMetricValue.setText(String.valueOf(called));
        inConsultMetricValue.setText(String.valueOf(inConsultation));
        avgWaitMetricValue.setText(String.format(Locale.US, "%.1f min", avgWait));
    }

    public void onCallNextPatient() {
        String doctorId = selectedDoctorId;
        if (doctorId == null || doctorId.isBlank()) {
            doctorId = JOptionPane.showInputDialog(this, "Enter Doctor ID to call next patient:");
            if (doctorId == null || doctorId.isBlank()) {
                return;
            }
            doctorId = doctorId.trim();
        }
        try {
            Optional<QueueEntry> called = facade.callNextPatient(doctorId);
            refreshQueueTable();
            if (called.isPresent()) {
                QueueEntry entry = called.get();
                showStatus("Called token " + entry.getTokenNumber() + " (Patient " + entry.getPatientId() + ").", false);
            } else {
                showStatus("No waiting patients for doctor " + doctorId + ".", false);
            }
        } catch (RuntimeException ex) {
            showStatus("Call next failed: " + ex.getMessage(), true);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Queue Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void onMarkNoResponse(String tokenNumber) {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Also mark the appointment as No-Show for token " + tokenNumber + "?",
                "No Response",
                JOptionPane.YES_NO_CANCEL_OPTION
        );
        if (choice == JOptionPane.CANCEL_OPTION || choice == JOptionPane.CLOSED_OPTION) {
            return;
        }
        boolean markNoShow = (choice == JOptionPane.YES_OPTION);
        try {
            facade.handleNoResponsePatient(tokenNumber, markNoShow);
            refreshQueueTable();
            showStatus("Marked token " + tokenNumber + " as no response.", false);
        } catch (RuntimeException ex) {
            showStatus("Action failed: " + ex.getMessage(), true);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Queue Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void onChangeQueueStrategy(QueueOrderingStrategy strategy) {
        if (strategy == null) {
            return;
        }
        try {
            facade.setQueueOrderingStrategy(strategy);
            refreshQueueTable();
            showStatus("Queue policy switched to: " + strategy.getPolicyName(), false);
        } catch (RuntimeException ex) {
            showStatus("Failed to change policy: " + ex.getMessage(), true);
        }
    }

    @Override
    public void onHospitalEvent(HospitalEvent event) {
        SwingUtilities.invokeLater(this::refreshQueueTable);
    }

    private void showStatus(String message, boolean isError) {
        statusLabel.setText(message != null ? message : " ");
        statusLabel.setForeground(isError ? UiTheme.RED : UiTheme.MUTED);
    }
}