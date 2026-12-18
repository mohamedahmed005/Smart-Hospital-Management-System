package com.careflow.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.careflow.model.Appointment;
import com.careflow.model.Doctor;
import com.careflow.model.Patient;
import com.careflow.model.QueueEntry;
import com.careflow.model.QueuePriority;
import com.careflow.pattern.facade.IHospitalFacade;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventListener;

public class AppointmentSchedulePanel extends JPanel implements HospitalEventListener {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final IHospitalFacade facade;
    private String viewMode;
    private LocalDate selectedDate;
    private String selectedDoctorId;

    private final JComboBox<String> doctorCombo;
    private final JComboBox<String> viewModeCombo;
    private final JTextField dateField;
    private final DefaultTableModel scheduleModel;
    private final JTable scheduleTable;
    private final JLabel statusLabel;

    private final Map<String, String> doctorLabelToId = new HashMap<>();

    public AppointmentSchedulePanel(IHospitalFacade facade) {
        this.facade = facade;
        this.viewMode = "WEEK";
        this.selectedDate = LocalDate.now();
        this.selectedDoctorId = null;

        setLayout(new BorderLayout(14, 14));
        setBackground(UiTheme.BACKGROUND);
        setBorder(new EmptyBorder(18, 18, 18, 18));

        scheduleModel = UiTheme.readOnlyModel(
                "Appointment ID", "Date", "Time", "Patient", "Doctor", "Duration", "Status");
        scheduleTable = new JTable(scheduleModel);
        scheduleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(scheduleTable);
        scheduleTable.getColumnModel().getColumn(6).setCellRenderer(new UiTheme.StatusRenderer());

        doctorCombo = new JComboBox<>();
        UiTheme.styleComboBox(doctorCombo, 190);
        doctorCombo.addActionListener(e -> {
            Object sel = doctorCombo.getSelectedItem();
            this.selectedDoctorId = sel != null ? doctorLabelToId.get(sel.toString()) : null;
            refreshSchedule();
        });

        viewModeCombo = new JComboBox<>(new String[]{"WEEK", "DAY"});
        viewModeCombo.setSelectedItem(this.viewMode);
        UiTheme.styleComboBox(viewModeCombo, 95);
        viewModeCombo.addActionListener(e -> {
            Object sel = viewModeCombo.getSelectedItem();
            if (sel != null) {
                switchViewMode(sel.toString());
            }
        });

        dateField = UiTheme.textField(selectedDate.format(DATE_FMT), 10, "YYYY-MM-DD");
        dateField.addActionListener(e -> applyDateInput());

        JPanel topCard = new UiTheme.Card(UiTheme.TEAL);
        JPanel topContent = new JPanel();
        topContent.setLayout(new BoxLayout(topContent, BoxLayout.Y_AXIS));
        topContent.setOpaque(false);

        JPanel headerRow = new JPanel(new BorderLayout(12, 0));
        headerRow.setOpaque(false);
        headerRow.add(UiTheme.label("Appointments", Font.BOLD, 16, UiTheme.INK), BorderLayout.WEST);

        JPanel actionGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionGroup.setOpaque(false);
        actionGroup.add(UiTheme.button("+ Book", this::onBookAppointment));
        actionGroup.add(UiTheme.secondaryButton("Check In", () -> {
            String id = getSelectedAppointmentId();
            if (id != null) {
                onCheckInPatient(id);
            }
        }));
        actionGroup.add(UiTheme.secondaryButton("Reschedule", () -> {
            String id = getSelectedAppointmentId();
            if (id != null) {
                onRescheduleAppointment(id);
            }
        }));
        actionGroup.add(UiTheme.secondaryButton("Cancel", () -> {
            String id = getSelectedAppointmentId();
            if (id != null) {
                onCancelAppointment(id);
            }
        }));
        headerRow.add(actionGroup, BorderLayout.EAST);

        JPanel filterGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterGroup.setOpaque(false);
        filterGroup.add(UiTheme.label("Doctor:", Font.PLAIN, 12, UiTheme.MUTED));
        filterGroup.add(doctorCombo);
        filterGroup.add(UiTheme.label("View:", Font.PLAIN, 12, UiTheme.MUTED));
        filterGroup.add(viewModeCombo);
        filterGroup.add(UiTheme.secondaryButton("<", () -> shiftDate(-1)));
        filterGroup.add(dateField);
        filterGroup.add(UiTheme.secondaryButton(">", () -> shiftDate(1)));
        filterGroup.add(UiTheme.secondaryButton("Today", () -> {
            this.selectedDate = LocalDate.now();
            dateField.setText(selectedDate.format(DATE_FMT));
            refreshSchedule();
        }));

        topContent.add(headerRow);
        topContent.add(Box.createVerticalStrut(10));
        topContent.add(filterGroup);
        topCard.add(topContent, BorderLayout.CENTER);
        add(topCard, BorderLayout.NORTH);

        add(UiTheme.tableCard(UiTheme.label("Schedule", Font.BOLD, 14, UiTheme.INK), scheduleTable),
                BorderLayout.CENTER);

        statusLabel = UiTheme.label(" ", Font.PLAIN, 12, UiTheme.MUTED);
        add(statusLabel, BorderLayout.SOUTH);

        SwingUtilities.invokeLater(() -> {
            loadDoctorFilterOptions();
            refreshSchedule();
        });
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

    private void applyDateInput() {
        try {
            this.selectedDate = LocalDate.parse(dateField.getText().trim(), DATE_FMT);
            refreshSchedule();
        } catch (Exception ex) {
            showStatus("Invalid date format. Use YYYY-MM-DD.", true);
        }
    }

    private void shiftDate(int direction) {
        int days = "WEEK".equalsIgnoreCase(viewMode) ? 7 * direction : direction;
        this.selectedDate = this.selectedDate.plusDays(days);
        dateField.setText(selectedDate.format(DATE_FMT));
        refreshSchedule();
    }

    private String getSelectedAppointmentId() {
        int viewRow = scheduleTable.getSelectedRow();
        if (viewRow < 0) {
            showStatus("Select an appointment first.", true);
            return null;
        }
        int modelRow = scheduleTable.convertRowIndexToModel(viewRow);
        Object val = scheduleModel.getValueAt(modelRow, 0);
        return val != null ? val.toString() : null;
    }

    public void refreshSchedule() {
        try {
            LocalDate start = selectedDate;
            LocalDate end = selectedDate;
            if ("WEEK".equalsIgnoreCase(viewMode)) {
                start = selectedDate.with(DayOfWeek.MONDAY);
                end = start.plusDays(6);
            }

            List<Appointment> appointments = new ArrayList<>();
            if (selectedDoctorId != null && !selectedDoctorId.isBlank()) {
                List<Appointment> docApts = facade.getDoctorSchedule(selectedDoctorId, start, end);
                if (docApts != null) {
                    appointments.addAll(docApts);
                }
            } else {
                LocalDate cursor = start;
                while (!cursor.isAfter(end)) {
                    List<Appointment> dayApts = facade.getAppointmentsByDate(cursor);
                    if (dayApts != null) {
                        appointments.addAll(dayApts);
                    }
                    cursor = cursor.plusDays(1);
                }
            }

            appointments.sort(Comparator.comparing(
                    a -> a.getDateTime() != null ? a.getDateTime() : LocalDateTime.MAX));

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

            scheduleModel.setRowCount(0);
            for (Appointment apt : appointments) {
                if (apt == null) continue;
                String dateStr = apt.getDateTime() != null ? apt.getDateTime().toLocalDate().format(DATE_FMT) : "—";
                String timeStr = apt.getDateTime() != null ? apt.getDateTime().toLocalTime().format(TIME_FMT) : "—";
                String pName = patientNames.getOrDefault(apt.getPatientId(), apt.getPatientId());
                String dName = doctorNames.getOrDefault(apt.getDoctorId(), apt.getDoctorId());
                scheduleModel.addRow(new Object[]{
                        apt.getAppointmentId(),
                        dateStr,
                        timeStr,
                        pName,
                        dName,
                        apt.getDurationMinutes() + " min",
                        apt.getStatus()
                });
            }

            showStatus("Showing " + scheduleModel.getRowCount() + " appointment(s) [" + start + " to " + end + "].", false);
        } catch (RuntimeException ex) {
            showStatus("Failed to load schedule: " + ex.getMessage(), true);
        }
    }

    public void switchViewMode(String mode) {
        if (mode == null || mode.isBlank()) {
            return;
        }
        String normalized = mode.trim().toUpperCase();
        if (!normalized.equals("DAY") && !normalized.equals("WEEK")) {
            return;
        }
        this.viewMode = normalized;
        if (!normalized.equals(viewModeCombo.getSelectedItem())) {
            viewModeCombo.setSelectedItem(normalized);
        }
        refreshSchedule();
    }

    public void onBookAppointment() {
        JTextField patientIdField = UiTheme.textField("", 16, "e.g. P-1001");
        JTextField doctorIdField = UiTheme.textField(
                selectedDoctorId != null ? selectedDoctorId : "", 16, "e.g. D-101");
        JTextField bookDateField = UiTheme.textField(selectedDate.format(DATE_FMT), 16, "YYYY-MM-DD");
        JTextField bookTimeField = UiTheme.textField("10:00", 16, "HH:mm");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(UiTheme.label("Patient ID:", Font.BOLD, 12, UiTheme.INK));
        form.add(patientIdField);
        form.add(UiTheme.label("Doctor ID:", Font.BOLD, 12, UiTheme.INK));
        form.add(doctorIdField);
        form.add(UiTheme.label("Date (YYYY-MM-DD):", Font.BOLD, 12, UiTheme.INK));
        form.add(bookDateField);
        form.add(UiTheme.label("Time (HH:mm):", Font.BOLD, 12, UiTheme.INK));
        form.add(bookTimeField);

        int res = JOptionPane.showConfirmDialog(
                this, form, "Book Appointment", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            LocalDate date = LocalDate.parse(bookDateField.getText().trim(), DATE_FMT);
            LocalTime time = LocalTime.parse(bookTimeField.getText().trim(), TIME_FMT);
            Appointment created = facade.bookAppointment(
                    patientIdField.getText().trim(),
                    doctorIdField.getText().trim(),
                    LocalDateTime.of(date, time)
            );
            refreshSchedule();
            showStatus("Booked appointment " + created.getAppointmentId() + ".", false);
        } catch (Exception ex) {
            showStatus("Booking failed: " + ex.getMessage(), true);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Booking Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void onRescheduleAppointment(String appointmentId) {
        JTextField newDateField = UiTheme.textField(selectedDate.format(DATE_FMT), 16, "YYYY-MM-DD");
        JTextField newTimeField = UiTheme.textField("11:00", 16, "HH:mm");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(UiTheme.label("Appointment ID:", Font.BOLD, 12, UiTheme.INK));
        form.add(UiTheme.label(appointmentId, Font.PLAIN, 13, UiTheme.MUTED));
        form.add(UiTheme.label("New Date (YYYY-MM-DD):", Font.BOLD, 12, UiTheme.INK));
        form.add(newDateField);
        form.add(UiTheme.label("New Time (HH:mm):", Font.BOLD, 12, UiTheme.INK));
        form.add(newTimeField);

        int res = JOptionPane.showConfirmDialog(
                this, form, "Reschedule Appointment", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            LocalDate date = LocalDate.parse(newDateField.getText().trim(), DATE_FMT);
            LocalTime time = LocalTime.parse(newTimeField.getText().trim(), TIME_FMT);
            facade.rescheduleAppointment(appointmentId, LocalDateTime.of(date, time));
            refreshSchedule();
            showStatus("Rescheduled appointment " + appointmentId + ".", false);
        } catch (Exception ex) {
            showStatus("Reschedule failed: " + ex.getMessage(), true);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Reschedule Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void onCancelAppointment(String appointmentId) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Cancel appointment " + appointmentId + "?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            facade.cancelAppointment(appointmentId);
            refreshSchedule();
            showStatus("Cancelled appointment " + appointmentId + ".", false);
        } catch (RuntimeException ex) {
            showStatus("Cancel failed: " + ex.getMessage(), true);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cancel Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void onCheckInPatient(String appointmentId) {
        JComboBox<QueuePriority> priorityCombo = new JComboBox<>(QueuePriority.values());
        UiTheme.styleComboBox(priorityCombo, 160);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(UiTheme.label("Appointment ID:", Font.BOLD, 12, UiTheme.INK));
        form.add(UiTheme.label(appointmentId, Font.PLAIN, 13, UiTheme.MUTED));
        form.add(UiTheme.label("Queue Priority:", Font.BOLD, 12, UiTheme.INK));
        form.add(priorityCombo);

        int res = JOptionPane.showConfirmDialog(
                this, form, "Check In Patient", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            QueuePriority priority = (QueuePriority) priorityCombo.getSelectedItem();
            QueueEntry entry = facade.checkInPatient(appointmentId, priority);
            refreshSchedule();
            showStatus("Checked in " + appointmentId + " -> Token " + entry.getTokenNumber(), false);
        } catch (RuntimeException ex) {
            showStatus("Check-in failed: " + ex.getMessage(), true);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Check-In Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void onHospitalEvent(HospitalEvent event) {
        SwingUtilities.invokeLater(this::refreshSchedule);
    }

    private void showStatus(String message, boolean isError) {
        statusLabel.setText(message != null ? message : " ");
        statusLabel.setForeground(isError ? UiTheme.RED : UiTheme.MUTED);
    }
}