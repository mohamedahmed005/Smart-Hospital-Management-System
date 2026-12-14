package com.careflow.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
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
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

import static com.careflow.gui.UiTheme.BACKGROUND;
import static com.careflow.gui.UiTheme.BORDER;
import com.careflow.gui.UiTheme.Card;
import static com.careflow.gui.UiTheme.GREEN;
import static com.careflow.gui.UiTheme.INK;
import static com.careflow.gui.UiTheme.MUTED;
import static com.careflow.gui.UiTheme.RED;
import static com.careflow.gui.UiTheme.STRIPE;
import com.careflow.gui.UiTheme.StatusRenderer;
import static com.careflow.gui.UiTheme.TEAL;
import static com.careflow.gui.UiTheme.TEAL_TINT;
import static com.careflow.gui.UiTheme.button;
import static com.careflow.gui.UiTheme.label;
import static com.careflow.gui.UiTheme.money;
import static com.careflow.gui.UiTheme.readOnlyModel;
import static com.careflow.gui.UiTheme.styleComboBox;
import static com.careflow.gui.UiTheme.styleField;
import static com.careflow.gui.UiTheme.styleTable;
import static com.careflow.gui.UiTheme.tableCard;
import com.careflow.model.Appointment;
import com.careflow.model.Doctor;
import com.careflow.model.Invoice;
import com.careflow.model.InvoiceStatus;
import com.careflow.model.Medication;
import com.careflow.model.Patient;
import com.careflow.model.Payment;
import com.careflow.model.QueueEntry;
import com.careflow.model.StockStatus;
import com.careflow.pattern.facade.IHospitalFacade;
import com.careflow.pattern.factory.Report;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventListener;

public class ReportsPanel extends JPanel implements HospitalEventListener {

    public enum ReportKind {
        DAILY_OPERATIONS("Daily Operations"),
        REVENUE("Revenue & Billing"),
        INVENTORY("Pharmacy Inventory");

        private final String displayName;

