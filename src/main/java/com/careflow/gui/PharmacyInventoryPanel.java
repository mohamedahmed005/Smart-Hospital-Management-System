package com.careflow.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.UUID;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.careflow.model.DispenseRecord;
import com.careflow.model.Medication;
import com.careflow.model.Person;
import com.careflow.model.Prescription;
import com.careflow.pattern.facade.IHospitalFacade;
import com.careflow.pattern.observer.HospitalEvent;
import com.careflow.pattern.observer.HospitalEventListener;

public class PharmacyInventoryPanel extends JPanel implements HospitalEventListener {
    private final IHospitalFacade facade;
    private String searchQuery;

    private final JTextField searchField;
    private final DefaultTableModel medModel;
    private final JTable medTable;

    private final DefaultTableModel rxModel;
    private final JTable rxTable;
    private final JLabel statusLabel;

    public PharmacyInventoryPanel(IHospitalFacade facade) {
        this.facade = facade;
        this.searchQuery = "";

        setLayout(new BorderLayout(14, 14));
        setBackground(UiTheme.BACKGROUND);
        setBorder(new EmptyBorder(18, 18, 18, 18));

        // Initialize tables and models first so lambdas can reference them safely
        medModel = UiTheme.readOnlyModel("Med ID", "Name", "Stock", "Unit Price", "Status");
        medTable = new JTable(medModel);
        medTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(medTable);
        medTable.getColumnModel().getColumn(4).setCellRenderer(new UiTheme.StatusRenderer());

        rxModel = UiTheme.readOnlyModel("Rx ID", "Patient ID", "Items", "Status");
        rxTable = new JTable(rxModel);
        rxTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(rxTable);
        rxTable.getColumnModel().getColumn(3).setCellRenderer(new UiTheme.StatusRenderer());

        // Top bar card
        JPanel topCard = new UiTheme.Card(UiTheme.GREEN);
        JPanel topRow = new JPanel(new BorderLayout(12, 0));
        topRow.setOpaque(false);

        JPanel searchGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchGroup.setOpaque(false);
        searchField = UiTheme.textField("", 20, "Search medication by ID or name");
        searchField.addActionListener(e -> onSearchMedication(searchField.getText()));
        searchGroup.add(UiTheme.label("Pharmacy & Inventory", Font.BOLD, 16, UiTheme.INK));
        searchGroup.add(searchField);
        searchGroup.add(UiTheme.button("Search", () -> onSearchMedication(searchField.getText())));
        searchGroup.add(UiTheme.secondaryButton("Refresh", this::refreshInventoryAndPrescriptions));

        JPanel invActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        invActions.setOpaque(false);
        invActions.add(UiTheme.button("+ Add Medication", this::onAddMedication));
        invActions.add(UiTheme.secondaryButton("Restock Selected", () -> {
            String medId = getSelectedId(medTable, medModel);
            if (medId == null) {
                JOptionPane.showMessageDialog(this, "Select a medication first.");
                return;
            }
            String input = JOptionPane.showInputDialog(this, "Quantity to add for " + medId + ":", "20");
            if (input != null && !input.isBlank()) {
                try {
                    onAddStock(medId, Integer.parseInt(input.trim()));
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid quantity.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }));

        topRow.add(searchGroup, BorderLayout.WEST);
        topRow.add(invActions, BorderLayout.EAST);
        topCard.add(topRow, BorderLayout.CENTER);
        add(topCard, BorderLayout.NORTH);

        // Cards
        JPanel medCard = UiTheme.tableCard(UiTheme.label("Medications", Font.BOLD, 14, UiTheme.INK), medTable);
        JPanel rxCard = UiTheme.tableCard(UiTheme.label("Pending Prescriptions", Font.BOLD, 14, UiTheme.INK), rxTable);

        JPanel rxActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rxActions.setOpaque(false);
        rxActions.add(UiTheme.button("Dispense", () -> {
            String rxId = getSelectedId(rxTable, rxModel);
            if (rxId != null) onDispensePrescription(rxId);
        }));
        rxActions.add(UiTheme.secondaryButton("Dispense Remaining", () -> {
            String rxId = getSelectedId(rxTable, rxModel);
            if (rxId != null) onDispenseRemaining(rxId);
        }));
        rxActions.add(UiTheme.secondaryButton("Reject", () -> {
            String rxId = getSelectedId(rxTable, rxModel);
            if (rxId == null) return;
            String reason = JOptionPane.showInputDialog(this, "Rejection reason for " + rxId + ":");
            if (reason != null && !reason.isBlank()) {
                onRejectPrescription(rxId, reason);
            }
        }));
        rxCard.add(rxActions, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, medCard, rxCard);
        split.setResizeWeight(0.55);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);

        statusLabel = UiTheme.label(" ", Font.PLAIN, 12, UiTheme.MUTED);
        add(statusLabel, BorderLayout.SOUTH);

        SwingUtilities.invokeLater(this::refreshInventoryAndPrescriptions);
    }

    private String getSelectedId(JTable table, DefaultTableModel model) {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = table.convertRowIndexToModel(viewRow);
        Object val = model.getValueAt(modelRow, 0);
        return val != null ? val.toString() : null;
    }

    private String currentPharmacistId() {
        try {
            return facade.getCurrentUser().map(Person::getId).orElse("PHARM-01");
        } catch (RuntimeException ex) {
            return "PHARM-01";
        }
    }

    public void refreshInventoryAndPrescriptions() {
        try {
            List<Medication> meds = (searchQuery == null || searchQuery.isBlank())
                    ? facade.getAllMedications()
                    : facade.searchMedications(searchQuery);
            medModel.setRowCount(0);
            if (meds != null) {
                for (Medication m : meds) {
                    if (m == null) continue;
                    medModel.addRow(new Object[]{
                            m.getMedicationId(),
                            m.getName(),
                            m.getStockQuantity(),
                            UiTheme.money(m.getUnitPrice()),
                            m.getStockStatus()
                    });
                }
            }

            List<Prescription> pending = facade.getPendingPrescriptions();
            rxModel.setRowCount(0);
            if (pending != null) {
                for (Prescription rx : pending) {
                    if (rx == null) continue;
                    rxModel.addRow(new Object[]{
                            rx.getPrescriptionId(),
                            rx.getPatientId(),
                            rx.getItems().size(),
                            rx.getStatus()
                    });
                }
            }

            statusLabel.setForeground(UiTheme.MUTED);
            statusLabel.setText("Medications: " + medModel.getRowCount()
                    + " | Pending Rx: " + rxModel.getRowCount());
        } catch (RuntimeException ex) {
            statusLabel.setForeground(UiTheme.RED);
            statusLabel.setText("Refresh error: " + ex.getMessage());
        }
    }

    public void onSearchMedication(String query) {
        this.searchQuery = query != null ? query.trim() : "";
        refreshInventoryAndPrescriptions();
    }

    public void onAddMedication() {
        JTextField nameField = UiTheme.textField("", 16, "Medication name");
        JTextField categoryField = UiTheme.textField("General", 16, "Category");
        JTextField stockField = UiTheme.textField("50", 16, "Initial stock");
        JTextField reorderField = UiTheme.textField("10", 16, "Reorder level");
        JTextField priceField = UiTheme.textField("25.0", 16, "Unit price (EGP)");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(UiTheme.label("Name:", Font.BOLD, 12, UiTheme.INK));
        form.add(nameField);
        form.add(UiTheme.label("Category:", Font.BOLD, 12, UiTheme.INK));
        form.add(categoryField);
        form.add(UiTheme.label("Initial Stock:", Font.BOLD, 12, UiTheme.INK));
        form.add(stockField);
        form.add(UiTheme.label("Reorder Level:", Font.BOLD, 12, UiTheme.INK));
        form.add(reorderField);
        form.add(UiTheme.label("Unit Price (EGP):", Font.BOLD, 12, UiTheme.INK));
        form.add(priceField);

        int res = JOptionPane.showConfirmDialog(
                this, form, "Add Medication", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String id = "MED-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            Medication med = new Medication(
                    id,
                    nameField.getText().trim(),
                    categoryField.getText().trim(),
                    Integer.parseInt(stockField.getText().trim()),
                    Integer.parseInt(reorderField.getText().trim()),
                    Double.parseDouble(priceField.getText().trim())
            );
            facade.addMedication(med);
            refreshInventoryAndPrescriptions();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Error adding medication: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void onAddStock(String medicationId, int qty) {
        try {
            facade.restockMedication(medicationId, qty);
            refreshInventoryAndPrescriptions();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Restock failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void onDispensePrescription(String prescriptionId) {
        try {
            List<DispenseRecord> records = facade.dispensePrescription(prescriptionId, currentPharmacistId());
            refreshInventoryAndPrescriptions();
            JOptionPane.showMessageDialog(this, "Dispensed " + records.size() + " item(s) for " + prescriptionId);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Dispense failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void onDispenseRemaining(String prescriptionId) {
        try {
            List<DispenseRecord> records = facade.dispenseRemaining(prescriptionId, currentPharmacistId());
            refreshInventoryAndPrescriptions();
            JOptionPane.showMessageDialog(this, "Dispensed remaining (" + records.size() + " item(s)) for " + prescriptionId);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Dispense remaining failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void onRejectPrescription(String prescriptionId, String reason) {
        try {
            facade.rejectPrescription(prescriptionId, reason);
            refreshInventoryAndPrescriptions();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Reject failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void onHospitalEvent(HospitalEvent event) {
        SwingUtilities.invokeLater(this::refreshInventoryAndPrescriptions);
    }
}