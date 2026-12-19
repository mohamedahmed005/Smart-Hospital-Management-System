package com.careflow.pattern.decorator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.careflow.model.InvoiceItem;
import com.careflow.model.PrescriptionItem;

public class MedicationChargeDecorator extends ChargeDecorator {
    private final List<PrescriptionItem> prescriptionItems;

    public MedicationChargeDecorator(BillableCharge wrappedCharge, List<PrescriptionItem> prescriptionItems) {
        super(wrappedCharge);
        this.prescriptionItems = prescriptionItems != null
                ? new ArrayList<>(prescriptionItems)
                : Collections.emptyList();
    }

    @Override
    public String getDescription() {
        StringBuilder sb = new StringBuilder(wrappedCharge.getDescription());
        for (PrescriptionItem item : prescriptionItems) {
            if (item == null || item.getDispensedQty() <= 0) {
                continue;
            }
            String medLabel = item.getMedicationId() != null ? item.getMedicationId() : "Medication";
            sb.append(" + ").append(medLabel);
            if (item.getDispensedQty() > 1) {
                sb.append(" (x").append(item.getDispensedQty()).append(")");
            }
        }
        return sb.toString();
    }

    @Override
    public double calculateCost() {
        double total = wrappedCharge.calculateCost();
        for (PrescriptionItem item : prescriptionItems) {
            if (item == null || item.getDispensedQty() <= 0) {
                continue;
            }
            total += item.getDispensedCost();
        }
        return total;
    }

    @Override
    public List<InvoiceItem> getLineItems() {
        List<InvoiceItem> items = new ArrayList<>(wrappedCharge.getLineItems());
        for (PrescriptionItem item : prescriptionItems) {
            if (item == null || item.getDispensedQty() <= 0) {
                continue;
            }
            int qty = item.getDispensedQty();
            double unitPrice = item.getDispensedCost() / qty;
            String medLabel = item.getMedicationId() != null ? item.getMedicationId() : "Medication";
            items.add(new InvoiceItem("Medication (" + medLabel + ")", qty, unitPrice));
        }
        return items;
    }
}