        ReportKind(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final IHospitalFacade facade;
    private LocalDate startDate;
    private LocalDate endDate;
    private Report currentReport;

    private final JComboBox<ReportKind> reportSelector = new JComboBox<>(ReportKind.values());
    private final JTextField startField = new JTextField(9);
    private final JTextField endField = new JTextField(9);

    private final JLabel metricTitle1 = label("Metric 1", Font.BOLD, 12, MUTED);
    private final JLabel metricTitle2 = label("Metric 2", Font.BOLD, 12, MUTED);
    private final JLabel metricTitle3 = label("Metric 3", Font.BOLD, 12, MUTED);
    private final JLabel metricVal1 = value(INK);
    private final JLabel metricVal2 = value(GREEN);
    private final JLabel metricVal3 = value(RED);

    private final JLabel tableTitle = label("Report Breakdown", Font.BOLD, 15, INK);
    private final DefaultTableModel reportModel = readOnlyModel("Metric", "Value", "Status");
    private final JTable reportTable = new JTable(reportModel);

    private final JPanel metaGrid = new JPanel(new GridLayout(0, 2, 8, 6));
    private final JTextArea previewArea = new JTextArea();
    private final JButton exportCsvBtn = button("Export CSV", () -> exportReport(true));
    private final JButton exportTxtBtn = button("Export TXT", () -> exportReport(false));
    private final JLabel statusLabel = label(" ", Font.PLAIN, 12, MUTED);

    public ReportsPanel(IHospitalFacade facade) {
        if (facade == null) {
            throw new IllegalArgumentException("Hospital facade cannot be null.");
        }
        this.facade = facade;
        this.startDate = LocalDate.now().minusDays(7);
        this.endDate = LocalDate.now();

        setLayout(new BorderLayout(16, 16));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(24, 26, 16, 26));

        startField.setText(DATE_FMT.format(startDate));
        endField.setText(DATE_FMT.format(endDate));
        startField.setToolTipText("Start date (YYYY-MM-DD)");
        endField.setToolTipText("End date (YYYY-MM-DD)");
        styleField(startField);
        styleField(endField);
        styleComboBox(reportSelector, 180);
        reportSelector.addActionListener(e -> {
            updateDateFieldState();
            generateSelectedReport();
        });

        JPanel actions = clear(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.add(label("Report:", Font.BOLD, 12, MUTED));
        actions.add(reportSelector);
        actions.add(label("From:", Font.BOLD, 12, MUTED));
        actions.add(startField);
        actions.add(label("To:", Font.BOLD, 12, MUTED));
        actions.add(endField);
        actions.add(button("Generate", this::generateSelectedReport));

        JPanel header = clear(new BorderLayout(12, 0));
        header.add(label("Reports", Font.BOLD, 28, INK), BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        JPanel metrics = clear(new GridLayout(1, 3, 14, 0));
        metrics.add(metric(metricTitle1, metricVal1, TEAL));
        metrics.add(metric(metricTitle2, metricVal2, GREEN));
        metrics.add(metric(metricTitle3, metricVal3, RED));

        JPanel top = clear(new BorderLayout(0, 16));
        top.add(header, BorderLayout.NORTH);
        top.add(metrics, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        styleTable(reportTable);
        reportTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(tableCard(tableTitle, reportTable), BorderLayout.CENTER);

        JPanel side = new Card(null);
        side.setPreferredSize(new Dimension(360, 0));
        metaGrid.setOpaque(false);

        JPanel sideHeader = clear(new BorderLayout(0, 10));
        sideHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(0, 0, 12, 0)));
        sideHeader.add(label("Report Summary", Font.BOLD, 15, INK), BorderLayout.NORTH);
        sideHeader.add(metaGrid, BorderLayout.CENTER);

        previewArea.setEditable(false);
        previewArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        previewArea.setForeground(INK);
        previewArea.setBackground(STRIPE);
        previewArea.setSelectionColor(TEAL_TINT);
        previewArea.setSelectedTextColor(INK);
        previewArea.setLineWrap(true);
        previewArea.setWrapStyleWord(true);
        previewArea.setBorder(new EmptyBorder(10, 12, 10, 12));

        JScrollPane previewScroll = new JScrollPane(previewArea);
        previewScroll.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        previewScroll.getViewport().setBackground(STRIPE);

        JPanel exportBar = clear(new GridLayout(1, 2, 10, 0));
        exportBar.add(exportCsvBtn);
        exportBar.add(exportTxtBtn);

        side.add(sideHeader, BorderLayout.NORTH);
        side.add(previewScroll, BorderLayout.CENTER);
        side.add(exportBar, BorderLayout.SOUTH);
        add(side, BorderLayout.EAST);

        add(statusLabel, BorderLayout.SOUTH);
        updateDateFieldState();
        generateSelectedReport();
    }

    private static JPanel clear(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    private static JLabel value(Color color) {
        return label("\u2014", Font.BOLD, 24, color);
    }

    private static JPanel metric(JLabel title, JLabel value, Color accent) {
        JPanel card = new Card(accent);
        card.setLayout(new GridLayout(2, 1, 0, 4));
        card.add(title);
        card.add(value);
        return card;
    }

    private void updateDateFieldState() {
        boolean usesRange = reportSelector.getSelectedItem() != ReportKind.INVENTORY;
        startField.setEnabled(usesRange);
        endField.setEnabled(usesRange);
    }

    public void generateSelectedReport() {
        ReportKind kind = (ReportKind) reportSelector.getSelectedItem();
        if (kind == null) {
            kind = ReportKind.DAILY_OPERATIONS;
        }
        if (kind != ReportKind.INVENTORY && !parseDateRange()) {
            return;
        }

        try {
            Report report = switch (kind) {
                case DAILY_OPERATIONS -> buildDailyOperationsReport();
                case REVENUE -> buildRevenueReport();
                case INVENTORY -> buildInventoryReport();
            };
            renderReport(report, kind);
            statusLabel.setForeground(MUTED);
            statusLabel.setText(kind == ReportKind.INVENTORY
                    ? "Generated " + kind.displayName + " (live snapshot)"
                    : "Generated " + kind.displayName + " (" + DATE_FMT.format(startDate)
                            + " to " + DATE_FMT.format(endDate) + ")");
        } catch (RuntimeException ex) {
            statusLabel.setForeground(RED);
            statusLabel.setText("Report error: " + ex.getMessage());
        }
    }

    public void refreshReport() {
        generateSelectedReport();
    }

    private boolean parseDateRange() {
        try {
            LocalDate parsedStart = LocalDate.parse(startField.getText().trim(), DATE_FMT);
            LocalDate parsedEnd = LocalDate.parse(endField.getText().trim(), DATE_FMT);
            if (parsedEnd.isBefore(parsedStart)) {
                showError("Invalid date range", "End date cannot be earlier than start date.");
                return false;
            }
            this.startDate = parsedStart;
            this.endDate = parsedEnd;
            return true;
        } catch (DateTimeParseException ex) {
            showError("Invalid date format", "Use YYYY-MM-DD (for example: 2026-12-15).");
            return false;
        }
    }

    // ================= REPORT BUILDERS =================

    private Report buildDailyOperationsReport() {
        Map<String, String> patientNames = loadPatientNames();
        Map<String, String> doctorNames = loadDoctorNames();
        List<Patient> patients = safePatients();
        List<Appointment> appointments = collectAppointmentsInRange();
        List<QueueEntry> activeQueue = safeActiveQueue();

        appointments.sort(Comparator.comparing(
                Appointment::getDateTime, Comparator.nullsLast(Comparator.naturalOrder())));

        int completed = 0;
        int checkedIn = 0;
        int booked = 0;
        int cancelledOrNoShow = 0;

        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Appointment", "Patient", "Doctor", "Date / Time", "Status"});

        for (Appointment apt : appointments) {
            if (apt == null) continue;
            String aptId = readAppointmentId(apt);
            String patientId = apt.getPatientId() != null ? apt.getPatientId() : "\u2014";
            String doctorId = apt.getDoctorId() != null ? apt.getDoctorId() : "\u2014";
            LocalDateTime dt = apt.getDateTime();
            String status = apt.getStatus() != null ? apt.getStatus().name() : "\u2014";

            switch (status) {
                case "COMPLETED" -> completed++;
                case "CHECKED_IN", "IN_PROGRESS" -> checkedIn++;
                case "BOOKED" -> booked++;
                case "CANCELLED", "NO_SHOW" -> cancelledOrNoShow++;
                default -> {
                }
            }

            rows.add(new String[]{
                    aptId,
                    patientNames.getOrDefault(patientId, patientId),
                    doctorNames.getOrDefault(doctorId, doctorId),
                    dt != null ? TS_FMT.format(dt) : "\u2014",
                    status
            });
        }

        setMetrics(
                "Total Patients", String.valueOf(patients.size()),
                "Appointments (Range)", String.valueOf(appointments.size()),
                "Active Queue", String.valueOf(activeQueue.size())
        );

        StringBuilder content = new StringBuilder();
        content.append("CAREFLOW — DAILY OPERATIONS REPORT\n");
        content.append("Period: ").append(DATE_FMT.format(startDate))
                .append(" to ").append(DATE_FMT.format(endDate)).append("\n");
        content.append("----------------------------------------\n");
        content.append(String.format("Registered Patients : %d%n", patients.size()));
        content.append(String.format("Appointments Shown  : %d%n", appointments.size()));
        content.append(String.format("  - Completed       : %d%n", completed));
        content.append(String.format("  - Checked-In/Live : %d%n", checkedIn));
        content.append(String.format("  - Booked          : %d%n", booked));
        content.append(String.format("  - Cancel/No-Show  : %d%n", cancelledOrNoShow));
        content.append(String.format("Active Queue Entries: %d%n", activeQueue.size()));

        return new SimpleReport("Daily Operations Report", LocalDateTime.now(), content.toString(), rows);
    }

    private Report buildRevenueReport() {
        Map<String, String> patientNames = loadPatientNames();
        List<Invoice> invoices = safeInvoices();

        double totalBilled = 0.0;
        double collectedInPeriod = 0.0;
        double totalCollectedAllTime = 0.0;
        double totalDiscounts = 0.0;
        int paidCount = 0;
        int partialCount = 0;
        int unpaidCount = 0;
        Map<String, Double> byMethod = new LinkedHashMap<>();

        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Invoice", "Patient", "Total", "Paid (Period)", "Balance", "Status"});

        for (Invoice inv : invoices) {
            if (inv == null) continue;
            totalBilled += inv.getTotalAmount();
            totalCollectedAllTime += inv.getPaidAmount();
            totalDiscounts += inv.getDiscountAmount();

            InvoiceStatus st = inv.getStatus();
            if (st == InvoiceStatus.PAID) {
                paidCount++;
            } else if (st == InvoiceStatus.PARTIALLY_PAID) {
                partialCount++;
            } else {
                unpaidCount++;
            }

            double invPeriodPaid = 0.0;
            for (Payment p : inv.getPayments()) {
                if (p == null || p.getPaidAt() == null) continue;
                LocalDate paidDate = p.getPaidAt().toLocalDate();
                if (!paidDate.isBefore(startDate) && !paidDate.isAfter(endDate)) {
                    invPeriodPaid += p.getAmount();
                    String method = p.getMethod() != null ? p.getMethod().name() : "OTHER";
                    byMethod.merge(method, p.getAmount(), Double::sum);
                }
            }
            collectedInPeriod += invPeriodPaid;

            rows.add(new String[]{
                    inv.getInvoiceId(),
                    patientNames.getOrDefault(inv.getPatientId(), inv.getPatientId()),
                    money(inv.getTotalAmount()),
                    money(invPeriodPaid),
                    money(inv.getRemainingBalance()),
                    st != null ? st.name() : "\u2014"
            });
        }

        double outstanding = Math.max(0.0, totalBilled - totalCollectedAllTime);
        setMetrics(
                "Total Billed", money(totalBilled),
                "Collected (Period)", money(collectedInPeriod),
                "Outstanding", money(outstanding)
        );

        StringBuilder content = new StringBuilder();
        content.append("CAREFLOW — REVENUE & BILLING REPORT\n");
        content.append("Period: ").append(DATE_FMT.format(startDate))
                .append(" to ").append(DATE_FMT.format(endDate)).append("\n");
        content.append("----------------------------------------\n");
        content.append(String.format("Total Invoices      : %d%n", invoices.size()));
        content.append(String.format("  - Paid            : %d%n", paidCount));
        content.append(String.format("  - Partial         : %d%n", partialCount));
        content.append(String.format("  - Unpaid          : %d%n", unpaidCount));
        content.append(String.format("Total Discounts     : %s%n", money(totalDiscounts)));
        content.append(String.format("Total Billed        : %s%n", money(totalBilled)));
        content.append(String.format("Collected (Period)  : %s%n", money(collectedInPeriod)));
        content.append(String.format("Collected (All-Time): %s%n", money(totalCollectedAllTime)));
        content.append(String.format("Outstanding Balance : %s%n", money(outstanding)));
        if (!byMethod.isEmpty()) {
            content.append("\nPeriod Collection by Method:\n");
            for (Map.Entry<String, Double> entry : byMethod.entrySet()) {
                content.append(String.format("  - %-14s : %s%n", entry.getKey(), money(entry.getValue())));
            }
        }

        return new SimpleReport("Revenue & Billing Report", LocalDateTime.now(), content.toString(), rows);
    }

    private Report buildInventoryReport() {
        List<Medication> medications = safeMedications();
        int inStock = 0;
        int lowStock = 0;
        int outOfStock = 0;
        double totalValue = 0.0;

        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"ID", "Medication", "Category", "Stock", "Reorder", "Unit Price", "Status"});

        for (Medication m : medications) {
            if (m == null) continue;
            int qty = m.getStockQuantity();
            int reorder = m.getReorderLevel();
            double price = m.getUnitPrice();
            totalValue += qty * price;

            StockStatus st = m.getStockStatus();
            if (st == StockStatus.OUT_OF_STOCK) {
                outOfStock++;
            } else if (st == StockStatus.LOW_STOCK) {
                lowStock++;
            } else {
                inStock++;
            }

            rows.add(new String[]{
                    m.getMedicationId(),
                    m.getName(),
                    m.getCategory().isBlank() ? "\u2014" : m.getCategory(),
                    String.valueOf(qty),
                    String.valueOf(reorder),
                    money(price),
                    st.name()
            });
        }

        setMetrics(
                "Total Medications", String.valueOf(medications.size()),
                "Low Stock", String.valueOf(lowStock),
                "Out of Stock", String.valueOf(outOfStock)
        );

        StringBuilder content = new StringBuilder();
        content.append("CAREFLOW — PHARMACY INVENTORY REPORT\n");
        content.append("Generated: ").append(TS_FMT.format(LocalDateTime.now())).append("\n");
        content.append("----------------------------------------\n");
        content.append(String.format("Total SKUs       : %d%n", medications.size()));
        content.append(String.format("  - In Stock     : %d%n", inStock));
        content.append(String.format("  - Low Stock    : %d%n", lowStock));
        content.append(String.format("  - Out of Stock : %d%n", outOfStock));
        content.append(String.format("Inventory Value  : %s%n", money(totalValue)));
        if (lowStock + outOfStock > 0) {
            content.append("\nReorder Alerts:\n");
            for (int i = 1; i < rows.size(); i++) {
                String[] r = rows.get(i);
                if (!"IN_STOCK".equals(r[6])) {
                    content.append(String.format("  - %s (%s units, reorder <= %s) [%s]%n",
                            r[1], r[3], r[4], r[6]));
                }
            }
        }

        return new SimpleReport("Pharmacy Inventory Report", LocalDateTime.now(), content.toString(), rows);
    }

