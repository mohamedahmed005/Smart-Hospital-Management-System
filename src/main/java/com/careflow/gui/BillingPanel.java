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
import java.awt.LayoutManager;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import static com.careflow.gui.UiTheme.BACKGROUND;
import static com.careflow.gui.UiTheme.BLUE;
import static com.careflow.gui.UiTheme.BORDER;
import com.careflow.gui.UiTheme.Card;
import static com.careflow.gui.UiTheme.GREEN;
import static com.careflow.gui.UiTheme.INK;
import static com.careflow.gui.UiTheme.MUTED;
import static com.careflow.gui.UiTheme.RED;
import static com.careflow.gui.UiTheme.STRIPE;
import com.careflow.gui.UiTheme.StatusRenderer;
import static com.careflow.gui.UiTheme.TEAL;
import static com.careflow.gui.UiTheme.TEAL_LIGHT;
import static com.careflow.gui.UiTheme.TEAL_TINT;
import static com.careflow.gui.UiTheme.button;
import static com.careflow.gui.UiTheme.font;
import static com.careflow.gui.UiTheme.label;
import static com.careflow.gui.UiTheme.money;
import static com.careflow.gui.UiTheme.readOnlyModel;
import static com.careflow.gui.UiTheme.secondaryButton;
import static com.careflow.gui.UiTheme.smooth;
import static com.careflow.gui.UiTheme.styleComboBox;
import static com.careflow.gui.UiTheme.styleField;
import static com.careflow.gui.UiTheme.styleTable;
import com.careflow.model.Invoice;
import com.careflow.model.InvoiceItem;
import com.careflow.model.InvoiceStatus;
import com.careflow.model.Patient;
import com.careflow.model.Payment;
import com.careflow.model.PaymentMethod;
import com.careflow.pattern.facade.IHospitalFacade;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventListener;

public final class BillingPanel extends JPanel implements HospitalEventListener {

    private enum StatusFilter {
        ALL("All"),
        UNPAID("Unpaid"),
        PARTIALLY_PAID("Partial"),
        PAID("Paid");

        private final String label;

        StatusFilter(String label) {
            this.label = label;
        }
    }

    private static final DateTimeFormatter PAY_DATE_FMT = DateTimeFormatter.ofPattern("dd MMM, hh:mm a");

    private final IHospitalFacade facade;
    private String selectedInvoiceId;
    private StatusFilter activeFilter = StatusFilter.ALL;

    private List<Invoice> allInvoices = new ArrayList<>();
    private final List<Invoice> shown = new ArrayList<>();
    private final Map<String, String> patientNames = new HashMap<>();

    private final DefaultTableModel invoiceModel =
            readOnlyModel("Invoice", "Patient", "Total", "Balance", "Status");
    private final DefaultTableModel itemsModel =
            readOnlyModel("Item", "Qty", "Price", "Total");
    private final DefaultTableModel paymentModel =
            readOnlyModel("Date", "Method", "Amount");

    private final JTable invoiceTable = new JTable(invoiceModel);
    private final JTable itemsTable = new JTable(itemsModel);
    private final JTable paymentTable = new JTable(paymentModel);

    private final JLabel billed = value(INK);
    private final JLabel collected = value(GREEN);
    private final JLabel outstanding = value(RED);
    private final JLabel countBadge = label("", Font.BOLD, 11, TEAL);

    private final JTextField searchField = new JTextField(16);
    private final Map<StatusFilter, FilterChip> filterChips = new EnumMap<>(StatusFilter.class);

    private final JPanel details = new JPanel(new GridLayout(0, 2, 8, 6));
    private final JButton payButton = button("Record Payment", this::askPayment);
    private final JLabel statusLabel = label(" ", Font.PLAIN, 12, MUTED);

    public BillingPanel(IHospitalFacade facade) {
        if (facade == null) {
            throw new IllegalArgumentException("Hospital facade cannot be null.");
        }
        this.facade = facade;
        setLayout(new BorderLayout(16, 16));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(24, 26, 16, 26));

