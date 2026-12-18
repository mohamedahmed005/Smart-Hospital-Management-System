package com.careflow.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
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
    private static final DateTimeFormatter DISPLAY_DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter SHORT_DATE_FMT = DateTimeFormatter.ofPattern("dd MMM", Locale.ENGLISH);
    private static final DateTimeFormatter FULL_DAY_FMT = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter MONTH_YEAR_FMT = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter INPUT_TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DISPLAY_TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    private final IHospitalFacade facade;
    private String viewMode;
    private LocalDate selectedDate;
    private String selectedDoctorId;

    private final JComboBox<String> doctorCombo;
    private final JComboBox<String> viewModeCombo;
    private final JLabel rangeSubtitleLabel;
    private final JButton dateDisplayBtn;
    private final JButton todayBtn;
    private final DefaultTableModel scheduleModel;
    private final JTable scheduleTable;
    private final JLabel statusLabel;
    private final CalendarPopup headerCalendarPopup;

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
        UiTheme.styleComboBox(doctorCombo, 200);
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

        headerCalendarPopup = new CalendarPopup(picked -> {
            this.selectedDate = picked;
            refreshSchedule();
        });

        rangeSubtitleLabel = UiTheme.label("", Font.PLAIN, 12, UiTheme.MUTED);
        dateDisplayBtn = createDateDisplayButton();
        todayBtn = UiTheme.secondaryButton("Today", () -> {
            this.selectedDate = LocalDate.now();
            refreshSchedule();
        });

        JPanel topCard = new UiTheme.Card(UiTheme.TEAL);
        JPanel headerStack = new JPanel();
        headerStack.setLayout(new BoxLayout(headerStack, BoxLayout.Y_AXIS));
        headerStack.setOpaque(false);

        JPanel row1 = new JPanel(new BorderLayout(12, 0));
        row1.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);
        titleBox.add(UiTheme.label("Appointments", Font.BOLD, 18, UiTheme.INK));
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(rangeSubtitleLabel);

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

        row1.add(titleBox, BorderLayout.WEST);
        row1.add(actionGroup, BorderLayout.EAST);

        JPanel divider = new JPanel();
        divider.setOpaque(false);
        divider.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER));
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setPreferredSize(new Dimension(0, 1));

        JPanel row2 = new JPanel(new BorderLayout(12, 0));
        row2.setOpaque(false);

        JPanel filterGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterGroup.setOpaque(false);
        filterGroup.add(UiTheme.label("Doctor:", Font.BOLD, 12, UiTheme.MUTED));
        filterGroup.add(doctorCombo);
        filterGroup.add(Box.createHorizontalStrut(6));
        filterGroup.add(UiTheme.label("View:", Font.BOLD, 12, UiTheme.MUTED));
        filterGroup.add(viewModeCombo);

        JPanel dateGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        dateGroup.setOpaque(false);
        dateGroup.add(buildDateNavigatorPill());
        dateGroup.add(todayBtn);

        row2.add(filterGroup, BorderLayout.WEST);
        row2.add(dateGroup, BorderLayout.EAST);

        headerStack.add(row1);
        headerStack.add(Box.createVerticalStrut(12));
        headerStack.add(divider);
        headerStack.add(Box.createVerticalStrut(12));
        headerStack.add(row2);

        topCard.add(headerStack, BorderLayout.CENTER);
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

    private JPanel buildDateNavigatorPill() {
        JPanel pill = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = UiTheme.smooth(g);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(UiTheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pill.setOpaque(false);
        pill.setBorder(new EmptyBorder(2, 2, 2, 2));

        JButton prevBtn = createNavArrowButton("\u2039", () -> shiftDate(-1));
        JButton nextBtn = createNavArrowButton("\u203A", () -> shiftDate(1));

        pill.add(prevBtn, BorderLayout.WEST);
        pill.add(dateDisplayBtn, BorderLayout.CENTER);
        pill.add(nextBtn, BorderLayout.EAST);
        return pill;
    }

    private JButton createNavArrowButton(String symbol, Runnable action) {
        JButton btn = new JButton(symbol);
        btn.setFont(UiTheme.font(Font.BOLD, 16));
        btn.setForeground(UiTheme.INK);
        btn.setBorder(new EmptyBorder(4, 10, 6, 10));
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private JButton createDateDisplayButton() {
        JButton btn = new JButton();
        btn.setFont(UiTheme.font(Font.BOLD, 13));
        btn.setForeground(UiTheme.INK);
        btn.setHorizontalAlignment(SwingConstants.CENTER);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 1, UiTheme.BORDER),
                new EmptyBorder(6, 14, 6, 14)));
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setToolTipText("Pick a date from calendar");
        btn.addActionListener(e -> headerCalendarPopup.open(btn, selectedDate));
        return btn;
    }

    private JButton createFormDatePickerButton(AtomicReference<LocalDate> dateHolder) {
        JButton pickerBtn = new JButton(dateHolder.get().format(DISPLAY_DATE_FMT) + "  \u25BE") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = UiTheme.smooth(g);
                g2.setColor(getModel().isRollover() ? UiTheme.STRIPE : Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(UiTheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pickerBtn.setFont(UiTheme.font(Font.PLAIN, 13));
        pickerBtn.setForeground(UiTheme.INK);
        pickerBtn.setHorizontalAlignment(SwingConstants.LEFT);
        pickerBtn.setBorder(new EmptyBorder(7, 10, 7, 10));
        pickerBtn.setContentAreaFilled(false);
        pickerBtn.setFocusPainted(false);
        pickerBtn.setRolloverEnabled(true);
        pickerBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        CalendarPopup popup = new CalendarPopup(picked -> {
            dateHolder.set(picked);
            pickerBtn.setText(picked.format(DISPLAY_DATE_FMT) + "  \u25BE");
        });
        pickerBtn.addActionListener(e -> popup.open(pickerBtn, dateHolder.get()));
        return pickerBtn;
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

    private void shiftDate(int direction) {
        int days = "WEEK".equalsIgnoreCase(viewMode) ? 7 * direction : direction;
        this.selectedDate = this.selectedDate.plusDays(days);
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
                rangeSubtitleLabel.setText(start.format(SHORT_DATE_FMT) + " \u2013 " + end.format(DISPLAY_DATE_FMT));
                dateDisplayBtn.setText(start.format(SHORT_DATE_FMT) + " \u2013 " + end.format(SHORT_DATE_FMT) + "  \u25BE");
            } else {
                rangeSubtitleLabel.setText(selectedDate.format(FULL_DAY_FMT));
                dateDisplayBtn.setText(selectedDate.format(DISPLAY_DATE_FMT) + "  \u25BE");
            }
            todayBtn.setEnabled(!selectedDate.equals(LocalDate.now()));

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
                String dateStr = apt.getDateTime() != null ? apt.getDateTime().toLocalDate().format(DISPLAY_DATE_FMT) : "\u2014";
                String timeStr = apt.getDateTime() != null ? apt.getDateTime().toLocalTime().format(DISPLAY_TIME_FMT) : "\u2014";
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

            showStatus("Showing " + scheduleModel.getRowCount() + " appointment(s) ("
                    + start.format(DISPLAY_DATE_FMT) + " to " + end.format(DISPLAY_DATE_FMT) + ").", false);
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
        AtomicReference<LocalDate> pickedDate = new AtomicReference<>(selectedDate);
        JButton datePickerBtn = createFormDatePickerButton(pickedDate);
        JTextField bookTimeField = UiTheme.textField("10:00", 16, "HH:mm");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(UiTheme.label("Patient ID:", Font.BOLD, 12, UiTheme.INK));
        form.add(patientIdField);
        form.add(UiTheme.label("Doctor ID:", Font.BOLD, 12, UiTheme.INK));
        form.add(doctorIdField);
        form.add(UiTheme.label("Date:", Font.BOLD, 12, UiTheme.INK));
        form.add(datePickerBtn);
        form.add(UiTheme.label("Time (HH:mm):", Font.BOLD, 12, UiTheme.INK));
        form.add(bookTimeField);

        int res = JOptionPane.showConfirmDialog(
                this, form, "Book Appointment", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            LocalTime time = LocalTime.parse(bookTimeField.getText().trim(), INPUT_TIME_FMT);
            Appointment created = facade.bookAppointment(
                    patientIdField.getText().trim(),
                    doctorIdField.getText().trim(),
                    LocalDateTime.of(pickedDate.get(), time)
            );
            refreshSchedule();
            showStatus("Booked appointment " + created.getAppointmentId() + ".", false);
        } catch (Exception ex) {
            showStatus("Booking failed: " + ex.getMessage(), true);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Booking Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void onRescheduleAppointment(String appointmentId) {
        AtomicReference<LocalDate> pickedDate = new AtomicReference<>(selectedDate);
        JButton datePickerBtn = createFormDatePickerButton(pickedDate);
        JTextField newTimeField = UiTheme.textField("11:00", 16, "HH:mm");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(UiTheme.label("Appointment ID:", Font.BOLD, 12, UiTheme.INK));
        form.add(UiTheme.label(appointmentId, Font.PLAIN, 13, UiTheme.MUTED));
        form.add(UiTheme.label("New Date:", Font.BOLD, 12, UiTheme.INK));
        form.add(datePickerBtn);
        form.add(UiTheme.label("New Time (HH:mm):", Font.BOLD, 12, UiTheme.INK));
        form.add(newTimeField);

        int res = JOptionPane.showConfirmDialog(
                this, form, "Reschedule Appointment", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            LocalTime time = LocalTime.parse(newTimeField.getText().trim(), INPUT_TIME_FMT);
            facade.rescheduleAppointment(appointmentId, LocalDateTime.of(pickedDate.get(), time));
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

    private static final class CalendarPopup extends JPopupMenu {
        private YearMonth displayedMonth = YearMonth.now();
        private LocalDate activeSelection = LocalDate.now();
        private final Consumer<LocalDate> onPick;
        private final JLabel monthLabel = UiTheme.label("", Font.BOLD, 13, UiTheme.INK);
        private final JPanel daysGrid = new JPanel(new GridLayout(6, 7, 3, 3));

        CalendarPopup(Consumer<LocalDate> onPick) {
            this.onPick = onPick;
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UiTheme.BORDER, 1, true),
                    new EmptyBorder(12, 12, 10, 12)));

            JPanel container = new JPanel(new BorderLayout(0, 10));
            container.setOpaque(false);
            container.setPreferredSize(new Dimension(268, 286));

            JPanel topBar = new JPanel(new BorderLayout());
            topBar.setOpaque(false);
            monthLabel.setHorizontalAlignment(SwingConstants.CENTER);
            topBar.add(miniNavBtn("\u2039", () -> shiftMonth(-1)), BorderLayout.WEST);
            topBar.add(monthLabel, BorderLayout.CENTER);
            topBar.add(miniNavBtn("\u203A", () -> shiftMonth(1)), BorderLayout.EAST);

            JPanel center = new JPanel(new BorderLayout(0, 6));
            center.setOpaque(false);
            JPanel weekdays = new JPanel(new GridLayout(1, 7, 3, 0));
            weekdays.setOpaque(false);
            for (String day : new String[]{"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"}) {
                JLabel lbl = UiTheme.label(day, Font.BOLD, 11, UiTheme.MUTED);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                weekdays.add(lbl);
            }
            daysGrid.setOpaque(false);
            center.add(weekdays, BorderLayout.NORTH);
            center.add(daysGrid, BorderLayout.CENTER);

            JPanel footer = new JPanel(new GridLayout(1, 3, 6, 0));
            footer.setOpaque(false);
            footer.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER),
                    new EmptyBorder(8, 0, 0, 0)));
            footer.add(quickJumpBtn("Yesterday", () -> pickDate(LocalDate.now().minusDays(1))));
            footer.add(quickJumpBtn("Today", () -> pickDate(LocalDate.now())));
            footer.add(quickJumpBtn("Tomorrow", () -> pickDate(LocalDate.now().plusDays(1))));

            container.add(topBar, BorderLayout.NORTH);
            container.add(center, BorderLayout.CENTER);
            container.add(footer, BorderLayout.SOUTH);
            add(container);
        }

        void open(Component anchor, LocalDate initialDate) {
            this.activeSelection = initialDate != null ? initialDate : LocalDate.now();
            this.displayedMonth = YearMonth.from(this.activeSelection);
            rebuildDays();
            show(anchor, 0, anchor.getHeight() + 6);
        }

        private void shiftMonth(int delta) {
            displayedMonth = displayedMonth.plusMonths(delta);
            rebuildDays();
        }

        private void pickDate(LocalDate date) {
            setVisible(false);
            if (onPick != null) {
                onPick.accept(date);
            }
        }

        private void rebuildDays() {
            monthLabel.setText(displayedMonth.format(MONTH_YEAR_FMT));
            daysGrid.removeAll();

            LocalDate firstOfMonth = displayedMonth.atDay(1);
            int leadDays = firstOfMonth.getDayOfWeek().getValue() % 7;
            LocalDate startCell = firstOfMonth.minusDays(leadDays);
            LocalDate today = LocalDate.now();

            for (int i = 0; i < 42; i++) {
                LocalDate cellDate = startCell.plusDays(i);
                boolean inMonth = YearMonth.from(cellDate).equals(displayedMonth);
                boolean isSelected = cellDate.equals(activeSelection);
                boolean isToday = cellDate.equals(today);
                daysGrid.add(createDayCell(cellDate, inMonth, isSelected, isToday));
            }
            daysGrid.revalidate();
            daysGrid.repaint();
        }

        private JButton createDayCell(LocalDate date, boolean inMonth, boolean isSelected, boolean isToday) {
            JButton btn = new JButton(String.valueOf(date.getDayOfMonth())) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = UiTheme.smooth(g);
                    if (isSelected) {
                        g2.setColor(UiTheme.TEAL);
                        g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);
                    } else if (isToday) {
                        g2.setColor(getModel().isRollover() ? new Color(205, 236, 234) : UiTheme.TEAL_TINT);
                        g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);
                        g2.setColor(UiTheme.TEAL);
                        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 8, 8);
                    } else if (getModel().isRollover()) {
                        g2.setColor(UiTheme.STRIPE);
                        g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);
                    }
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            btn.setFont(UiTheme.font(isSelected || isToday ? Font.BOLD : Font.PLAIN, 12));
            btn.setForeground(isSelected ? Color.WHITE
                    : isToday ? UiTheme.TEAL
                    : inMonth ? UiTheme.INK : new Color(180, 192, 196));
            btn.setMargin(new Insets(0, 0, 0, 0));
            btn.setBorder(null);
            btn.setContentAreaFilled(false);
            btn.setFocusPainted(false);
            btn.setRolloverEnabled(true);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> pickDate(date));
            return btn;
        }

        private JButton miniNavBtn(String text, Runnable action) {
            JButton btn = new JButton(text) {
                @Override
                protected void paintComponent(Graphics g) {
                    if (getModel().isRollover()) {
                        Graphics2D g2 = UiTheme.smooth(g);
                        g2.setColor(UiTheme.STRIPE);
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                        g2.dispose();
                    }
                    super.paintComponent(g);
                }
            };
            btn.setFont(UiTheme.font(Font.BOLD, 16));
            btn.setForeground(UiTheme.INK);
            btn.setBorder(new EmptyBorder(2, 10, 4, 10));
            btn.setContentAreaFilled(false);
            btn.setFocusPainted(false);
            btn.setRolloverEnabled(true);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> action.run());
            return btn;
        }

        private JButton quickJumpBtn(String text, Runnable action) {
            JButton btn = new JButton(text) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = UiTheme.smooth(g);
                    g2.setColor(getModel().isRollover() ? UiTheme.TEAL_TINT : UiTheme.STRIPE);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            btn.setFont(UiTheme.font(Font.BOLD, 11));
            btn.setForeground(UiTheme.TEAL);
            btn.setBorder(new EmptyBorder(6, 6, 6, 6));
            btn.setContentAreaFilled(false);
            btn.setFocusPainted(false);
            btn.setRolloverEnabled(true);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> action.run());
            return btn;
        }
    }
}