    // ================= RENDER & EXPORT =================

    public void renderReport(Report report, ReportKind kind) {
        this.currentReport = report;
        tableTitle.setText(report != null && report.getTitle() != null ? report.getTitle() : kind.displayName);

        List<String[]> rows = report != null && report.exportSummaryRows() != null
                ? report.exportSummaryRows()
                : Collections.emptyList();

        if (!rows.isEmpty()) {
            reportModel.setColumnIdentifiers(rows.get(0));
            reportModel.setRowCount(0);
            for (int i = 1; i < rows.size(); i++) {
                reportModel.addRow(rows.get(i));
            }
        } else {
            reportModel.setColumnIdentifiers(new Object[]{"Metric", "Value", "Status"});
            reportModel.setRowCount(0);
        }
        applyStatusRenderer();

        metaGrid.removeAll();
        addMetaRow("Report", report != null ? report.getTitle() : "\u2014");
        addMetaRow("Period", kind == ReportKind.INVENTORY
                ? "Live Snapshot"
                : DATE_FMT.format(startDate) + " \u2192 " + DATE_FMT.format(endDate));
        addMetaRow("Generated", report != null && report.getGeneratedAt() != null
                ? TS_FMT.format(report.getGeneratedAt()) : "\u2014");
        addMetaRow("Records", String.valueOf(Math.max(0, rows.size() - 1)));
        metaGrid.revalidate();
        metaGrid.repaint();

        previewArea.setText(report != null && report.generateContent() != null
                ? report.generateContent() : "No report content available.");
        previewArea.setCaretPosition(0);

        boolean hasReport = report != null;
        exportCsvBtn.setEnabled(hasReport);
        exportTxtBtn.setEnabled(hasReport);
    }