        JPanel actions = clear(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.add(button("+ New Invoice", this::askInvoice));
        actions.add(secondaryButton("Refresh", this::refreshInvoices));

        JPanel header = clear(new BorderLayout());
        header.add(label("Billing & Invoices", Font.BOLD, 28, INK), BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        JPanel metrics = clear(new GridLayout(1, 3, 14, 0));
        metrics.add(metric("Total Billed", billed, BLUE));
        metrics.add(metric("Collected", collected, GREEN));
        metrics.add(metric("Outstanding", outstanding, RED));

        JPanel top = clear(new BorderLayout(0, 16));
        top.add(header, BorderLayout.NORTH);
        top.add(metrics, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        styleTable(invoiceTable);
        invoiceTable.setRowHeight(38);
        alignStatusColumn();
        invoiceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        invoiceTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int viewRow = invoiceTable.getSelectedRow();
            if (viewRow >= 0) {
                int modelRow = invoiceTable.convertRowIndexToModel(viewRow);
                if (modelRow >= 0 && modelRow < shown.size()) {
                    renderInvoiceDetails(shown.get(modelRow));
                    return;
                }
            }
            renderInvoiceDetails(null);
        });

        styleTable(itemsTable);
        itemsTable.setRowHeight(30);
        itemsTable.setAutoCreateRowSorter(false);

        styleTable(paymentTable);
        paymentTable.setRowHeight(30);
        paymentTable.setAutoCreateRowSorter(false);

        add(buildInvoicesCard(), BorderLayout.CENTER);
        add(buildSideCard(), BorderLayout.EAST);
        add(statusLabel, BorderLayout.SOUTH);

        refreshInvoices();
    }

    private JPanel buildInvoicesCard() {
        JPanel card = new Card(null);

        JPanel topArea = new JPanel();
        topArea.setOpaque(false);
        topArea.setLayout(new BoxLayout(topArea, BoxLayout.Y_AXIS));

        JPanel titleRow = clear(new BorderLayout(10, 0));
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel titleLeft = clear(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleLeft.add(label("Invoices", Font.BOLD, 15, INK));
        titleLeft.add(countBadge);

        styleField(searchField);
        searchField.setToolTipText("Search by invoice ID or patient name");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });

        JPanel searchRow = clear(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchRow.add(label("Search:", Font.PLAIN, 12, MUTED));
        searchRow.add(searchField);
        searchRow.add(secondaryButton("Clear", () -> searchField.setText("")));

        titleRow.add(titleLeft, BorderLayout.WEST);
        titleRow.add(searchRow, BorderLayout.EAST);

        JPanel chipsRow = clear(new FlowLayout(FlowLayout.LEFT, 6, 6));
        chipsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (StatusFilter filter : StatusFilter.values()) {
            FilterChip chip = new FilterChip(filter.label);
            chip.setSelectedState(filter == activeFilter);
            chip.addActionListener(e -> {
                activeFilter = filter;
                filterChips.forEach((f, c) -> c.setSelectedState(f == activeFilter));
                applyFilter();
            });
            filterChips.put(filter, chip);
            chipsRow.add(chip);
        }

        topArea.add(titleRow);
        topArea.add(chipsRow);

        JScrollPane scroll = new JScrollPane(invoiceTable);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER));
        scroll.getViewport().setBackground(Color.WHITE);

        card.add(topArea, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildSideCard() {
        JPanel side = new Card(null);
        side.setPreferredSize(new Dimension(370, 0));

        details.setOpaque(false);
        JPanel detailsWrap = clear(new BorderLayout(0, 10));
        detailsWrap.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(0, 0, 12, 0)));
        detailsWrap.add(label("Invoice Details", Font.BOLD, 15, INK), BorderLayout.NORTH);
        detailsWrap.add(details, BorderLayout.CENTER);

        JScrollPane itemsScroll = new JScrollPane(itemsTable);
        itemsScroll.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        itemsScroll.getViewport().setBackground(Color.WHITE);

        JScrollPane paymentsScroll = new JScrollPane(paymentTable);
        paymentsScroll.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        paymentsScroll.getViewport().setBackground(Color.WHITE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(font(Font.BOLD, 12));
        tabs.addTab("Line Items", itemsScroll);
        tabs.addTab("Payments", paymentsScroll);

        side.add(detailsWrap, BorderLayout.NORTH);
        side.add(tabs, BorderLayout.CENTER);
        side.add(payButton, BorderLayout.SOUTH);
        return side;
    }

    private void alignStatusColumn() {
        TableCellRenderer baseHeader = invoiceTable.getTableHeader().getDefaultRenderer();
        invoiceTable.getColumnModel().getColumn(4).setHeaderRenderer(
                (table, value, selected, focused, row, column) -> {
                    Component c = baseHeader.getTableCellRendererComponent(
                            table, value, selected, focused, row, column);
                    if (c instanceof JLabel heading) {
                        heading.setHorizontalAlignment(SwingConstants.CENTER);
                    }
                    return c;
                });
        invoiceTable.getColumnModel().getColumn(4).setCellRenderer(new StatusRenderer());
    }

    private static JPanel clear(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    private static JLabel value(Color color) {
        return label("\u2014", Font.BOLD, 24, color);
    }

    private static JPanel metric(String title, JLabel value, Color accent) {
        JPanel card = new Card(accent);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel t = label(title, Font.BOLD, 12, MUTED);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(t);
        card.add(Box.createVerticalStrut(6));
        card.add(value);
        return card;
    }

    // ================= DATA & FILTERING =================

    public void refreshInvoices() {
        try {
            loadPatientNamesSafely();
            List<Invoice> fetched = facade.getAllInvoices();
            allInvoices = fetched != null ? new ArrayList<>(fetched) : new ArrayList<>();

            double total = 0;
            double paid = 0;
            for (Invoice i : allInvoices) {
                if (i == null) continue;
                total += i.getTotalAmount();
                paid += i.getPaidAmount();
            }
            billed.setText(money(total));
            collected.setText(money(paid));
            outstanding.setText(money(Math.max(0.0, total - paid)));

            applyFilter();
            statusLabel.setForeground(MUTED);
            statusLabel.setText(" ");
        } catch (RuntimeException ex) {
            statusLabel.setForeground(RED);
            statusLabel.setText("Billing error: " + ex.getMessage());
        }
    }

    private void applyFilter() {
        String keep = selectedInvoiceId;
        String query = searchField.getText().trim().toLowerCase(Locale.ROOT);

        shown.clear();
        invoiceModel.setRowCount(0);

        for (Invoice inv : allInvoices) {
            if (inv == null) continue;
            if (!matchesStatusFilter(inv)) continue;

            String pName = patientName(inv.getPatientId());
            if (!query.isEmpty()) {
                String haystack = (inv.getInvoiceId() + " " + pName + " " + inv.getConsultationId())
                        .toLowerCase(Locale.ROOT);
                if (!haystack.contains(query)) continue;
            }

            shown.add(inv);
            String statusText = inv.getStatus() != null ? inv.getStatus().name() : "\u2014";
            invoiceModel.addRow(new Object[]{
                    inv.getInvoiceId(),
                    pName,
                    money(inv.getTotalAmount()),
                    money(inv.getRemainingBalance()),
                    statusText
            });
        }

        countBadge.setText(shown.size() == allInvoices.size()
                ? "(" + allInvoices.size() + ")"
                : "(" + shown.size() + " of " + allInvoices.size() + ")");

        renderInvoiceDetails(null);
        if (keep != null) {
            for (int r = 0; r < shown.size(); r++) {
                if (keep.equals(shown.get(r).getInvoiceId())) {
                    int viewRow = invoiceTable.convertRowIndexToView(r);
                    if (viewRow >= 0) {
                        invoiceTable.setRowSelectionInterval(viewRow, viewRow);
                    }
                    break;
                }
            }
        }
    }

    private boolean matchesStatusFilter(Invoice inv) {
        InvoiceStatus st = inv.getStatus();
        return switch (activeFilter) {
            case ALL -> true;
            case UNPAID -> st == InvoiceStatus.UNPAID;
            case PARTIALLY_PAID -> st == InvoiceStatus.PARTIALLY_PAID;
            case PAID -> st == InvoiceStatus.PAID;
        };
    }

    private void loadPatientNamesSafely() {
        patientNames.clear();
        try {
            List<Patient> patients = facade.getAllPatients();
            if (patients != null) {
                for (Patient p : patients) {
                    if (p != null && p.getId() != null) {
                        patientNames.put(p.getId(), p.getFullName());
                    }
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private String patientName(String id) {
        if (id == null || id.isBlank()) {
            return "\u2014";
        }
        return patientNames.getOrDefault(id, id);
    }

    // ================= ACTIONS =================

    public void onGenerateInvoice(String consultationId, double discountAmount) {
        String title = "Could not generate invoice";
        if (consultationId == null || consultationId.isBlank()
                || !Double.isFinite(discountAmount) || discountAmount < 0) {
            error(title, "Enter a consultation ID and a discount of zero or more.");
            return;
        }
        try {
            Invoice created = facade.generateInvoice(consultationId.trim(), discountAmount);
            selectedInvoiceId = created != null ? created.getInvoiceId() : null;
            refreshInvoices();
            statusLabel.setForeground(GREEN);
            statusLabel.setText("Invoice generated successfully.");
        } catch (RuntimeException ex) {
            error(title, ex.getMessage());
        }
    }

    public void onProcessPayment(String invoiceId, double amount, PaymentMethod method) {
        if (invoiceId == null || invoiceId.isBlank() || method == null
                || !Double.isFinite(amount) || amount <= 0) {
            showPaymentError("Choose a method and enter an amount above zero.");
            return;
        }
        try {
            facade.recordPayment(invoiceId.trim(), amount, method);
            selectedInvoiceId = invoiceId.trim();
            refreshInvoices();
            statusLabel.setForeground(GREEN);
            statusLabel.setText("Recorded payment of " + money(amount) + " for " + invoiceId.trim());
        } catch (RuntimeException ex) {
            showPaymentError(ex.getMessage());
        }
    }

    // ================= DETAILS & TABLES =================

    public void renderInvoiceDetails(Invoice invoice) {
        selectedInvoiceId = invoice == null ? null : invoice.getInvoiceId();
        details.removeAll();
        if (invoice == null) {
            details.add(label("Select an invoice to inspect", Font.PLAIN, 13, MUTED));
            renderLineItems(Collections.emptyList());
            renderPaymentHistory(Collections.emptyList());
        } else {
            row("Invoice", invoice.getInvoiceId());
            row("Patient", patientName(invoice.getPatientId()));
            row("Consultation", invoice.getConsultationId());
            row("Subtotal", money(invoice.getSubtotal()));
            row("Discount", money(invoice.getDiscountAmount()));
            row("Total", money(invoice.getTotalAmount()));
            row("Paid", money(invoice.getPaidAmount()));
            row("Balance", money(invoice.getRemainingBalance()));
            renderLineItems(invoice.getItems());
            renderPaymentHistory(invoice.getPayments());
        }
        payButton.setEnabled(invoice != null && invoice.getRemainingBalance() > 0);
        details.revalidate();
        details.repaint();
    }

    private void renderLineItems(List<InvoiceItem> items) {
        itemsModel.setRowCount(0);
        if (items == null) return;
        for (InvoiceItem item : items) {
            if (item == null) continue;
            itemsModel.addRow(new Object[]{
                    item.getDescription(),
                    item.getQuantity(),
                    money(item.getUnitPrice()),
                    money(item.getLineTotal())
            });
        }
    }

    public void renderPaymentHistory(List<Payment> payments) {
        paymentModel.setRowCount(0);
        if (payments == null) return;
        for (Payment p : payments) {
            if (p == null) continue;
            String dateText = p.getPaidAt() != null ? PAY_DATE_FMT.format(p.getPaidAt()) : "\u2014";
            String methodText = p.getMethod() != null ? p.getMethod().name() : "\u2014";
            paymentModel.addRow(new Object[]{dateText, methodText, money(p.getAmount())});
        }
    }

    private void row(String name, String text) {
        details.add(label(name, Font.PLAIN, 12, MUTED));
        details.add(label(text != null && !text.isBlank() ? text : "\u2014", Font.BOLD, 12, INK));
    }

    // ================= DIALOGS =================

    private void askInvoice() {
        JTextField consultation = new JTextField(16);
        JTextField discount = new JTextField("0", 16);
        styleField(consultation);
        styleField(discount);

        if (!confirm("New Invoice",
                label("Consultation ID:", Font.BOLD, 12, INK), consultation,
                label("Discount (EGP):", Font.BOLD, 12, INK), discount)) {
            return;
        }
        try {
            onGenerateInvoice(consultation.getText().trim(),
                    Double.parseDouble(discount.getText().trim()));
        } catch (NumberFormatException ex) {
            error("Could not generate invoice", "Discount must be a valid number.");
        }
    }

    private void askPayment() {
        int viewRow = invoiceTable.getSelectedRow();
        if (viewRow < 0) return;
        int modelRow = invoiceTable.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= shown.size()) return;

        Invoice invoice = shown.get(modelRow);
        JTextField amount = new JTextField(
                String.format(Locale.US, "%.2f", invoice.getRemainingBalance()), 16);
        JComboBox<PaymentMethod> method = new JComboBox<>(PaymentMethod.values());
        styleField(amount);
        styleComboBox(method, 180);

        if (!confirm("Record Payment · " + invoice.getInvoiceId(),
                label("Amount (EGP):", Font.BOLD, 12, INK), amount,
                label("Payment Method:", Font.BOLD, 12, INK), method)) {
            return;
        }
        try {
            onProcessPayment(invoice.getInvoiceId(),
                    Double.parseDouble(amount.getText().trim()),
                    (PaymentMethod) method.getSelectedItem());
        } catch (NumberFormatException ex) {
            showPaymentError("Amount must be a valid number.");
        }
    }

    private boolean confirm(String title, Object... form) {
        return JOptionPane.showConfirmDialog(this, form, title, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private void error(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    public void showPaymentError(String message) {
        error("Payment failed", message);
    }

    @Override
    public void onHospitalEvent(HospitalEvent event) {
        if (event != null) {
            SwingUtilities.invokeLater(this::refreshInvoices);
        }
    }

    // ================= FILTER CHIP =================

    private static final class FilterChip extends JButton {
        private boolean active;

        FilterChip(String text) {
            super(text);
            setFont(font(Font.BOLD, 11));
            setBorder(new EmptyBorder(5, 11, 5, 11));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setForeground(MUTED);
        }

        void setSelectedState(boolean active) {
            this.active = active;
            setForeground(active ? TEAL : MUTED);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            if (active) {
                g2.setColor(TEAL_TINT);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(TEAL_LIGHT);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            } else {
                g2.setColor(getModel().isRollover() ? STRIPE : Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}