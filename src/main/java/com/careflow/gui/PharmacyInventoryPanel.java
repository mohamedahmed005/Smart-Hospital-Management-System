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
import static com.careflow.gui.UiTheme.tableCard;

import com.careflow.exception.HospitalException;
import com.careflow.exception.ValidationException;
import com.careflow.model.DispenseRecord;
import com.careflow.model.Medication;
import com.careflow.model.Prescription;
import com.careflow.model.PrescriptionItem;
import com.careflow.model.User;
import com.careflow.pattern.facade.IHospitalFacade;
import com.careflow.pattern.observer.EventType;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventListener;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PharmacyInventoryPanel extends JPanel implements HospitalEventListener {
    private static final int STATUS_COLUMN = 6;
    private static final int PRESCRIPTION_STATUS_COLUMN = 3;
    private static final Set<EventType> REFRESH_EVENTS = EnumSet.of(
            EventType.PRESCRIPTION_CREATED, EventType.PRESCRIPTION_DISPENSED,
            EventType.PRESCRIPTION_PARTIALLY_DISPENSED, EventType.PRESCRIPTION_REJECTED, EventType.LOW_STOCK_ALERT);

    private final IHospitalFacade facade;
    private String searchQuery;

    private final JTextField searchField = UiTheme.textField("", 18, "Search by name or category");
    private final DefaultTableModel inventoryModel = readOnlyModel(
            "ID", "Name", "Category", "Stock", "Reorder Level", "Unit Price", "Status");
    private final DefaultTableModel prescriptionModel = readOnlyModel(
            "Prescription", "Patient", "Doctor", "Status", "Items (dispensed/prescribed)");
    private final JTable inventoryTable = new JTable(inventoryModel);
    private final JTable prescriptionTable = new JTable(prescriptionModel);
    private final JLabel statusLabel = label(" ", Font.PLAIN, 12, MUTED);

    public PharmacyInventoryPanel(IHospitalFacade facade) {
        this.facade = facade;
        this.searchQuery = "";
        buildLayout();
        refreshInventoryAndPrescriptions();
    }

    public void refreshInventoryAndPrescriptions() {
        try {
            List<Medication> medications = searchQuery.isBlank()
                    ? facade.getAllMedications()
                    : facade.searchMedications(searchQuery);
            inventoryModel.setRowCount(0);
            for (Medication med : medications) {
                inventoryModel.addRow(new Object[]{med.getMedicationId(), med.getName(), med.getCategory(),
                        med.getStockQuantity(), med.getReorderLevel(), money(med.getUnitPrice()),
                        med.getStockStatus()});
            }
            prescriptionModel.setRowCount(0);
            for (Prescription prescription : facade.getPendingPrescriptions()) {
                prescriptionModel.addRow(new Object[]{prescription.getPrescriptionId(), prescription.getPatientId(),
                        prescription.getDoctorId(), prescription.getStatus(), describeItems(prescription)});
            }
            setStatus(medications.size() + " medications, " + prescriptionModel.getRowCount()
                    + " prescriptions awaiting dispensing", false);
        } catch (RuntimeException e) {
            setStatus("Could not load pharmacy data: " + e.getMessage(), true);
        }
    }

    public void onSearchMedication(String query) {
        searchQuery = query == null ? "" : query.trim();
        refreshInventoryAndPrescriptions();
    }

    public void onAddMedication() {
        JTextField nameField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField stockField = new JTextField("0");
        JTextField reorderField = new JTextField("10");
        JTextField priceField = new JTextField("0.00");
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Name"));
        form.add(nameField);
        form.add(new JLabel("Category"));
        form.add(categoryField);
        form.add(new JLabel("Initial stock"));
        form.add(stockField);
        form.add(new JLabel("Reorder level"));
        form.add(reorderField);
        form.add(new JLabel("Unit price"));
        form.add(priceField);
        if (JOptionPane.showConfirmDialog(this, form, "Add Medication",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        runAction(() -> {
            Medication medication = new Medication(nextMedicationId(), nameField.getText().trim(),
                    categoryField.getText().trim(), parseInt(stockField.getText(), "Initial stock"),
                    parseInt(reorderField.getText(), "Reorder level"), parseDouble(priceField.getText(), "Unit price"));
            facade.addMedication(medication);
            refreshInventoryAndPrescriptions();
            setStatus("Added " + medication.getName() + " (" + medication.getMedicationId() + ")", false);
        });
    }

    public void onAddStock(String medicationId, int qty) {
        runAction(() -> {
            facade.restockMedication(medicationId, qty);
            refreshInventoryAndPrescriptions();
            setStatus("Added " + qty + " units to " + medicationId, false);
        });
    }

    public void onDispensePrescription(String prescriptionId) {
        runAction(() -> {
            List<DispenseRecord> records = facade.dispensePrescription(prescriptionId, currentPharmacistId());
            refreshInventoryAndPrescriptions();
            setStatus(summarize(records), false);
        });
    }

    public void onDispenseRemaining(String prescriptionId) {
        runAction(() -> {
            List<DispenseRecord> records = facade.dispenseRemaining(prescriptionId, currentPharmacistId());
            refreshInventoryAndPrescriptions();
            setStatus(summarize(records), false);
        });
    }

    public void onRejectPrescription(String prescriptionId, String reason) {
        runAction(() -> {
            facade.rejectPrescription(prescriptionId, reason);
            refreshInventoryAndPrescriptions();
            setStatus("Prescription " + prescriptionId + " rejected", false);
        });
    }

    @Override
    public void onHospitalEvent(HospitalEvent event) {
        if (!REFRESH_EVENTS.contains(event.getEventType())) {
            return;
        }
        SwingUtilities.invokeLater(() -> {
            refreshInventoryAndPrescriptions();
            if (event.getEventType() == EventType.LOW_STOCK_ALERT) {
                setStatus("Low stock alert: " + event.getMessage(), true);
            }
        });
    }

    private void buildLayout() {
        setLayout(new BorderLayout(16, 16));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(24, 26, 16, 26));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(searchField);
        actions.add(secondaryButton("Search", () -> onSearchMedication(searchField.getText())));
        actions.add(secondaryButton("Clear", () -> {
            searchField.setText("");
            onSearchMedication("");
        }));
        actions.add(button("+ Add Medication", this::onAddMedication));
        actions.add(secondaryButton("Add Stock", this::promptAddStock));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(label("Pharmacy & Inventory", Font.BOLD, 28, INK), BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        styleField(searchField);
        styleTable(inventoryTable);
        styleTable(prescriptionTable);
        inventoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        prescriptionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        inventoryTable.getColumnModel().getColumn(STATUS_COLUMN).setCellRenderer(new UiTheme.StatusRenderer());
        prescriptionTable.getColumnModel().getColumn(PRESCRIPTION_STATUS_COLUMN)
                .setCellRenderer(new UiTheme.StatusRenderer());

        JPanel inventoryCard = tableCard(label("Medication inventory", Font.BOLD, 15, INK), inventoryTable);

        JPanel prescriptionCard = tableCard(
                label("Prescriptions awaiting dispensing", Font.BOLD, 15, INK), prescriptionTable);
        JPanel prescriptionButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        prescriptionButtons.setOpaque(false);
        prescriptionButtons.add(button("Dispense", () -> withSelectedPrescription(this::onDispensePrescription)));
        prescriptionButtons.add(secondaryButton("Dispense Remaining",
                () -> withSelectedPrescription(this::onDispenseRemaining)));
        prescriptionButtons.add(secondaryButton("Reject", () -> withSelectedPrescription(this::promptReject)));
        prescriptionCard.add(prescriptionButtons, BorderLayout.SOUTH);

        JPanel center = new JPanel(new GridLayout(2, 1, 0, 16));
        center.setOpaque(false);
        center.add(inventoryCard);
        center.add(prescriptionCard);
        add(center, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    private void promptAddStock() {
        String medicationId = selectedValue(inventoryTable);
        if (medicationId == null) {
            showError("Select a medication first.");
            return;
        }
        String input = JOptionPane.showInputDialog(this, "Quantity to add to " + medicationId + ":",
                "Add Stock", JOptionPane.PLAIN_MESSAGE);
        if (input == null) {
            return;
        }
        runAction(() -> onAddStock(medicationId, parseInt(input, "Quantity")));
    }

    private void promptReject(String prescriptionId) {
        String reason = JOptionPane.showInputDialog(this, "Reason for rejecting " + prescriptionId + ":",
                "Reject Prescription", JOptionPane.PLAIN_MESSAGE);
        if (reason != null) {
            onRejectPrescription(prescriptionId, reason);
        }
    }

    private void withSelectedPrescription(Consumer<String> action) {
        String prescriptionId = selectedValue(prescriptionTable);
        if (prescriptionId == null) {
            showError("Select a prescription first.");
            return;
        }
        action.accept(prescriptionId);
    }

    private String currentPharmacistId() {
        return facade.getCurrentUser().map(User::getId).orElse(null);
    }

    private String describeItems(Prescription prescription) {
        return prescription.getItems().stream()
                .map(this::describeItem)
                .collect(Collectors.joining(", "));
    }

    private String describeItem(PrescriptionItem item) {
        return medicationLabel(item) + " " + item.getDispensedQty() + "/" + item.getPrescribedQty();
    }

    private String medicationLabel(PrescriptionItem item) {
        return facade.getAllMedications().stream()
                .filter(med -> med.getMedicationId().equals(item.getMedicationId()))
                .map(Medication::getName)
                .findFirst()
                .orElse(String.valueOf(item.getMedicationId()));
    }

    private String summarize(List<DispenseRecord> records) {
        return records.stream().map(DispenseRecord::formatSummary).collect(Collectors.joining(" | "));
    }

    private String nextMedicationId() {
        int next = facade.getAllMedications().size() + 1;
        while (true) {
            String candidate = String.format("MED-%03d", next);
            boolean taken = facade.getAllMedications().stream()
                    .anyMatch(med -> med.getMedicationId().equals(candidate));
            if (!taken) {
                return candidate;
            }
            next++;
        }
    }

    private int parseInt(String text, String fieldName) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName, fieldName + " must be a whole number.");
        }
    }

    private double parseDouble(String text, String fieldName) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName, fieldName + " must be a number.");
        }
    }

    private String selectedValue(JTable table) {
        int row = table.getSelectedRow();
        return row < 0 ? null : String.valueOf(table.getValueAt(row, 0));
    }

    private void runAction(Runnable action) {
        try {
            action.run();
        } catch (HospitalException e) {
            showError(e.getMessage());
        } catch (RuntimeException e) {
            showError("Unexpected error: " + e.getMessage());
        }
    }

    private void showError(String message) {
        setStatus(message, true);
        JOptionPane.showMessageDialog(this, message, "Pharmacy", JOptionPane.ERROR_MESSAGE);
    }

    private void setStatus(String message, boolean error) {
        statusLabel.setForeground(error ? RED : MUTED);
        statusLabel.setText(message);
    }
}