    private void applyStatusRenderer() {
        for (int col = 0; col < reportTable.getColumnCount(); col++) {
            String header = reportTable.getColumnName(col);
            if (header != null && header.toLowerCase(Locale.ROOT).contains("status")) {
                reportTable.getColumnModel().getColumn(col).setCellRenderer(new StatusRenderer());
            }
        }
    }

    private void addMetaRow(String name, String text) {
        metaGrid.add(label(name, Font.PLAIN, 12, MUTED));
        metaGrid.add(label(text != null ? text : "\u2014", Font.BOLD, 12, INK));
    }

    private void setMetrics(String t1, String v1, String t2, String v2, String t3, String v3) {
        metricTitle1.setText(t1);
        metricVal1.setText(v1);
        metricTitle2.setText(t2);
        metricVal2.setText(v2);
        metricTitle3.setText(t3);
        metricVal3.setText(v3);
    }

    private void exportReport(boolean asCsv) {
        if (currentReport == null) {
            return;
        }
        String ext = asCsv ? "csv" : "txt";
        String baseName = currentReport.getTitle().toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_|_$", "");

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Report as " + ext.toUpperCase(Locale.ROOT));
        chooser.setSelectedFile(new java.io.File(baseName + "_" + DATE_FMT.format(LocalDate.now()) + "." + ext));
        chooser.setFileFilter(new FileNameExtensionFilter(ext.toUpperCase(Locale.ROOT) + " Files (*." + ext + ")", ext));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path target = chooser.getSelectedFile().toPath();
        if (!target.getFileName().toString().toLowerCase(Locale.ROOT).endsWith("." + ext)) {
            target = target.resolveSibling(target.getFileName().toString() + "." + ext);
        }

        try {
            String output = asCsv ? toCsv(currentReport.exportSummaryRows()) : currentReport.generateContent();
            Files.writeString(target, output, StandardCharsets.UTF_8);
            statusLabel.setForeground(GREEN);
            statusLabel.setText("Exported to " + target.toAbsolutePath());
        } catch (IOException ex) {
            showError("Export failed", ex.getMessage());
        }
    }

    private static String toCsv(List<String[]> rows) {
        if (rows == null || rows.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String[] row : rows) {
            if (row == null) continue;
            for (int i = 0; i < row.length; i++) {
                if (i > 0) sb.append(',');
                sb.append(escapeCsv(row[i]));
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    private static String escapeCsv(String value) {
        if (value == null) return "";
        boolean needsQuotes = value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r");
        if (!needsQuotes) return value;
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // ================= SAFE FACADE HELPERS =================

    private List<Appointment> collectAppointmentsInRange() {
        List<Appointment> collected = new ArrayList<>();
        long days = Math.min(ChronoUnit.DAYS.between(startDate, endDate), 90);
        for (long i = 0; i <= days; i++) {
            LocalDate day = startDate.plusDays(i);
            try {
                List<Appointment> dayList = facade.getAppointmentsByDate(day);
                if (dayList != null) {
                    collected.addAll(dayList);
                }
            } catch (RuntimeException ignored) {
                break;
            }
        }
        return collected;
    }

    private List<Patient> safePatients() {
        try {
            List<Patient> list = facade.getAllPatients();
            return list != null ? list : Collections.emptyList();
        } catch (RuntimeException ignored) {
            return Collections.emptyList();
        }
    }

    private List<Doctor> safeDoctors() {
        try {
            List<Doctor> list = facade.getAllDoctors();
            return list != null ? list : Collections.emptyList();
        } catch (RuntimeException ignored) {
            return Collections.emptyList();
        }
    }

    private List<Invoice> safeInvoices() {
        try {
            List<Invoice> list = facade.getAllInvoices();
            return list != null ? list : Collections.emptyList();
        } catch (RuntimeException ignored) {
            return Collections.emptyList();
        }
    }

    private List<Medication> safeMedications() {
        try {
            List<Medication> list = facade.getAllMedications();
            return list != null ? list : Collections.emptyList();
        } catch (RuntimeException ignored) {
            return Collections.emptyList();
        }
    }

    private List<QueueEntry> safeActiveQueue() {
        try {
            List<QueueEntry> list = facade.getAllActiveQueueEntries();
            return list != null ? list : Collections.emptyList();
        } catch (RuntimeException ignored) {
            return Collections.emptyList();
        }
    }

    private Map<String, String> loadPatientNames() {
        Map<String, String> map = new HashMap<>();
        for (Patient p : safePatients()) {
            if (p != null && p.getId() != null) {
                map.put(p.getId(), p.getFullName());
            }
        }
        return map;
    }

    private Map<String, String> loadDoctorNames() {
        Map<String, String> map = new HashMap<>();
        for (Doctor d : safeDoctors()) {
            if (d != null && d.getId() != null) {
                map.put(d.getId(), d.getFullName());
            }
        }
        return map;
    }

    private static String readAppointmentId(Appointment apt) {
        for (String field : new String[]{"appointmentId", "id"}) {
            try {
                Field f = apt.getClass().getDeclaredField(field);
                f.setAccessible(true);
                Object val = f.get(apt);
                if (val instanceof String s && !s.isBlank()) return s;
            } catch (Exception ignored) {
            }
        }
        return "\u2014";
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void onHospitalEvent(HospitalEvent event) {
        if (event != null) {
            SwingUtilities.invokeLater(this::refreshReport);
        }
    }

    private static final class SimpleReport implements Report {
        private final String title;
        private final LocalDateTime generatedAt;
        private final String content;
        private final List<String[]> rows;

        SimpleReport(String title, LocalDateTime generatedAt, String content, List<String[]> rows) {
            this.title = title;
            this.generatedAt = generatedAt;
            this.content = content;
            this.rows = rows;
        }

        @Override
        public String getTitle() {
            return title;
        }

        @Override
        public LocalDateTime getGeneratedAt() {
            return generatedAt;
        }

        @Override
        public String generateContent() {
            return content;
        }

        @Override
        public List<String[]> exportSummaryRows() {
            return rows;
        }
    }
}